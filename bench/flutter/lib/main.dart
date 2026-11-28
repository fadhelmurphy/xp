// examples/promo-slider.tsx ditulis dengan Flutter, dengan skenario benchmark yang sama dengan
// layar Benchmark di app demo Android: 8 slider, ganti slide setiap 100 ms, diukur 10 detik.
//
//   flutter create --platforms=android .   (sekali, untuk membuat folder android/)
//   flutter run --profile
import 'dart:async';
import 'dart:ui' show FrameTiming;

import 'package:flutter/material.dart';
import 'package:flutter/scheduler.dart';

const sliders = 8;
const autoplay = Duration(milliseconds: 100);
const duration = Duration(seconds: 10);

void main() => runApp(const MaterialApp(home: BenchPage()));

class BenchPage extends StatefulWidget {
  const BenchPage({super.key});

  @override
  State<BenchPage> createState() => _BenchPageState();
}

class _BenchPageState extends State<BenchPage> {
  final frames = <double>[];
  bool running = false;
  String result = '';

  void _onTimings(List<FrameTiming> timings) {
    for (final t in timings) {
      frames.add(t.totalSpan.inMicroseconds / 1000.0);
    }
  }

  Future<void> start() async {
    setState(() => running = true);
    await Future.delayed(const Duration(seconds: 1));
    frames.clear();
    SchedulerBinding.instance.addTimingsCallback(_onTimings);
    await Future.delayed(duration);
    SchedulerBinding.instance.removeTimingsCallback(_onTimings);
    setState(() {
      running = false;
      result = summary();
    });
  }

  String summary() {
    if (frames.isEmpty) return 'tidak ada frame tercatat';
    final s = [...frames]..sort();
    double p(double q) => s[((s.length - 1) * q).floor()];
    final avg = frames.reduce((a, b) => a + b) / frames.length;
    final jank = frames.where((f) => f > 16.7).length * 100 / frames.length;
    String f(double v) => v.toStringAsFixed(1);
    return '${frames.length} frame · rata-rata ${f(avg)} ms · p50 ${f(p(.5))} · p90 ${f(p(.9))} · p99 ${f(p(.99))} · >16,7 ms: ${f(jank)}%';
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF6F8FA),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            const Text('$sliders slider, ganti slide setiap 100 ms, diukur 10 detik.', style: TextStyle(fontSize: 12, color: Colors.grey)),
            const SizedBox(height: 12),
            OutlinedButton(onPressed: running ? null : start, child: const Text('Jalankan Flutter')),
            if (result.isNotEmpty) Text('Flutter: $result', style: const TextStyle(fontSize: 13)),
            if (running)
              for (var i = 0; i < sliders; i++) const Padding(padding: EdgeInsets.only(top: 16), child: PromoSlider(autoplay: autoplay)),
          ],
        ),
      ),
    );
  }
}

class Slide {
  const Slide(this.title, this.subtitle, this.color);
  final String title;
  final String subtitle;
  final Color color;
}

const slides = [
  Slide('IELTS Intensif', '8 minggu, target band 7', Color(0xFF1F6FEB)),
  Slide('TOEFL Prep', 'Simulasi tes setiap minggu', Color(0xFF8250DF)),
  Slide('Speaking Club', 'Latihan bicara bareng mentor', Color(0xFF1A7F37)),
];

class PromoSlider extends StatefulWidget {
  const PromoSlider({super.key, required this.autoplay});
  final Duration autoplay;

  @override
  State<PromoSlider> createState() => _PromoSliderState();
}

class _PromoSliderState extends State<PromoSlider> {
  int index = 0;
  int direction = 1;
  Timer? timer;

  @override
  void initState() {
    super.initState();
    _arm();
  }

  void _arm() {
    timer?.cancel();
    timer = Timer(widget.autoplay, () => go(index + 1, 1));
  }

  void go(int to, int dir) {
    setState(() {
      direction = dir;
      index = ((to % slides.length) + slides.length) % slides.length;
    });
    _arm();
  }

  @override
  void dispose() {
    timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final current = slides[index];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        AnimatedContainer(
          duration: const Duration(milliseconds: 350),
          curve: Curves.easeInOut,
          height: 160,
          padding: const EdgeInsets.all(20),
          alignment: Alignment.bottomLeft,
          decoration: BoxDecoration(color: current.color, borderRadius: BorderRadius.circular(16)),
          child: TweenAnimationBuilder<double>(
            key: ValueKey(index),
            tween: Tween(begin: 0, end: 1),
            duration: const Duration(milliseconds: 320),
            builder: (context, t, child) => Opacity(
              opacity: t,
              child: Transform.translate(offset: Offset(28.0 * direction * (1 - t), 0), child: child),
            ),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(current.title, style: const TextStyle(color: Colors.white, fontSize: 22, fontWeight: FontWeight.w700)),
                const SizedBox(height: 4),
                Text(current.subtitle, style: const TextStyle(color: Color(0xD9FFFFFF), fontSize: 14)),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            _NavButton('‹', () => go(index - 1, -1)),
            Row(
              children: [
                for (var i = 0; i < slides.length; i++)
                  GestureDetector(
                    onTap: () => go(i, i >= index ? 1 : -1),
                    child: AnimatedContainer(
                      duration: const Duration(milliseconds: 250),
                      margin: const EdgeInsets.symmetric(horizontal: 3),
                      width: i == index ? 18 : 8,
                      height: 8,
                      decoration: BoxDecoration(
                        color: i == index ? const Color(0xFF1F6FEB) : const Color(0xFFD0D7DE),
                        borderRadius: BorderRadius.circular(4),
                      ),
                    ),
                  ),
              ],
            ),
            _NavButton('›', () => go(index + 1, 1)),
          ],
        ),
        const SizedBox(height: 12),
        Text('${index + 1} / ${slides.length}', textAlign: TextAlign.center, style: const TextStyle(fontSize: 12, color: Color(0xFF57606A))),
      ],
    );
  }
}

class _NavButton extends StatelessWidget {
  const _NavButton(this.label, this.onTap);
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        width: 36,
        height: 36,
        alignment: Alignment.center,
        decoration: BoxDecoration(color: Colors.white, shape: BoxShape.circle, border: Border.all(color: const Color(0xFFD0D7DE))),
        child: Text(label, style: const TextStyle(fontSize: 18, color: Color(0xFF1F2328))),
      ),
    );
  }
}
