// Tes diferensial mode compose: komponen @Composable hasil compiler dijalankan dengan Recomposer
// Compose sungguhan (compose-runtime, tanpa UI). Node host ditulis ke tree sederhana lewat Applier,
// lalu dicetak setelah setiap langkah skenario dan dibandingkan dengan bundle JS.
import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ComposeNode
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import dev.xp.android.XPJson
import dev.xp.android.typed.XPComposeHost
import dev.xp.android.typed.XPComposeRegistry
import dev.xp.android.typed.XPEl
import dev.xp.android.typed.XPHandler
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

class TNode(val type: String) {
    var props: Map<String, Any?> = emptyMap()
    var handlers: Map<String, XPHandler> = emptyMap()
    val children = ArrayList<TNode>()
}

class TApplier(root: TNode) : AbstractApplier<TNode>(root) {
    override fun insertTopDown(index: Int, instance: TNode) {
        current.children.add(index, instance)
    }

    override fun insertBottomUp(index: Int, instance: TNode) {}

    override fun remove(index: Int, count: Int) {
        repeat(count) { current.children.removeAt(index) }
    }

    override fun move(from: Int, to: Int, count: Int) {
        val list = current.children
        val moved = list.subList(from, from + count).toList()
        repeat(count) { list.removeAt(from) }
        list.addAll(if (to > from) to - count else to, moved)
    }

    override fun onClear() {
        root.children.clear()
    }
}

@Composable
fun TestHost(e: XPEl, content: @Composable () -> Unit) {
    ComposeNode<TNode, TApplier>(
        factory = { TNode(e.type) },
        update = {
            set(e.props) { props = it }
            set(e.handlers) { handlers = it }
        },
        content = content,
    )
}

private fun snapshot(n: TNode): Any? {
    if (n.type == "#text") return n.props["value"]
    val props = sortedMapOf<String, Any?>()
    for ((k, v) in n.props) if (v != null) props[k] = v
    for (k in n.handlers.keys) props[k] = "fn"
    return mapOf("type" to n.type, "props" to props, "children" to n.children.map { snapshot(it) })
}

private fun find(nodes: List<TNode>, testID: String): TNode? {
    for (n in nodes) {
        if (n.props["testID"] == testID) return n
        find(n.children, testID)?.let { return it }
    }
    return null
}

fun main(args: Array<String>) = runBlocking {
    val registry = (Class.forName("dev.xp.generated.XPComposeComponents").getField("INSTANCE").get(null) as XPComposeRegistry).components
    val script = XPJson.parse(java.io.File(args[0]).readText()) as Map<*, *>
    val component = registry.getValue(script["component"] as String)
    var now = 1_000_000L
    val host = XPComposeHost { e, content -> TestHost(e, content) }
    host.clock = { now }
    dev.xp.android.compiled.JsBuiltins.clock = { now }
    @Suppress("UNCHECKED_CAST")
    val props = mutableStateOf((script["props"] as? Map<String, Any?>) ?: emptyMap())
    val mounted = mutableStateOf(true)
    val root = TNode("#root")
    val frames = BroadcastFrameClock()
    val out = ArrayList<Any?>()
    withContext(frames) {
        val recomposer = Recomposer(coroutineContext)
        val job = launch { recomposer.runRecomposeAndApplyChanges() }
        var frame = 0L
        // Sampai stabil: perubahan state (termasuk dari effect) diterapkan ke tree.
        suspend fun settle() {
            repeat(20) {
                Snapshot.sendApplyNotifications()
                repeat(3) { yield() }
                frames.sendFrame(++frame)
                repeat(3) { yield() }
            }
        }
        val env = script["env"] as? Map<*, *>
        if (env != null) host.environment((env["width"] as Number).toDouble(), (env["height"] as Number).toDouble(), env["dark"] == true)
        val composition = Composition(TApplier(root), recomposer)
        composition.setContent { if (mounted.value) host.Root(component, props.value) }
        settle()
        out.add(root.children.map { snapshot(it) })
        for (step in script["steps"] as List<*>) {
            step as Map<*, *>
            when {
                step.containsKey("event") -> {
                    val (testID, prop, a) = step["event"] as List<*>
                    val node = find(root.children, testID as String) ?: error("testID $testID tidak ada")
                    val handler = node.handlers[prop as String] ?: error("$testID tidak punya $prop")
                    host.dispatch(handler, a as List<Any?>)
                }
                step.containsKey("advance") -> {
                    now += (step["advance"] as Number).toLong()
                    host.tick()
                }
                step.containsKey("props") -> {
                    @Suppress("UNCHECKED_CAST")
                    props.value = step["props"] as Map<String, Any?>
                }
                step.containsKey("env") -> {
                    val e = step["env"] as Map<*, *>
                    host.environment((e["width"] as Number).toDouble(), (e["height"] as Number).toDouble(), e["dark"] == true)
                }
                step.containsKey("unmount") -> {
                    mounted.value = false
                    host.clearTimers()
                }
            }
            settle()
            out.add(root.children.map { snapshot(it) })
        }
        composition.dispose()
        recomposer.cancel()
        job.cancel()
    }
    java.io.PrintStream(System.out, true, "UTF-8").println(XPJson.stringify(out))
}
