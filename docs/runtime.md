# @xp/runtime

Komponen yang ditulis dengan `@xp/runtime` bisa dipakai di web, Android, dan iOS dari satu file. Cara menulisnya mirip React, tapi elemennya terbatas pada beberapa primitive yang punya padanan di semua platform.

```tsx
import { Pressable, Text, View, useState } from "@xp/runtime";

export default function Counter({ start = 0 }: { start?: number }) {
  const [n, setN] = useState(start);
  return (
    <View style={{ flexDirection: "row", gap: 8, alignItems: "center" }}>
      <Pressable onPress={() => setN(n - 1)}><Text>-</Text></Pressable>
      <Text style={{ fontSize: 18 }}>{n}</Text>
      <Pressable onPress={() => setN(n + 1)}><Text>+</Text></Pressable>
    </View>
  );
}
```

Simpan di `src/counter.tsx`, lalu `npx github:fadhelmurphy/xp build`. Tidak perlu `import React`.

## Aturan dasar

- Satu file satu komponen, dengan `export default`. Nama file jadi nama komponen (`counter.tsx` dipakai sebagai `xp:ui/counter`).
- Tipe parameter pertama komponen dipakai sebagai tipe props di app konsumen. Tulis tipenya dengan jelas.
- Props harus bisa di-JSON-kan: string, angka, boolean, `null`, array, object. Function tidak bisa dioper dari luar.
- Hanya primitive di bawah yang bisa dipakai. `<div>`, `<span>`, dan tag HTML lain ditolak TypeScript.
- Teks harus ada di dalam `<Text>`.
- Komponen kecil boleh dibuat di file yang sama, atau di file lain yang di-import. Simpan file bantu di subfolder (misalnya `src/lib/`), karena setiap file langsung di `src/` dianggap komponen sendiri.

## Primitive

| Primitive | Props | Web | Android | iOS |
|---|---|---|---|---|
| `View` | `style`, `onSwipe`, `dragAxis`, `children` | `div` | `Column` / `Row` | `VStack` / `HStack` |
| `Text` | `style`, `numberOfLines`, `children` | `span` | `Text` | `Text` |
| `Image` | `src`, `alt`, `style` | `img` | `AsyncImage` | `AsyncImage` |
| `Pressable` | `onPress`, `onSwipe`, `dragAxis`, `disabled`, `style`, `children` | `div` + click | `clickable` | `Button` |
| `ScrollView` | `horizontal`, `lazy`, `style`, `children` | `div` + overflow | `verticalScroll` / `horizontalScroll`; `lazy`: `LazyColumn` / `LazyRow` | `ScrollView`; `lazy`: `LazyVStack` / `LazyHStack` |
| `TextInput` | `value`, `placeholder`, `onChangeText`, `secure`, `style` | `input` | `BasicTextField` | `TextField` / `SecureField` |
| `Modal` | `visible`, `onRequestClose`, `style`, `children` | overlay | `Dialog` | `.sheet` |
| `NativeView` | `name`, `props`, `onEvent`, `style`, `children` | `div` berisi children | view yang didaftarkan app | view yang didaftarkan app |
| `Switch` | `value`, `onValueChange(boolean)`, `disabled`, `color` | `input type=checkbox role=switch` | `Switch` | `Toggle` |
| `Slider` | `value`, `min`, `max`, `step`, `onValueChange(number)`, `disabled`, `color` | `input type=range` | `Slider` | `Slider` |
| `ActivityIndicator` | `size` (`small`/`large`), `color` | lingkaran CSS berputar | `CircularProgressIndicator` | `ProgressView` |
| `Picker` | `value`, `options` (`{ label, value }[]`), `placeholder`, `onValueChange(string)`, `disabled` | `select` | kotak + `DropdownMenu` | `Menu` |

Semua primitive juga menerima `className` (class Tailwind, lihat [styling.md](styling.md)), `pressedStyle` / `hoverStyle` / `focusStyle` (lihat [Style](#style)), `testID` (untuk tes), dan `entering` (animasi masuk, lihat [Animasi](#animasi)).

### View

Kontainer flexbox. Default-nya kolom (`flexDirection: "column"`), sama seperti React Native.

```tsx
<View style={{ flexDirection: "row", justifyContent: "space-between", padding: 16 }}>
  <Text>Kiri</Text>
  <Text>Kanan</Text>
</View>
```

### Text

`numberOfLines` memotong teks dengan elipsis.

```tsx
<Text style={{ fontSize: 16, fontWeight: "600", color: "#1F2328" }} numberOfLines={2}>
  {judul}
</Text>
```

### Image

Ukurannya perlu ditentukan lewat `style`, karena gambar dimuat setelah layout.

```tsx
<Image src="https://cdn.kamu/banner.png" alt="Banner promo" style={{ width: "100%", height: 160, borderRadius: 12 }} />
```

### Pressable

Area yang bisa ditekan. Isinya bebas.

```tsx
<Pressable onPress={kirim} disabled={!valid} style={{ padding: 12, backgroundColor: valid ? "#1F6FEB" : "#8C959F" }}>
  <Text style={{ color: "#FFFFFF" }}>Kirim</Text>
</Pressable>
```

### ScrollView

```tsx
<ScrollView horizontal style={{ gap: 8 }}>
  {produk.map((p) => <Kartu key={p.id} produk={p} />)}
</ScrollView>
```

Belum ada mode paging, jadi belum bisa dipakai untuk carousel yang digeser.

Untuk daftar panjang (ratusan baris), pakai `lazy`: di Android dan iOS hanya baris yang terlihat yang dibuat view-nya. Logika komponennya tetap membuat semua elemen, jadi untuk ribuan baris tetap bagi per halaman.

### Switch, Slider, Picker

Input terkontrol seperti `TextInput`: tampilannya mengikuti `value`, perubahan datang lewat `onValueChange`.

```tsx
const [on, setOn] = useState(true);
const [vol, setVol] = useState(40);
const [kota, setKota] = useState("");

<Switch value={on} onValueChange={setOn} />
<Slider value={vol} min={0} max={100} step={5} onValueChange={setVol} />
<Picker value={kota} placeholder="Pilih kota" options={[{ label: "Jakarta", value: "jkt" }, { label: "Bandung", value: "bdg" }]} onValueChange={setKota} />
```

Komponen siap pakai di atasnya (tombol, kartu, form, dialog, toast, dan lain-lain) ada di [UI kit](ui.md).

### TextInput

Selalu dipakai sebagai controlled input: simpan nilainya di state.

```tsx
const [email, setEmail] = useState("");

<TextInput value={email} onChangeText={setEmail} placeholder="Email" style={{ borderWidth: 1, borderColor: "#D0D7DE", padding: 10 }} />
<TextInput value={pin} onChangeText={setPin} placeholder="PIN" secure />
```

### Modal

Ditampilkan kalau `visible` bernilai `true`. `onRequestClose` dipanggil saat pengguna menutupnya (klik latar di web, tombol back di Android, swipe ke bawah di iOS). Ubah state-nya sendiri di situ.

```tsx
const [open, setOpen] = useState(false);

<Modal visible={open} onRequestClose={() => setOpen(false)}>
  <View style={{ padding: 20, gap: 12 }}>
    <Text>Isi modal</Text>
    <Pressable onPress={() => setOpen(false)}><Text>Tutup</Text></Pressable>
  </View>
</Modal>
```

### NativeView

Memakai view native milik app di dalam komponen: peta, video player, kamera, kalender, atau custom view yang sudah ada. Komponen hanya menyebut nama view-nya; app yang mendaftarkan view native dengan nama itu di `XPView`. Kode native-nya tetap di app, bundle JS tidak berubah.

```tsx
const [date, setDate] = useState<string | null>(null);

<NativeView
  name="calendar"
  props={{ minDate: Date.now() }}
  onEvent={(event, data) => event === "select" && setDate(String(data))}
  style={{ height: 320 }}
>
  <Text>Kalender tersedia di aplikasi.</Text>
</NativeView>
```

- `props`: data untuk view native, harus bisa jadi JSON. Setiap kali berubah, view native menerima nilai baru.
- `onEvent(event, data)`: dipanggil saat view native memanggil `emit(event, data)`.
- `style`: ukuran, margin, latar, dan sudut dipasang oleh xp di sekeliling view native.
- `children`: tampil di web, dan di app yang tidak mendaftarkan nama itu.

Mendaftarkan view di Android:

```kotlin
val calendar: XPNativeView = {
    AndroidView(
        factory = { CalendarView(it) },
        update = { view -> view.setOnDateChangeListener { _, y, m, d -> emit("select", "$y-${m + 1}-$d") } },
        modifier = modifier,
    )
}

XPView(base, "jadwal-kelas", nativeViews = mapOf("calendar" to calendar))
```

Di iOS:

```swift
XPView(base: base, name: "jadwal-kelas", nativeViews: [
    "calendar": { ctx in AnyView(Kalender(ctx: ctx)) }, // UIViewRepresentable, panggil ctx.emit("select", ...)
])
```

`xp build` mencatat nama view yang dipakai setiap komponen di `manifest.json` (`nativeViews`), supaya terlihat view apa saja yang harus didaftarkan app. Contoh lengkapnya ada di [`examples/jadwal-kelas.tsx`](../examples/jadwal-kelas.tsx), dengan app demo Android dan iOS yang mendaftarkan kalender bawaan masing-masing.

## Hooks

| Hook | Keterangan |
|---|---|
| `useState(awal)` | state lokal. Setter menerima nilai atau fungsi `(prev) => baru` |
| `useEffect(fn, deps?)` | jalan setelah render. Boleh mengembalikan fungsi cleanup. Tidak jalan saat SSR |
| `useMemo(fn, deps)` | simpan hasil hitungan sampai `deps` berubah |
| `useCallback(fn, deps)` | sama dengan `useMemo(() => fn, deps)` |
| `useRef(awal)` | object `{ current }` yang tetap sama di setiap render |

Aturannya sama dengan React: panggil hooks di level atas komponen, jangan di dalam `if` atau loop. Komponen async dan `setState` berantai tanpa henti di dalam effect akan error.

## Timer

`setTimeout`, `setInterval`, `clearTimeout`, dan `clearInterval` bisa dipakai di semua platform. Di Android dan iOS, SDK yang menjalankan timernya. Pasang timer di dalam `useEffect` dan bersihkan di cleanup, supaya timer berhenti saat komponen dilepas.

```tsx
useEffect(() => {
  const t = setTimeout(() => setIndex((i) => (i + 1) % count), 4000);
  return () => clearTimeout(t);
}, [index]);
```

Interval yang tertinggal (misalnya saat app di background) tidak dikejar; ia lanjut dari waktu sekarang.

## Swipe

`View` dan `Pressable` menerima `onSwipe`. Handler dipanggil dengan arahnya: `"left"`, `"right"`, `"up"`, atau `"down"`, kalau geserannya minimal 40 px (dp di Android, pt di iOS). Sumbu yang geserannya paling jauh yang dipakai. Tap biasa tetap sampai ke `onPress`.

```tsx
<View
  onSwipe={(dir) => {
    if (dir === "left") next();
    if (dir === "right") prev();
  }}
>
  …
</View>
```

Handler dipanggil setelah jari diangkat. Di web, elemen dengan `onSwipe` tetap bisa di-scroll vertikal di HP (`touch-action: pan-y`).

### Mengikuti jari

Dengan `dragAxis="x"` atau `dragAxis="y"`, elemen bergeser mengikuti jari di sumbu itu selama digeser, lalu kembali ke tempatnya (200 ms) saat dilepas. Biasanya dipakai bersama `onSwipe` dan `entering`, seperti di slider:

```tsx
<View dragAxis="x" onSwipe={(dir) => (dir === "left" ? next() : prev())}>
  <View key={index} entering={{ opacity: 0, translateX: 28 * direction, duration: 320 }}>…</View>
</View>
```

Gerakannya dijalankan langsung oleh platform (transform di web, `graphicsLayer` di Android, `offset` di iOS), tanpa menunggu JS. Komponen tidak menerima posisi jari selama digeser; yang sampai ke JS hanya arah swipe setelah dilepas.

## List dan key

Beri `key` pada elemen hasil `map`, supaya state tiap item tidak tertukar saat urutan berubah.

```tsx
{items.map((item) => (
  <View key={item.id}><Text>{item.nama}</Text></View>
))}
```

`key` yang diganti juga membuat elemen dibuat ulang. Ini berguna untuk memicu animasi `entering`, misalnya saat slide berganti.

`Fragment` tersedia lewat `<>...</>`.

## Style

Styling lewat prop `style`, berupa object, atau `className` berisi class Tailwind yang diubah menjadi `style` saat build (lihat [styling.md](styling.md)). Angka berarti pixel (dp di Android, pt di iOS).

| Kelompok | Properti |
|---|---|
| Layout | `display` (`"flex"`, `"none"`, `"grid"`), `flex`, `flexDirection` (termasuk `*-reverse`), `flexGrow`, `flexShrink`, `flexWrap`, `justifyContent`, `alignItems`, `alignSelf`, `gap`, `columnGap`, `rowGap`, `gridColumns`, `gridColumnSpan` |
| Posisi | `position` (`"relative"` / `"absolute"`, relatif ke parent langsung), `top`, `right`, `bottom`, `left`, `zIndex`, `overflow` (`"hidden"`) |
| Ukuran | `width`, `height`, `minWidth`, `maxWidth`, `minHeight`, `maxHeight` (angka, `"50%"`, atau satuan layar `"100vh"` / `"100vw"`), `aspectRatio` |
| Jarak | `padding*`, `margin*` (per sisi juga; margin boleh `"auto"`) |
| Tampilan | `backgroundColor`, `backgroundImage` (gradien linear), `borderRadius` (juga per pojok), `borderWidth` (juga per sisi), `borderColor`, `borderStyle`, `boxShadow`, `dividerWidth`, `dividerColor`, `opacity` |
| Transform | `scaleX`, `scaleY`, `translateX`, `translateY` (angka atau persen ukuran sendiri), `rotate` (derajat) |
| Teks | `color`, `fontSize`, `fontWeight`, `fontStyle`, `fontFamily`, `lineHeight`, `letterSpacing`, `textAlign`, `textDecorationLine`, `textTransform`, `whiteSpace`, `textOverflow`, `lineClamp` |
| Gambar | `objectFit` |
| Animasi | `transitionDuration` (ms), `transitionTimingFunction`, `animation` (`"spin"`, `"pulse"`, `"bounce"`, `"ping"`) |
| Khusus web | `cursor`, `userSelect`, `outlineStyle`, `pointerEvents` (juga iOS) |

Tulis warna sebagai hex (`"#1F6FEB"`, `"#1F6FEB80"` untuk transparan) supaya hasilnya sama di semua platform. Properti di luar daftar ini ditolak TypeScript.

Untuk style yang dipakai berulang, simpan di variabel biasa:

```tsx
const tombol = { padding: 12, borderRadius: 8, alignItems: "center" } as const;

<Pressable style={{ ...tombol, backgroundColor: "#1F6FEB" }}>…</Pressable>
```

Style saat elemen ditekan, disorot pointer, atau sedang diketik:

```tsx
<Pressable style={{ backgroundColor: "#1F6FEB" }} pressedStyle={{ opacity: 0.8 }} hoverStyle={{ backgroundColor: "#1A5FCC" }}>…</Pressable>
<TextInput style={{ borderWidth: 1, borderColor: "#D0D7DE" }} focusStyle={{ borderColor: "#1F6FEB" }} />
```

Ukuran layar dan mode gelap bisa dibaca langsung dengan `environment()` (`{ width, height, dark }`). Komponen yang memakai varian `md:`/`dark:` dari `className` dirender ulang otomatis saat nilainya berubah.

## Animasi

Komponen cukup menentukan nilai akhirnya. Animasinya dijalankan oleh platform (CSS transition di web, `animate*AsState` di Android, `.animation` di iOS).

Transisi saat style berubah. Yang bisa dianimasikan: `backgroundColor`, `opacity`, `width`, `height`, `borderColor`, `color`, dan transform (`scaleX`, `scaleY`, `translateX`, `translateY`, `rotate`).

```tsx
<View style={{ width: aktif ? 18 : 8, backgroundColor: aktif ? "#1F6FEB" : "#D0D7DE", transitionDuration: 250 }} />
```

Animasi masuk untuk elemen yang muncul setelah komponen tampil. Elemen bergerak dari nilai di `entering` ke posisi normalnya:

```tsx
<View key={index} entering={{ opacity: 0, translateX: 28, duration: 320 }}>…</View>
```

`entering` tidak jalan di render pertama, supaya HTML hasil SSR tidak berkedip.

## Yang tidak tersedia di device

Bundle native dijalankan di QuickJS (Android) dan JavaScriptCore (iOS), bukan di browser. Yang tidak ada:

- `document`, `window`, `localStorage`
- `fetch`, `XMLHttpRequest`. Data dikirim lewat props dari app.
- `Intl`. Format angka dan tanggal sebaiknya ditulis sendiri, jangan mengandalkan `toLocaleString`.

`xp build` memberi peringatan kalau bundle native memakai API di atas.

## Kompilasi ke native

`xp build` juga menerjemahkan komponen ke Kotlin (Android) dan Swift (iOS), supaya di build release komponen jalan sebagai kode native tanpa engine JS. Lihat komponen native di build release untuk [Android](../adapters/android/README.md#komponen-native-di-build-release) dan [iOS](../adapters/ios/README.md#komponen-native-di-build-release). Hampir semua kode komponen biasa bisa diterjemahkan: fungsi dan closure, `let`/`const`, destructuring di deklarasi dan parameter, spread, optional chaining, template string, `try/catch/finally`, `switch`, semua jenis loop, regex, `Map`, `Set`, `JSON`, `Math`, `Date.now()`, enum TypeScript, dan import antar file.

Yang belum bisa:

- `class`, `async`/`await`, generator, getter/setter
- `this`, `arguments`
- destructuring di assignment (`[a, b] = [b, a]`; di `const`/`let` boleh)
- `instanceof` selain `Array`, tagged template, BigInt
- `return`, `break`, atau `continue` di dalam `finally` (khusus Swift)

Komponen yang memakai salah satunya tetap di-build seperti biasa, hanya tanpa versi Kotlin dan Swift. `xp build` menyebut file dan barisnya:

```
⚠ belum bisa dikompilasi ke kode native (app tetap memakai bundle JS):
    src/promo.tsx:12:3 class belum didukung di target native
```

### Mode typed

Ada dua cara menerjemahkan komponen ke native, dan `xp build` memilih sendiri per komponen:

- **Mode typed** (dicoba lebih dulu). Compiler membaca file `.tsx` asli dengan type-checker TypeScript dan menulis Kotlin/Swift bertipe: `number` jadi `Double`, `string` jadi `String`, type alias dan interface jadi class, array jadi `List`/array Swift, JSX jadi pemanggilan `el("View", ...)`. Hasilnya dirender langsung oleh runtime typed di SDK (`XPTyped.kt`, `XPTyped.swift`): tanpa nilai dinamis, tanpa daftar operasi UI, tanpa JSON.
- **Mode dinamis** (cadangan). Bundle JS diterjemahkan apa adanya dengan nilai dinamis (`JsValue`), lalu UI-nya lewat operasi seperti bundle JS. Cakupannya lebih luas (lihat daftar di atas).

Di JVM, mode typed sekitar 2x lebih cepat daripada mode dinamis untuk `promo-slider` (mount 2,4x, tap 2x). Angka ini dari JVM desktop, bukan HP; coba sendiri dengan `KOTLINC=... node scripts/bench-native.mjs promo-slider`.

Di Android, runtime typed mencatat node mana yang berubah. Renderer Compose memakai pembungkus node yang sama selama node itu tidak berubah, jadi setelah event hanya bagian tree yang berubah yang dirender ulang Compose; dengan mode dinamis seluruh tree dirender ulang. Pencatatan ini menambah sekitar 5 µs per tap di JVM, sebagai ganti kerja Compose yang jauh lebih sedikit. Hematnya di sisi Compose belum diukur di HP.

Mode typed butuh tipe yang pasti. Komponen yang memakai salah satu hal berikut otomatis memakai mode dinamis:

- `any`, union yang isinya beda tipe (`string | number`), tuple, `as` yang mengubah tipe, `typeof`
- library npm, `class`, `async`, generator, label, `case` tanpa `break`
- spread props (`<View {...props}>`), spread object ke type alias, parameter rest
- khusus Swift: `throw`, `Object.keys/values/entries` (urutan kunci dictionary Swift tidak tetap), fungsi sebagai deps hook (closure Swift tidak punya identitas), `===` untuk array atau fungsi

`xp build` memberi tahu kalau sebuah komponen jatuh ke mode dinamis, beserta lokasinya:

```
⚠ Kotlin memakai mode dinamis, belum bisa mode typed:
    tests/fixtures/native/kitchen-sink.tsx:37:5 case tanpa break (fallthrough) belum didukung di mode typed
```

`XP_NATIVE_MODE=dynamic xp build ...` memaksa mode dinamis untuk semua komponen.

#### Eksperimen: mode compose (Android)

`compileTypedKotlin({ ..., compose: true })` menulis komponen sebagai fungsi `@Composable`: `useState` memakai `MutableState`, `useEffect` memakai `SideEffect`, dan Compose sendiri yang memilih komponen mana yang dirender ulang (runtime `typed/XPCompose.kt`, tanpa reconciler xp). Hasilnya sudah sama dengan bundle JS di semua skenario tes (`tests/native-compose.test.ts`, dijalankan dengan Recomposer Compose sungguhan).

Mode ini belum dipakai `xp build`. Di JVM, bagian logikanya (tanpa UI) masih lebih lambat daripada runtime typed: mount 72 µs vs 28 µs, tap 36 µs vs 10 µs untuk `promo-slider`. Keuntungannya baru terasa kalau renderer Compose juga ikut dirender ulang sebagian saja, dan itu harus diukur di HP.

Perbedaan kecil yang perlu diketahui di Swift: array tidak punya identitas, jadi `setItems(sama)` dan deps hook membandingkan isi array, bukan referensinya.

## Contoh lengkap

- [`examples/promo-modal.tsx`](../examples/promo-modal.tsx): kartu promo, modal, state, tombol nonaktif, hitung total.
- [`examples/promo-slider.tsx`](../examples/promo-slider.tsx): slider dengan tombol, titik indikator, swipe, autoplay (`setTimeout`), dan animasi.
