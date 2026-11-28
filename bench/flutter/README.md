# Benchmark promo-slider

Skenario sama di tiga versi: 8 `promo-slider` yang ganti slide setiap 100 ms, waktu tiap frame dicatat 10 detik.

| Versi | Di mana | Cara jalan |
|---|---|---|
| xp | app demo Android, tombol **Benchmark** → **Jalankan xp** | `./gradlew :demo:installRelease -PxpNative` (komponen ikut dikompilasi) |
| Compose biasa | layar yang sama → **Jalankan Compose** | sama |
| Flutter | folder ini | `flutter create --platforms=android . && flutter run --profile` |

Jalankan di HP yang sama, mode release/profile (bukan debug), layar menyala, tanpa aplikasi lain di depan. Angka yang dibandingkan: rata-rata, p90, p99, dan persen frame di atas 16,7 ms.

Catatan: Android memakai `FrameMetrics.TOTAL_DURATION`, Flutter memakai `FrameTiming.totalSpan`. Keduanya dihitung dari awal frame sampai frame selesai digambar, tapi cara ukurnya tidak persis sama; bandingkan juga dengan mata (patah-patah atau tidak).
