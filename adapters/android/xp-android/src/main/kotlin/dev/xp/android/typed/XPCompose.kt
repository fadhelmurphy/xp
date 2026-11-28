package dev.xp.android.typed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.RememberObserver
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.SnapshotMutationPolicy
import androidx.compose.runtime.key
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot

/*
 * Mode compose: komponen hasil compiler adalah fungsi @Composable. useState memakai MutableState,
 * useEffect memakai SideEffect, dan Compose sendiri yang menentukan komponen mana yang dirender
 * ulang (tidak ada reconciler milik xp). JSX tetap berupa nilai (XPEl) supaya elemen bisa disimpan
 * di variabel atau array seperti di JS; XPEmit mengubahnya jadi pemanggilan composable.
 *
 * File ini hanya butuh compose-runtime (tanpa Compose UI), jadi bisa dites di JVM. Node host
 * (View, Text, ...) digambar oleh `renderHost` milik XPComposeHost.
 */

/** Komponen mode compose. Props dari app masih berupa map; komponen mengubahnya ke data class. */
interface XPComposeComponent {
    val name: String
    val hash: String

    @Composable
    fun render(props: Map<String, Any?>, h: XPComposeHooks): Any?
}

/** Daftar komponen mode compose milik app (object `dev.xp.generated.XPComposeComponents`). */
interface XPComposeRegistry {
    val components: Map<String, XPComposeComponent>
}

/** `<Card title="..."/>` di mode compose. */
class XPCEl internal constructor(val type: String, val key: String?, internal val render: @Composable (XPComposeHooks) -> Any?)

fun ccomp(name: String, key: String?, render: @Composable (XPComposeHooks) -> Any?): XPCEl = XPCEl(name, key, render)

/** Object.is, sama dengan setState di JS: nilai yang sama tidak memicu render ulang. */
private object SamePolicy : SnapshotMutationPolicy<Any?> {
    override fun equivalent(a: Any?, b: Any?): Boolean = XPStd.same(a, b)
}

private class StateSetter<T>(private val state: MutableState<T>) : XPSetter<T>() {
    override fun invoke(value: T) {
        state.value = value
    }

    override fun update(f: (T) -> T) {
        state.value = f(state.value)
    }
}

private class MemoBox {
    var has = false
    var deps: List<Any?>? = null
    var value: Any? = null
}

private class EffectBox : RememberObserver {
    var has = false
    var deps: List<Any?>? = null
    var cleanup: (() -> Unit)? = null

    override fun onRemembered() {}

    override fun onForgotten() {
        cleanup?.invoke()
        cleanup = null
    }

    override fun onAbandoned() {}
}

/**
 * Hooks untuk semua komponen di satu host. State-nya disimpan Compose (remember per posisi
 * pemanggilan), jadi satu object ini cukup untuk semua instance.
 */
class XPComposeHooks internal constructor(private val host: XPComposeHost) : XPEnvSource {
    @Suppress("UNCHECKED_CAST")
    @Composable
    fun <T> state(init: () -> T): XPState<T> {
        val s = remember { mutableStateOf(init(), SamePolicy as SnapshotMutationPolicy<T>) }
        val set = remember(s) { StateSetter(s) }
        return XPState(s.value, set)
    }

    @Composable
    fun <T> ref(init: () -> T): XPRef<T> = remember { XPRef(init()) }

    @Suppress("UNCHECKED_CAST")
    @Composable
    fun <T> memo(deps: List<Any?>, f: () -> T): T {
        val box = remember { MemoBox() }
        if (!box.has || XPTypedRuntime.depsChanged(box.deps, deps)) {
            box.value = f()
            box.has = true
            box.deps = deps
        }
        return box.value as T
    }

    /** useEffect: dijalankan setelah perubahan diterapkan, cleanup sebelum jalan lagi / saat hilang. */
    @Composable
    fun effect(deps: List<Any?>?, f: () -> (() -> Unit)?) {
        val box = remember { EffectBox() }
        val run = deps == null || !box.has || XPTypedRuntime.depsChanged(box.deps, deps)
        if (run) {
            box.has = true
            box.deps = deps
        }
        SideEffect {
            if (run) {
                box.cleanup?.invoke()
                box.cleanup = f()
            }
        }
    }

    override val env: XPEnv
        get() {
            host.envVersion.intValue // dibaca supaya komponen dirender ulang saat tampilan bisa berubah
            return host.env
        }

    override fun registerBreakpoints(list: List<Double>, viewport: Boolean) = host.registerBreakpoints(list, viewport)

    fun setTimeout(ms: Double, f: () -> Unit): Double = host.addTimer(ms, f, repeating = false)
    fun setInterval(ms: Double, f: () -> Unit): Double = host.addTimer(ms, f, repeating = true)
    fun clearTimeout(id: Double?) = host.removeTimer(id)
    fun clearInterval(id: Double?) = host.removeTimer(id)
}

/**
 * Lingkungan komponen mode compose: ukuran layar, timer, dan cara menggambar node host.
 * `renderHost` menerima elemen primitive dan isinya (anak-anaknya sebagai composable).
 */
class XPComposeHost(val renderHost: @Composable (XPEl, @Composable () -> Unit) -> Unit) {
    val hooks = XPComposeHooks(this)

    var clock: () -> Long = { System.currentTimeMillis() }

    /** Dipanggil saat ada timer baru: host menjadwalkan tick() sesuai nextTimer(). */
    var onTimers: () -> Unit = {}

    internal var env = XPEnv(0.0, 0.0, false)
    internal val envVersion = mutableIntStateOf(0)
    private val breakpoints = LinkedHashSet<Double>()
    private var viewportUnits = false

    internal fun registerBreakpoints(list: List<Double>, viewport: Boolean) {
        breakpoints.addAll(list)
        if (viewport) viewportUnits = true
    }

    /** Ukuran layar / mode gelap. Render ulang hanya kalau tampilannya bisa berubah (sama dengan JS). */
    fun environment(width: Double, height: Double, dark: Boolean) {
        val prev = env
        val next = XPEnv(width, height, dark)
        env = next
        val crossed = breakpoints.any { (prev.width >= it) != (next.width >= it) }
        val resized = viewportUnits && (prev.width != next.width || prev.height != next.height)
        if (crossed || resized || prev.dark != next.dark) {
            envVersion.intValue++
            Snapshot.sendApplyNotifications()
        }
    }

    /** Panggil handler event dari renderer. Compose merender ulang di frame berikutnya. */
    fun dispatch(handler: XPHandler, args: List<Any?>) {
        handler(args)
        Snapshot.sendApplyNotifications()
    }

    private class Timer(var at: Long, val fn: () -> Unit, val every: Long?)

    private val timers = LinkedHashMap<Int, Timer>()
    private var lastTimer = 0

    internal fun addTimer(ms: Double, fn: () -> Unit, repeating: Boolean): Double {
        val delay = if (ms.isNaN()) 0L else ms.toLong().coerceAtLeast(0L)
        timers[++lastTimer] = Timer(clock() + delay, fn, if (repeating) delay.coerceAtLeast(1L) else null)
        onTimers()
        return lastTimer.toDouble()
    }

    internal fun removeTimer(id: Double?) {
        if (id != null && !id.isNaN()) timers.remove(id.toInt())
    }

    /** Jalankan timer yang sudah jatuh tempo. */
    fun tick() {
        val now = clock()
        var error: Throwable? = null
        for (round in 0 until 1000) {
            val (id, t) = timers.entries.filter { it.value.at <= now }.minByOrNull { it.value.at }?.toPair() ?: break
            if (t.every != null) {
                t.at += t.every
                if (t.at <= now) t.at = now + t.every
            } else {
                timers.remove(id)
            }
            try {
                t.fn()
            } catch (e: Throwable) {
                if (error == null) error = e
            }
        }
        Snapshot.sendApplyNotifications()
        error?.let { throw it }
    }

    /** ms sampai timer berikutnya, atau -1 kalau tidak ada. */
    fun nextTimer(): Long = timers.values.minOfOrNull { it.at }?.let { (it - clock()).coerceAtLeast(0L) } ?: -1L

    fun clearTimers() = timers.clear()

    /** Komponen root dengan props dari app. */
    @Composable
    fun Root(component: XPComposeComponent, props: Map<String, Any?>) {
        XPEmit(ccomp(component.name, null) { h -> component.render(props, h) }, this)
    }
}

private fun normalize(node: Any?, out: ArrayList<Any>) {
    when (node) {
        null, is Boolean, Unit -> Unit
        is List<*> -> for (n in node) normalize(n, out)
        is String -> out.add(el(XPTypedRuntime.TEXT, mapOf("value" to node)))
        is Double -> out.add(el(XPTypedRuntime.TEXT, mapOf("value" to XPStd.str(node))))
        is Number -> out.add(el(XPTypedRuntime.TEXT, mapOf("value" to XPStd.str(node.toDouble()))))
        is XPEl, is XPCEl -> out.add(node)
        else -> throw IllegalStateException("child tidak didukung: $node")
    }
}

/**
 * Hasil render (elemen, array, teks) → composable. Identitas tiap anak = tipe + key, lalu posisi;
 * aturannya sama dengan reconciler JS: tipe berbeda di posisi yang sama berarti komponen baru.
 */
@Composable
fun XPEmit(node: Any?, host: XPComposeHost) {
    val items = ArrayList<Any>()
    normalize(node, items)
    for (item in items) {
        when (item) {
            is XPCEl -> key(item.type, item.key) { XPComponentNode(item, host) }
            is XPEl -> key(item.type, item.key) { host.renderHost(item) { XPEmit(item.children, host) } }
        }
    }
}

/** Satu instance komponen user. Fungsi tersendiri supaya Compose bisa merender ulang hanya bagian ini. */
@Composable
private fun XPComponentNode(e: XPCEl, host: XPComposeHost) {
    val out = e.render(host.hooks)
    XPEmit(out, host)
}
