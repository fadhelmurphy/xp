package dev.xp.demo

import android.app.Activity
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xp.android.XPStats
import dev.xp.android.XPView
import kotlinx.coroutines.delay

/*
 * Benchmark: beberapa promo-slider berganti slide otomatis setiap AUTOPLAY ms, lalu waktu tiap
 * frame dicatat selama DURATION ms (FrameMetrics, API 24+). Versi Compose biasa ditulis tangan
 * dengan tampilan dan animasi yang sama, sebagai pembanding "native biasa". Versi Flutter ada di
 * bench/flutter dengan skenario yang sama.
 */
private const val SLIDERS = 8
private const val AUTOPLAY = 100
private const val DURATION = 10_000L

private class FrameStats {
    val frames = ArrayList<Double>()

    fun summary(): String {
        if (frames.isEmpty()) return "tidak ada frame tercatat"
        val sorted = frames.sorted()
        fun p(q: Double) = sorted[((sorted.size - 1) * q).toInt()]
        val jank = frames.count { it > 16.7 } * 100.0 / frames.size
        return "%d frame · rata-rata %.1f ms · p50 %.1f · p90 %.1f · p99 %.1f · >16,7 ms: %.1f%%"
            .format(frames.size, frames.average(), p(0.5), p(0.9), p(0.99), jank)
    }
}

@Composable
private fun RecordFrames(running: Boolean, stats: FrameStats) {
    val window: Window? = (LocalContext.current as? Activity)?.window
    DisposableEffect(running, window, stats) {
        if (!running || window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return@DisposableEffect onDispose {}
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            stats.frames.add(metrics.getMetric(FrameMetrics.TOTAL_DURATION) / 1_000_000.0)
        }
        window.addOnFrameMetricsAvailableListener(listener, Handler(Looper.getMainLooper()))
        onDispose { window.removeOnFrameMetricsAvailableListener(listener) }
    }
}

private const val GALLERIES = 3

/**
 * Skenario "Galeri": examples/ui-gallery.tsx ($GALLERIES kali) di dalam area yang di-scroll naik-turun
 * terus-menerus. Dicatat juga waktu sampai galeri pertama kali tampil (mount).
 */
@Composable
private fun GalleryRun(xp: Boolean, base: String, onShown: (Double) -> Unit) {
    val start = remember { System.nanoTime() }
    var shown by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    LaunchedEffect(Unit) {
        delay(1000)
        while (true) {
            scroll.animateScrollTo(scroll.maxValue, tween(2000, easing = LinearEasing))
            scroll.animateScrollTo(0, tween(2000, easing = LinearEasing))
        }
    }
    Box(
        Modifier.fillMaxWidth().height(520.dp).border(1.dp, Color(0xFFD0D7DE)).verticalScroll(scroll),
    ) {
        Column(
            Modifier.onGloballyPositioned {
                // Tinggi isi > 0: komponen sudah ter-mount dan ditata (xp me-mount secara asinkron).
                if (!shown && it.size.height > 0) {
                    shown = true
                    onShown((System.nanoTime() - start) / 1e6)
                }
            },
        ) {
            repeat(GALLERIES) {
                if (xp) XPView(base = base, name = "ui-gallery") else GalleryCompose()
            }
        }
    }
}

@Composable
fun BenchScreen(base: String) {
    // Antrean mode yang dijalankan berurutan; "Bergantian" mengisi xp/Compose 3x supaya
    // urutan (JIT, suhu CPU, emulator yang sedang sibuk) tidak menguntungkan salah satu.
    var scenario by remember { mutableStateOf("Slider") }
    var queue by remember { mutableStateOf(listOf<String>()) }
    var result by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var run by remember { mutableIntStateOf(0) }
    val stats = remember(run) { FrameStats() }
    var mountMs by remember(run) { mutableStateOf<Double?>(null) }
    val current = queue.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (s in listOf("Slider", "Galeri")) {
                OutlinedButton(enabled = current == null, onClick = { scenario = s; result = emptyList() }) {
                    Text(if (s == scenario) "• $s" else s)
                }
            }
        }
        Text(
            if (scenario == "Slider") "$SLIDERS slider, ganti slide setiap $AUTOPLAY ms, diukur ${DURATION / 1000} detik per run."
            else "ui-gallery $GALLERIES kali, di-scroll naik-turun terus, diukur ${DURATION / 1000} detik per run.",
            fontSize = 12.sp,
            color = Color.Gray,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (m in listOf("xp", "Compose")) {
                OutlinedButton(enabled = current == null, onClick = { result = emptyList(); queue = listOf(m); run++ }) { Text(m) }
            }
            OutlinedButton(enabled = current == null, onClick = {
                result = emptyList()
                queue = List(3) { listOf("xp", "Compose") }.flatten()
                run++
            }) { Text("Bergantian 3x") }
        }
        for ((m, r) in result) Text("$m: $r", fontSize = 13.sp)
        if (current != null) Text("Menjalankan $current (${queue.size} run tersisa)...", fontSize = 12.sp, color = Color.Gray)

        if (current != null) {
            RecordFrames(running = true, stats = stats)
            LaunchedEffect(run) {
                delay(1000) // lewati frame pertama (mount, JIT)
                stats.frames.clear()
                XPStats.reset()
                delay(DURATION)
                val s = DURATION / 1000.0
                val mount = mountMs?.let { " · tampil %.0f ms".format(it) } ?: ""
                val work = if (current == "xp") " · render komponen %.0f/dtk · node di-recompose %.0f/dtk".format(XPStats.componentRenders / s, XPStats.nodeCompositions / s) else ""
                result = result + (current to stats.summary() + mount + work)
                delay(500) // jeda antar run
                queue = queue.drop(1)
                if (queue.isNotEmpty()) run++
            }
            key(run) {
                if (scenario == "Galeri") {
                    GalleryRun(xp = current == "xp", base = base) { mountMs = it }
                } else {
                    repeat(SLIDERS) {
                        if (current == "xp") XPView(base = base, name = "promo-slider", props = mapOf("autoplay" to AUTOPLAY))
                        else PromoSliderCompose(autoplay = AUTOPLAY)
                    }
                }
            }
        }
    }
}

private data class Slide(val title: String, val subtitle: String, val color: Color)

private val SLIDES = listOf(
    Slide("IELTS Intensif", "8 minggu, target band 7", Color(0xFF1F6FEB)),
    Slide("TOEFL Prep", "Simulasi tes setiap minggu", Color(0xFF8250DF)),
    Slide("Speaking Club", "Latihan bicara bareng mentor", Color(0xFF1A7F37)),
)

/** examples/promo-slider.tsx ditulis langsung dengan Compose, untuk pembanding. */
@Composable
fun PromoSliderCompose(autoplay: Int) {
    var index by remember { mutableIntStateOf(0) }
    var direction by remember { mutableIntStateOf(1) }
    val count = SLIDES.size
    LaunchedEffect(index, autoplay) {
        if (autoplay <= 0) return@LaunchedEffect
        delay(autoplay.toLong())
        direction = 1
        index = (index + 1) % count
    }
    fun go(to: Int, dir: Int) {
        direction = dir
        index = ((to % count) + count) % count
    }
    val current = SLIDES[index]
    val shift = with(LocalDensity.current) { 28.dp.roundToPx() }
    val bg by animateColorAsState(current.color, tween(350, easing = FastOutSlowInEasing), label = "bg")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.fillMaxWidth().height(160.dp).background(bg, RoundedCornerShape(16.dp)).padding(20.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    (fadeIn(tween(320)) + slideInHorizontally(tween(320)) { shift * direction }) togetherWith fadeOut(tween(0))
                },
                label = "slide",
            ) { i ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(SLIDES[i].title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(SLIDES[i].subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            NavButton("‹") { go(index - 1, -1) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                for (i in 0 until count) {
                    val width by animateDpAsState(if (i == index) 18.dp else 8.dp, tween(250), label = "dot")
                    val color by animateColorAsState(if (i == index) Color(0xFF1F6FEB) else Color(0xFFD0D7DE), tween(250), label = "dot")
                    Box(Modifier.width(width).height(8.dp).background(color, RoundedCornerShape(4.dp)).clickable { go(i, if (i >= index) 1 else -1) })
                }
            }
            NavButton("›") { go(index + 1, 1) }
        }
        Text("${index + 1} / $count", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 12.sp, color = Color(0xFF57606A))
    }
}

@Composable
private fun NavButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(36.dp).background(Color.White, CircleShape).border(1.dp, Color(0xFFD0D7DE), CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 18.sp, color = Color(0xFF1F2328))
    }
}
