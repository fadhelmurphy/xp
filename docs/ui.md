# UI kit (`@xp/runtime/ui`)

Komponen siap pakai dengan gaya netral (mirip shadcn/ui). Semuanya komponen xp biasa yang ditulis dengan primitive dan `className`, jadi:

- tampil sama di web (SSR + hydrate), Android (Compose), dan iOS (SwiftUI);
- ikut dikompilasi ke Kotlin/Swift bertipe ([mode typed](runtime.md#mode-typed));
- mode gelap ikut otomatis (`dark:`).

```tsx
import { Button, Card, CardContent, CardHeader, CardTitle, Input } from "@xp/runtime/ui";

export default function Daftar() {
  const [nama, setNama] = useState("");
  return (
    <Card>
      <CardHeader>
        <CardTitle>Daftar kelas</CardTitle>
      </CardHeader>
      <CardContent>
        <Input label="Nama" value={nama} onChangeText={setNama} />
        <Button title="Kirim" block disabled={nama.length < 3} />
      </CardContent>
    </Card>
  );
}
```

Contoh semua komponen dalam satu layar: [`examples/ui-gallery.tsx`](../examples/ui-gallery.tsx).

## Komponen

| Kelompok | Komponen | Props utama |
|---|---|---|
| Tata letak | `VStack`, `HStack` | `gap`, `children` |
| | `Separator` | `vertical` |
| Tombol | `Button` | `title` atau `children`, `variant` (`default`, `secondary`, `outline`, `ghost`, `destructive`, `link`), `size` (`sm`, `md`, `lg`), `onPress`, `disabled`, `loading`, `block` |
| Kartu | `Card`, `CardHeader`, `CardTitle`, `CardDescription`, `CardContent`, `CardFooter` | `children` |
| Label kecil | `Badge` | `label`, `variant` (`default`, `secondary`, `outline`, `destructive`, `success`, `warning`) |
| | `Label`, `Kbd` | `text` / `keys` |
| | `Avatar` | `name` (inisial), `src`, `size` |
| Form | `Input` | `label`, `value`, `onChangeText`, `placeholder`, `secure`, `error`, `hint` |
| | `Select` | `label`, `value`, `options`, `placeholder`, `onValueChange` |
| | `Checkbox` | `checked`, `onCheckedChange`, `label` |
| | `RadioGroup` | `options`, `value`, `onValueChange`, `horizontal` |
| | `SwitchField` | `label`, `description`, `value`, `onValueChange` |
| | `SliderField` | `label`, `value`, `min`, `max`, `step`, `unit`, `onValueChange` |
| | `Stepper` | `value`, `min`, `max`, `step`, `onValueChange` |
| | `Chip` | `label`, `selected`, `onPress` |
| Navigasi | `Tabs` | `tabs`, `value`, `onValueChange` (isi tab ditulis sendiri) |
| | `Pagination` | `page`, `pageCount`, `onPageChange` |
| | `Breadcrumb` | `items`, `onPress(index)` |
| Isi | `AccordionItem` | `title`, `children`, `defaultOpen` |
| | `List`, `ListItem` | `lazy`; `title`, `subtitle`, `leading`, `trailing`, `chevron`, `onPress` |
| | `EmptyState` | `icon`, `title`, `description`, `action` |
| Umpan balik | `Alert` | `title`, `description`, `variant` (`default`, `info`, `success`, `warning`, `destructive`) |
| | `Progress` | `value` (0–100) |
| | `Spinner` | `size`, `color`, `label` |
| | `Skeleton` | `width` (%), `height`, `circle` |
| | `Toast` + `useToast()` | `const toast = useToast(); toast.show("Tersimpan")`, lalu `<Toast state={toast} />` |
| Lapisan | `Dialog` | `open`, `onOpenChange`, `title`, `description`, `children`, `footer` |
| | `Sheet` | `open`, `onOpenChange`, `title`, `children` (panel dari bawah) |

`Option` (untuk `Select`, `RadioGroup`, `Tabs`) adalah `{ label: string; value: string }`.

## Design token sendiri

Warna UI kit tidak ditulis langsung (`bg-neutral-900`), tapi lewat token semantik seperti shadcn/ui: `bg-primary`, `text-muted-foreground`, `border-border`, dan seterusnya. Nilai bawaannya ada di [`runtime/ui/theme.css`](../runtime/ui/theme.css). Untuk design system sendiri, timpa token itu dengan `@theme` di file CSS yang di-import komponen Anda:

```css
/* styles/brand.css */
@theme {
  --color-primary: #e11d48;            /* tombol utama, checkbox, switch, progress */
  --color-primary-foreground: #ffffff; /* teks di atas primary */
  --color-primary-dark: #fb7185;       /* versi mode gelap */
  --color-border: #fda4af;
  --radius-md: 10px;                   /* radius ikut skala Tailwind (rounded-md, rounded-xl, ...) */
}
```

```tsx
import { Button } from "@xp/runtime/ui";
import "./styles/brand.css";
```

Token dibaca saat `xp build`, jadi hasilnya sama di web, Android, dan iOS, termasuk versi Kotlin/Swift bertipe. Tidak ada biaya saat runtime.

| Token | Dipakai untuk |
|---|---|
| `background`, `foreground` | latar dan teks utama (kartu, input, dialog) |
| `primary`, `primary-foreground` | tombol utama, badge, chip/checkbox/radio terpilih, switch, slider, progress, toast |
| `secondary`, `secondary-foreground` | tombol secondary, daftar tab, `Kbd` |
| `muted`, `muted-foreground` | avatar, skeleton, jalur progress; teks keterangan |
| `accent` | latar saat ditekan (outline, ghost, list) |
| `border`, `input`, `ring` | garis kartu/daftar, garis input, input saat fokus |
| `destructive`, `success`, `warning` (+ `-foreground`) | tombol/badge/error |

Setiap token punya pasangan `-dark` untuk mode gelap (mis. `--color-background-dark`).

Cara lain:

- Hampir semua komponen menerima `className`; class itu ditambahkan setelah class bawaan, jadi yang Anda tulis menang.
- Untuk perubahan yang lebih dari warna (bentuk, susunan), salin komponennya dari [`runtime/ui/index.tsx`](../runtime/ui/index.tsx) ke proyek Anda; komponen itu tetap jalan di semua platform.

## Yang sudah dites

`examples/ui-gallery.tsx` dijalankan di bundle JS, Kotlin dinamis, Swift dinamis, Kotlin bertipe, Swift bertipe, dan mode compose, lalu tree-nya dibandingkan setelah setiap langkah (ketik nama, pilih kota, radio, checkbox, tab, switch, slider, stepper, chip, accordion, halaman, dialog, sheet, toast dengan timer, mode gelap). Tampilan web dicek lewat SSR. Tampilan Compose dan SwiftUI untuk `Switch`, `Slider`, `ActivityIndicator`, `Picker`, dan `ScrollView lazy` belum pernah dijalankan di emulator/simulator.
