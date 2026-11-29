package dev.xp.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * examples/ui-gallery.tsx (tab "Akun", dialog/sheet tertutup) ditulis langsung dengan Compose,
 * sebagai pembanding benchmark. Tampilannya meniru UI kit xp (gaya netral ala shadcn).
 */

private val Fg = Color(0xFF0A0A0A)
private val Muted = Color(0xFF737373)
private val BorderC = Color(0xFFE5E5E5)
private val Secondary = Color(0xFFF5F5F5)
private val Primary = Color(0xFF171717)

@Composable
private fun T(text: String, size: TextUnit = 14.sp, color: Color = Fg, weight: FontWeight? = null, modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, fontSize = size, fontWeight = weight)
}

@Composable
private fun Btn(title: String, variant: String = "default", small: Boolean = false, onClick: () -> Unit = {}) {
    val (bg, fg) = when (variant) {
        "outline" -> Color.White to Fg
        "ghost" -> Color.Transparent to Fg
        "secondary" -> Secondary to Fg
        else -> Primary to Color.White
    }
    var m = Modifier.height(if (small) 32.dp else 40.dp).background(bg, RoundedCornerShape(6.dp))
    if (variant == "outline") m = m.border(1.dp, BorderC, RoundedCornerShape(6.dp))
    Box(m.clickable(onClick = onClick).padding(horizontal = if (small) 12.dp else 16.dp), contentAlignment = Alignment.Center) {
        T(title, if (small) 13.sp else 14.sp, fg, FontWeight.Medium)
    }
}

@Composable
private fun Badge(label: String, variant: String = "default") {
    val (bg, fg) = when (variant) {
        "warning" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        "outline" -> Color.White to Fg
        else -> Primary to Color.White
    }
    var m = Modifier.background(bg, RoundedCornerShape(50))
    if (variant == "outline") m = m.border(1.dp, BorderC, RoundedCornerShape(50))
    Box(m.padding(horizontal = 10.dp, vertical = 2.dp)) { T(label, 12.sp, fg, FontWeight.SemiBold) }
}

@Composable
private fun Avatar(name: String, small: Boolean = false) {
    val initials = name.split(" ").take(2).joinToString("") { it.take(1) }.uppercase()
    Box(Modifier.size(if (small) 32.dp else 40.dp).background(Secondary, CircleShape), contentAlignment = Alignment.Center) {
        T(initials, if (small) 12.sp else 14.sp, Fg, FontWeight.Medium)
    }
}

@Composable
private fun Field(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        T(label, 14.sp, Fg, FontWeight.Medium)
        content()
    }
}

@Composable
private fun Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(BorderC))
}

@Composable
fun GalleryCompose() {
    var tab by remember { mutableStateOf("account") }
    var name by remember { mutableStateOf("") }
    var agree by remember { mutableStateOf(false) }
    var plan by remember { mutableStateOf("monthly") }
    var city by remember { mutableStateOf("") }
    var cityOpen by remember { mutableStateOf(false) }
    var qty by remember { mutableIntStateOf(1) }
    var topic by remember { mutableStateOf("IELTS") }
    var page by remember { mutableIntStateOf(1) }
    var faq by remember { mutableStateOf(false) }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Beranda", "Kelas", "IELTS").forEachIndexed { i, s ->
                if (i > 0) T("/", 14.sp, Muted)
                T(s, 14.sp, if (i == 2) Fg else Muted)
            }
        }

        // Card
        Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).border(1.dp, BorderC, RoundedCornerShape(12.dp))) {
            Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar("Fadhel Ijlal")
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    T("Kelas IELTS Intensif", 18.sp, Fg, FontWeight.SemiBold)
                    T("8 minggu · target band 7", 14.sp, Muted)
                }
            }
            Row(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Badge("Baru")
                Badge("Sisa 3 kursi", "warning")
                Badge("Online", "outline")
            }
            Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Btn("Daftar")
                Btn("Detail", "outline")
                Btn("Simpan", "ghost")
            }
        }

        // Tabs
        Row(Modifier.fillMaxWidth().background(Secondary, RoundedCornerShape(8.dp)).padding(4.dp)) {
            for ((label, value) in listOf("Akun" to "account", "Notifikasi" to "notif")) {
                val active = tab == value
                Box(
                    Modifier.weight(1f).height(32.dp)
                        .background(if (active) Color.White else Color.Transparent, RoundedCornerShape(6.dp))
                        .clickable { tab = value },
                    contentAlignment = Alignment.Center,
                ) { T(label, 14.sp, if (active) Fg else Muted, FontWeight.Medium) }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Field("Nama") {
                Box(Modifier.fillMaxWidth().height(40.dp).border(1.dp, BorderC, RoundedCornerShape(6.dp)).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                    if (name.isEmpty()) T("Nama lengkap", 14.sp, Muted)
                    BasicTextField(name, { name = it }, Modifier.fillMaxWidth(), textStyle = TextStyle(fontSize = 14.sp, color = Fg), singleLine = true)
                }
                if (name.isNotEmpty() && name.length < 3) T("Minimal 3 huruf", 13.sp, Color(0xFFDC2626))
            }
            Field("Kota") {
                Box {
                    Row(
                        Modifier.fillMaxWidth().height(40.dp).border(1.dp, BorderC, RoundedCornerShape(6.dp)).clickable { cityOpen = true }.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        T(city.ifEmpty { "Pilih..." }, 14.sp, if (city.isEmpty()) Muted else Fg, modifier = Modifier.weight(1f))
                        T("▾", 14.sp, Muted)
                    }
                    DropdownMenu(expanded = cityOpen, onDismissRequest = { cityOpen = false }) {
                        for (c in listOf("Jakarta", "Bandung", "Surabaya")) {
                            DropdownMenuItem(text = { Text(c) }, onClick = { city = c; cityOpen = false })
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for ((label, value) in listOf("Bulanan" to "monthly", "Tahunan" to "yearly")) {
                    Row(Modifier.clickable { plan = value }, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(16.dp).border(1.dp, Primary, CircleShape), contentAlignment = Alignment.Center) {
                            if (plan == value) Box(Modifier.size(8.dp).background(Primary, CircleShape))
                        }
                        T(label)
                    }
                }
            }
            Row(Modifier.clickable { agree = !agree }, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(16.dp).background(if (agree) Primary else Color.White, RoundedCornerShape(4.dp)).border(1.dp, Primary, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) { if (agree) T("✓", 11.sp, Color.White) }
                T("Saya setuju dengan syarat")
            }
        }

        Divider()

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            T("Peserta")
            Row(Modifier.border(1.dp, BorderC, RoundedCornerShape(6.dp)), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clickable { if (qty > 1) qty-- }, contentAlignment = Alignment.Center) { T("−") }
                Box(Modifier.width(32.dp), contentAlignment = Alignment.Center) { T("$qty", weight = FontWeight.Medium) }
                Box(Modifier.size(32.dp).clickable { if (qty < 5) qty++ }, contentAlignment = Alignment.Center) { T("+") }
            }
            Box(Modifier.background(Secondary, RoundedCornerShape(4.dp)).border(1.dp, BorderC, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                T("Ctrl K", 12.sp, Muted)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (t in listOf("IELTS", "TOEFL", "Speaking", "Grammar")) {
                val selected = t == topic
                var m = Modifier.background(if (selected) Primary else Color.White, RoundedCornerShape(50))
                if (!selected) m = m.border(1.dp, BorderC, RoundedCornerShape(50))
                Box(m.clickable { topic = t }.padding(horizontal = 12.dp, vertical = 6.dp)) { T(t, 13.sp, if (selected) Color.White else Fg) }
            }
        }

        Box(Modifier.fillMaxWidth().height(8.dp).background(Secondary, RoundedCornerShape(50))) {
            Box(Modifier.fillMaxWidth(qty * 0.2f).height(8.dp).background(Primary, RoundedCornerShape(50)))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(20.dp), color = Fg, strokeWidth = 2.5.dp)
            T("Memuat jadwal", 14.sp, Muted)
            Box(Modifier.size(40.dp, 12.dp).background(Secondary, RoundedCornerShape(4.dp)))
        }

        Column(
            Modifier.fillMaxWidth().background(Color(0xFFEFF6FF), RoundedCornerShape(8.dp)).border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(8.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            T("Jadwal berubah", 14.sp, Color(0xFF1E3A8A), FontWeight.Medium)
            T("Kelas Sabtu dipindah ke Minggu.", 14.sp, Color(0xFF1E40AF))
        }

        Column(Modifier.fillMaxWidth().border(1.dp, BorderC, RoundedCornerShape(8.dp))) {
            listOf(Triple("Sesi 1 · Listening", "Senin 19.00", "Rina"), Triple("Sesi 2 · Reading", "Rabu 19.00", "Budi")).forEachIndexed { i, (title, sub, who) ->
                if (i > 0) Divider()
                Row(Modifier.fillMaxWidth().clickable {}.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(who, small = true)
                    Column(Modifier.weight(1f)) {
                        T(title, 14.sp, Fg, FontWeight.Medium)
                        T(sub, 13.sp, Muted)
                    }
                    T("60 mnt", 13.sp, Muted)
                    T("›", 18.sp, Muted)
                }
            }
        }

        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().clickable { faq = !faq }.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                T("Apa saja yang dipelajari?", 14.sp, Fg, FontWeight.Medium, Modifier.weight(1f))
                T(if (faq) "▴" else "▾", 14.sp, Muted)
            }
            if (faq) T("Keempat skill IELTS, simulasi tes, dan feedback speaking.", 14.sp, Color(0xFF525252), modifier = Modifier.padding(bottom = 16.dp))
            Divider()
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Btn("‹", "ghost", small = true) { if (page > 1) page-- }
            for (p in 1..3) Btn("$p", if (p == page) "outline" else "ghost", small = true) { page = p }
            Btn("›", "ghost", small = true) { if (page < 3) page++ }
        }

        Column(
            Modifier.fillMaxWidth().border(1.dp, BorderC, RoundedCornerShape(12.dp)).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            T("📭", 32.sp)
            T("Belum ada sertifikat", 16.sp, Fg, FontWeight.SemiBold)
            T("Selesaikan kelas untuk mendapatkannya.", 14.sp, Muted)
            Btn("Lihat kelas", "secondary", small = true)
        }
    }
}
