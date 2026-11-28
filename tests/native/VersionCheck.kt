// Renderer Compose melewati node yang pembungkusnya sama (XPTypedRNode.of). Cek di sini: setelah
// event, hanya node yang berubah (dan leluhurnya) yang mendapat pembungkus baru, dan handler pada
// pembungkus lama tetap memanggil closure terbaru.
import dev.xp.android.XPRNode
import dev.xp.android.XPTypedRNode
import dev.xp.android.text
import dev.xp.android.typed.XPTypedRegistry
import dev.xp.android.typed.XPTypedRuntime

private fun all(n: XPRNode): List<XPRNode> = listOf(n) + n.children.flatMap { all(it) }

private fun find(n: XPRNode, testID: String): XPRNode? = all(n).firstOrNull { it.props["testID"] == testID }

fun main() {
    val registry = (Class.forName("dev.xp.generated.XPTypedComponents").getField("INSTANCE").get(null) as XPTypedRegistry).components
    val rt = XPTypedRuntime(registry.getValue("promo-modal"))
    rt.mount(mapOf("title" to "Kelas", "price" to 100000.0))
    val root = { XPTypedRNode.of(rt, rt.root.single()) }
    val before = all(root())
    // Buka modal: tree berubah di bagian Modal saja.
    find(root(), "open")!!.handler("onPress")!!(emptyList())
    val after = all(root())
    check(root() !== before.first()) { "root harus dibungkus ulang" }
    val title = before.first { it.props["testID"] == "title" }
    check(after.any { it === title }) { "judul tidak berubah, pembungkusnya harus sama" }
    // Handler di pembungkus lama tetap memakai closure terbaru: tambah dua kali.
    val plus = find(root(), "plus")!!
    plus.handler("onPress")!!(emptyList())
    plus.handler("onPress")!!(emptyList())
    val qty = find(root(), "qty")!!.text()
    check(qty == "Peserta: 3") { "qty: $qty" }
    println("ok")
}
