package dev.xp.demo

import android.os.Bundle
import android.util.Log
import java.io.File
import android.widget.CalendarView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.xp.android.XPCompiled
import dev.xp.android.XPNativeView
import dev.xp.android.XPView

/**
 * View native milik app yang boleh dipakai komponen xp lewat <NativeView name="...">.
 * Contoh: kalender bawaan Android untuk komponen `jadwal-kelas`.
 */
private val calendar: XPNativeView = {
    val minDate = (props["minDate"] as? Number)?.toLong()
    AndroidView(
        factory = { context -> CalendarView(context) },
        update = { view ->
            if (minDate != null) view.minDate = minDate
            // Pasang ulang setiap update supaya selalu memakai `emit` terbaru.
            view.setOnDateChangeListener { _, year, month, day ->
                emit("select", "%04d-%02d-%02d".format(year, month + 1, day))
            }
        },
        modifier = modifier,
    )
}

private val nativeViews = mapOf("calendar" to calendar)

/**
 * Crash terakhir disimpan ke file lalu ditampilkan saat app dibuka lagi, supaya stack trace bisa
 * dilihat tanpa adb. Android 11+ tidak selalu menampilkan dialog untuk crash pertama.
 */
private object CrashLog {
    private var installed = false

    fun install(dir: File) {
        if (installed) return
        installed = true
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            runCatching { File(dir, "last-crash.txt").writeText("${thread.name}\n${Log.getStackTraceString(e)}") }
            previous?.uncaughtException(thread, e)
        }
    }

    fun read(dir: File): String? = File(dir, "last-crash.txt").takeIf { it.exists() }?.readText()

    fun clear(dir: File) {
        File(dir, "last-crash.txt").delete()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashLog.install(filesDir)
        setContent {
            MaterialTheme {
                var reload by remember { mutableIntStateOf(0) }
                var bench by remember { mutableStateOf(false) }
                var gallery by remember { mutableStateOf(false) }
                var crash by remember { mutableStateOf(CrashLog.read(filesDir)) }
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF6F8FA))
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("App native (Jetpack Compose)", fontSize = 20.sp)
                    crash?.let { trace ->
                        Text("App sempat crash. Stack trace terakhir:", fontSize = 13.sp, color = Color(0xFFCF222E))
                        SelectionContainer { Text(trace.take(4000), fontSize = 10.sp) }
                        OutlinedButton(onClick = { CrashLog.clear(filesDir); crash = null }) { Text("Hapus log crash") }
                    }
                    val compiled = XPCompiled.registry?.components?.keys.orEmpty() +
                        XPCompiled.typedRegistry?.components?.keys.orEmpty().map { "$it (typed)" }
                    Text(
                        if (compiled.isEmpty()) "Komponen di bawah dimuat dari ${BuildConfig.XP_URL}"
                        else "Terkompilasi ke APK: ${compiled.sorted().joinToString()}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                    )

                    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { bench = !bench; gallery = false }) { Text(if (bench) "Kembali ke contoh" else "Benchmark") }
                        OutlinedButton(onClick = { gallery = !gallery; bench = false }) { Text(if (gallery) "Tutup galeri" else "Galeri UI") }
                    }
                    if (gallery) {
                        // Untuk membandingkan tampilan: ui-gallery lewat xp, lalu versi Compose tulis tangan.
                        Text("xp (ui-gallery)", fontSize = 13.sp, color = Color.Gray)
                        XPView(base = BuildConfig.XP_URL, name = "ui-gallery")
                        Text("Compose tulis tangan", fontSize = 13.sp, color = Color.Gray)
                        GalleryCompose()
                        return@Column
                    }
                    if (bench) {
                        BenchScreen(BuildConfig.XP_URL)
                        return@Column
                    }

                    // Komponen yang sama dengan yang dipakai app Next.js.
                    key(reload) {
                        XPView(base = BuildConfig.XP_URL, name = "promo-slider")
                    }
                    key(reload) {
                        XPView(
                            base = BuildConfig.XP_URL,
                            name = "promo-modal",
                            props = mapOf("title" to "Kelas IELTS", "price" to 150000, "seats" to 3),
                        )
                    }

                    // Komponen yang memakai view native milik app (CalendarView).
                    key(reload) {
                        XPView(base = BuildConfig.XP_URL, name = "jadwal-kelas", nativeViews = nativeViews)
                    }

                    // Ubah komponen di laptop → `npm run build` → tekan ini. Tanpa rebuild app.
                    OutlinedButton(onClick = { reload++ }) { Text("Muat ulang dari URL") }
                }
            }
        }
    }
}
