// @xp/runtime/ui: komponen siap pakai di atas primitive xp, gaya netral (mirip shadcn/ui).
//
// import { Button, Card, Input } from "@xp/runtime/ui";
//
// Warna mengikuti token di ./theme.css (bg-primary, text-muted-foreground, ...); ganti token itu
// dengan @theme di CSS komponen Anda untuk memakai design system sendiri.
//
// Semuanya komponen xp biasa (className Tailwind + primitive), jadi jalan sama di web, Android,
// dan iOS, dan ikut dikompilasi ke Kotlin/Swift bertipe. Tampilan bisa diubah lewat `className`
// (digabung setelah class bawaan) atau dengan menyalin komponennya ke proyek sendiri.
import {
  ActivityIndicator,
  Image,
  Modal,
  Picker,
  Pressable,
  ScrollView,
  Slider,
  Switch,
  Text,
  TextInput,
  View,
  useEffect,
  useState,
  type Child,
  type PickerOption,
} from "@xp/runtime";
import "./theme.css";

export type Option = PickerOption;

/** Gabung class bawaan dengan class dari pemakai. */
function cx(base: string, extra?: string): string {
  return extra ? `${base} ${extra}` : base;
}

// ---------------------------------------------------------------------------------------------
// Tata letak

type StackProps = { children?: Child; gap?: number; className?: string };

/** Susun ke bawah dengan jarak `gap` (dp/px). */
export function VStack({ children, gap = 12, className }: StackProps) {
  return (
    <View className={cx("flex-col", className)} style={{ gap }}>
      {children}
    </View>
  );
}

/** Susun ke samping, rata tengah secara vertikal. */
export function HStack({ children, gap = 8, className }: StackProps) {
  return (
    <View className={cx("flex-row items-center", className)} style={{ gap }}>
      {children}
    </View>
  );
}

type SeparatorProps = { vertical?: boolean; className?: string };

export function Separator({ vertical = false, className }: SeparatorProps) {
  return <View className={cx(vertical ? "w-px self-stretch bg-muted dark:bg-secondary-dark" : "h-px w-full bg-muted dark:bg-secondary-dark", className)} />;
}

// ---------------------------------------------------------------------------------------------
// Tombol

const BUTTON_VARIANTS: Record<string, string> = {
  default: "bg-primary active:opacity-80 dark:bg-primary-dark ",
  secondary: "bg-secondary active:bg-accent dark:bg-secondary-dark dark:active:bg-accent-dark",
  outline: "border border-border bg-background active:bg-accent dark:border-border-dark dark:bg-background-dark dark:active:bg-accent-dark",
  ghost: "active:bg-accent dark:active:bg-accent-dark",
  destructive: "bg-destructive active:opacity-80",
  link: "",
};

const BUTTON_TEXT: Record<string, string> = {
  default: "text-primary-foreground dark:text-primary-foreground-dark",
  secondary: "text-foreground dark:text-foreground-dark",
  outline: "text-foreground dark:text-foreground-dark",
  ghost: "text-foreground dark:text-foreground-dark",
  destructive: "text-destructive-foreground",
  link: "text-foreground underline dark:text-foreground-dark",
};

const BUTTON_SIZES: Record<string, string> = {
  sm: "h-8 rounded-md px-3",
  md: "h-10 rounded-md px-4",
  lg: "h-12 rounded-lg px-6",
};

const BUTTON_TEXT_SIZES: Record<string, string> = { sm: "text-xs", md: "text-sm", lg: "text-base" };

type ButtonProps = {
  title?: string;
  children?: Child;
  variant?: "default" | "secondary" | "outline" | "ghost" | "destructive" | "link";
  size?: "sm" | "md" | "lg";
  onPress?: () => void;
  disabled?: boolean;
  /** Tampilkan indikator loading dan nonaktifkan tombol. */
  loading?: boolean;
  /** Lebar penuh. */
  block?: boolean;
  testID?: string;
  className?: string;
};

export function Button({ title, children, variant = "default", size = "md", onPress, disabled = false, loading = false, block = false, testID, className }: ButtonProps) {
  const off = disabled || loading;
  return (
    <Pressable
      testID={testID}
      onPress={onPress}
      disabled={off}
      className={cx(`flex-row items-center justify-center gap-2 ${BUTTON_VARIANTS[variant] ?? ""} ${BUTTON_SIZES[size] ?? ""} ${block ? "w-full" : "self-start"} ${off ? "opacity-50" : ""}`, className)}
    >
      {loading ? <ActivityIndicator size="small" className={BUTTON_TEXT[variant] ?? ""} /> : null}
      {title ? <Text className={`font-medium ${BUTTON_TEXT[variant] ?? ""} ${BUTTON_TEXT_SIZES[size] ?? ""}`}>{title}</Text> : null}
      {children}
    </Pressable>
  );
}

// ---------------------------------------------------------------------------------------------
// Kartu

type BoxProps = { children?: Child; className?: string; testID?: string };

export function Card({ children, className, testID }: BoxProps) {
  return (
    <View testID={testID} className={cx("rounded-xl border border-border bg-background shadow-sm dark:border-border-dark dark:bg-background-dark", className)}>
      {children}
    </View>
  );
}

export function CardHeader({ children, className }: BoxProps) {
  return <View className={cx("gap-1.5 p-6", className)}>{children}</View>;
}

type TextBoxProps = { children?: Child; className?: string };

export function CardTitle({ children, className }: TextBoxProps) {
  return <Text className={cx("text-lg font-semibold text-foreground dark:text-foreground-dark", className)}>{children}</Text>;
}

export function CardDescription({ children, className }: TextBoxProps) {
  return <Text className={cx("text-sm text-muted-foreground dark:text-muted-foreground-dark", className)}>{children}</Text>;
}

export function CardContent({ children, className }: BoxProps) {
  return <View className={cx("px-6 pb-6", className)}>{children}</View>;
}

export function CardFooter({ children, className }: BoxProps) {
  return <View className={cx("flex-row items-center gap-2 px-6 pb-6", className)}>{children}</View>;
}

// ---------------------------------------------------------------------------------------------
// Teks & label kecil

const BADGE_VARIANTS: Record<string, string> = {
  default: "bg-primary dark:bg-primary-dark",
  secondary: "bg-secondary dark:bg-secondary-dark",
  outline: "border border-border dark:border-border-dark",
  destructive: "bg-destructive",
  success: "bg-success",
  warning: "bg-warning",
};

const BADGE_TEXT: Record<string, string> = {
  default: "text-primary-foreground dark:text-primary-foreground-dark",
  secondary: "text-foreground dark:text-foreground-dark",
  outline: "text-foreground dark:text-foreground-dark",
  destructive: "text-destructive-foreground",
  success: "text-success-foreground",
  warning: "text-warning-foreground",
};

type BadgeProps = { label: string; variant?: "default" | "secondary" | "outline" | "destructive" | "success" | "warning"; className?: string };

export function Badge({ label, variant = "default", className }: BadgeProps) {
  return (
    <View className={cx(`self-start rounded-full px-2.5 py-0.5 ${BADGE_VARIANTS[variant] ?? ""}`, className)}>
      <Text className={`text-xs font-semibold ${BADGE_TEXT[variant] ?? ""}`}>{label}</Text>
    </View>
  );
}

type LabelProps = { text: string; className?: string };

export function Label({ text, className }: LabelProps) {
  return <Text className={cx("text-sm font-medium text-foreground dark:text-foreground-dark", className)}>{text}</Text>;
}

type KbdProps = { keys: string };

/** Tombol keyboard, mis. `<Kbd keys="Ctrl K" />`. */
export function Kbd({ keys }: KbdProps) {
  return (
    <View className="self-start rounded border border-border bg-secondary px-1.5 py-0.5 dark:border-input-dark dark:bg-secondary-dark">
      <Text className="font-mono text-xs text-muted-foreground dark:text-muted-foreground-dark">{keys}</Text>
    </View>
  );
}

// ---------------------------------------------------------------------------------------------
// Avatar

const AVATAR_SIZES: Record<string, string> = { sm: "h-8 w-8", md: "h-10 w-10", lg: "h-14 w-14" };
const AVATAR_TEXT: Record<string, string> = { sm: "text-xs", md: "text-sm", lg: "text-lg" };

type AvatarProps = { name: string; src?: string; size?: "sm" | "md" | "lg"; className?: string };

/** Huruf depan dari nama, maksimal dua. */
function initials(name: string): string {
  const parts = name.trim().split(" ");
  let out = "";
  for (const p of parts) {
    if (p.length > 0 && out.length < 2) out = out + p.charAt(0).toUpperCase();
  }
  return out;
}

export function Avatar({ name, src, size = "md", className }: AvatarProps) {
  const box = cx(`items-center justify-center overflow-hidden rounded-full bg-muted dark:bg-secondary-dark ${AVATAR_SIZES[size] ?? ""}`, className);
  if (src) return <Image src={src} alt={name} className={box} />;
  return (
    <View className={box}>
      <Text className={`font-medium text-muted-foreground dark:text-muted-foreground-dark ${AVATAR_TEXT[size] ?? ""}`}>{initials(name)}</Text>
    </View>
  );
}

// ---------------------------------------------------------------------------------------------
// Form

type InputProps = {
  label?: string;
  value: string;
  onChangeText?: (text: string) => void;
  placeholder?: string;
  secure?: boolean;
  /** Pesan error di bawah input; border jadi merah. */
  error?: string;
  /** Keterangan di bawah input. */
  hint?: string;
  testID?: string;
  className?: string;
};

export function Input({ label, value, onChangeText, placeholder, secure = false, error, hint, testID, className }: InputProps) {
  return (
    <View className={cx("gap-1.5", className)}>
      {label ? <Label text={label} /> : null}
      <TextInput
        testID={testID}
        value={value}
        onChangeText={onChangeText}
        placeholder={placeholder}
        secure={secure}
        className={`h-10 rounded-md border bg-background px-3 text-sm text-foreground dark:bg-background-dark dark:text-foreground-dark ${error ? "border-destructive" : "border-input focus:border-ring dark:border-input-dark"}`}
      />
      {error ? <Text className="text-xs text-destructive">{error}</Text> : hint ? <Text className="text-xs text-muted-foreground">{hint}</Text> : null}
    </View>
  );
}

type CheckboxProps = { checked: boolean; onCheckedChange?: (checked: boolean) => void; label?: string; disabled?: boolean; testID?: string };

export function Checkbox({ checked, onCheckedChange, label, disabled = false, testID }: CheckboxProps) {
  return (
    <Pressable testID={testID} disabled={disabled} onPress={() => onCheckedChange?.(!checked)} className={`flex-row items-center gap-2 self-start ${disabled ? "opacity-50" : ""}`}>
      <View className={`h-5 w-5 items-center justify-center rounded border ${checked ? "border-primary bg-primary dark:border-primary-dark dark:bg-primary-dark" : "border-input bg-background dark:bg-background-dark"}`}>
        {checked ? <Text className="text-xs font-bold text-primary-foreground dark:text-primary-foreground-dark">✓</Text> : null}
      </View>
      {label ? <Text className="text-sm text-foreground dark:text-foreground-dark">{label}</Text> : null}
    </Pressable>
  );
}

type RadioGroupProps = { options: Option[]; value?: string; onValueChange?: (value: string) => void; horizontal?: boolean; testID?: string };

export function RadioGroup({ options, value, onValueChange, horizontal = false, testID }: RadioGroupProps) {
  return (
    <View testID={testID} className={horizontal ? "flex-row flex-wrap gap-4" : "gap-3"}>
      {options.map((o) => (
        <Pressable key={o.value} testID={testID ? `${testID}-${o.value}` : undefined} onPress={() => onValueChange?.(o.value)} className="flex-row items-center gap-2 self-start">
          <View className={`h-5 w-5 items-center justify-center rounded-full border ${o.value === value ? "border-primary dark:border-primary-dark" : "border-input"}`}>
            {o.value === value ? <View className="h-2.5 w-2.5 rounded-full bg-primary dark:bg-primary-dark" /> : null}
          </View>
          <Text className="text-sm text-foreground dark:text-foreground-dark">{o.label}</Text>
        </Pressable>
      ))}
    </View>
  );
}

type SwitchFieldProps = { label: string; description?: string; value: boolean; onValueChange?: (value: boolean) => void; disabled?: boolean; testID?: string };

/** Switch dengan label di kiri, seperti baris pengaturan. */
export function SwitchField({ label, description, value, onValueChange, disabled = false, testID }: SwitchFieldProps) {
  return (
    <View className="flex-row items-center justify-between gap-4">
      <View className="flex-1 gap-0.5">
        <Label text={label} />
        {description ? <Text className="text-xs text-muted-foreground">{description}</Text> : null}
      </View>
      <Switch testID={testID} value={value} onValueChange={onValueChange} disabled={disabled} className="text-primary dark:text-primary-dark" />
    </View>
  );
}

type SliderFieldProps = {
  label?: string;
  value: number;
  min?: number;
  max?: number;
  step?: number;
  onValueChange?: (value: number) => void;
  /** Tampilkan nilai di kanan label. */
  showValue?: boolean;
  /** Teks setelah nilai, mis. "%". */
  unit?: string;
  testID?: string;
};

export function SliderField({ label, value, min = 0, max = 100, step = 1, onValueChange, showValue = true, unit = "", testID }: SliderFieldProps) {
  return (
    <View className="gap-2">
      {label ? (
        <View className="flex-row items-center justify-between">
          <Label text={label} />
          {showValue ? <Text className="text-sm text-muted-foreground">{`${value}${unit}`}</Text> : null}
        </View>
      ) : null}
      <Slider testID={testID} value={value} min={min} max={max} step={step} onValueChange={onValueChange} className="text-primary dark:text-primary-dark" />
    </View>
  );
}

type SelectProps = { label?: string; value?: string; options: Option[]; placeholder?: string; onValueChange?: (value: string) => void; disabled?: boolean; testID?: string };

export function Select({ label, value, options, placeholder = "Pilih...", onValueChange, disabled = false, testID }: SelectProps) {
  return (
    <View className="gap-1.5">
      {label ? <Label text={label} /> : null}
      <Picker
        testID={testID}
        value={value}
        options={options}
        placeholder={placeholder}
        onValueChange={onValueChange}
        disabled={disabled}
        className="h-10 rounded-md border border-input bg-background px-3 text-sm text-foreground dark:border-input-dark dark:bg-background-dark dark:text-foreground-dark"
      />
    </View>
  );
}

type StepperProps = { value: number; min?: number; max?: number; step?: number; onValueChange?: (value: number) => void; testID?: string };

/** Tombol − angka + untuk jumlah. */
export function Stepper({ value, min = 0, max = 99, step = 1, onValueChange, testID }: StepperProps) {
  return (
    <View testID={testID} className="flex-row items-center self-start rounded-md border border-input dark:border-input-dark">
      <Pressable testID={testID ? `${testID}-minus` : undefined} disabled={value <= min} onPress={() => onValueChange?.(Math.max(min, value - step))} className={`h-9 w-9 items-center justify-center active:bg-accent ${value <= min ? "opacity-40" : ""}`}>
        <Text className="text-lg text-foreground dark:text-foreground-dark">−</Text>
      </Pressable>
      <Text className="min-w-10 text-center text-sm font-medium text-foreground dark:text-foreground-dark">{value}</Text>
      <Pressable testID={testID ? `${testID}-plus` : undefined} disabled={value >= max} onPress={() => onValueChange?.(Math.min(max, value + step))} className={`h-9 w-9 items-center justify-center active:bg-accent ${value >= max ? "opacity-40" : ""}`}>
        <Text className="text-lg text-foreground dark:text-foreground-dark">+</Text>
      </Pressable>
    </View>
  );
}

type ChipProps = { label: string; selected?: boolean; onPress?: () => void; testID?: string };

export function Chip({ label, selected = false, onPress, testID }: ChipProps) {
  return (
    <Pressable
      testID={testID}
      onPress={onPress}
      className={`self-start rounded-full border px-3 py-1.5 ${selected ? "border-primary bg-primary dark:border-primary-dark dark:bg-primary-dark" : "border-input bg-background active:bg-accent dark:border-input-dark dark:bg-background-dark"}`}
    >
      <Text className={`text-sm ${selected ? "text-primary-foreground dark:text-primary-foreground-dark" : "text-foreground dark:text-foreground-dark"}`}>{label}</Text>
    </Pressable>
  );
}

// ---------------------------------------------------------------------------------------------
// Navigasi

type TabsProps = { tabs: Option[]; value: string; onValueChange?: (value: string) => void; testID?: string };

/** Daftar tab. Isi tab ditulis sendiri: `{tab === "akun" ? <Akun /> : <Sandi />}`. */
export function Tabs({ tabs, value, onValueChange, testID }: TabsProps) {
  return (
    <View testID={testID} className="flex-row self-start rounded-lg bg-secondary p-1 dark:bg-secondary-dark">
      {tabs.map((t) => (
        <Pressable
          key={t.value}
          testID={testID ? `${testID}-${t.value}` : undefined}
          onPress={() => onValueChange?.(t.value)}
          className={`rounded-md px-3 py-1.5 ${t.value === value ? "bg-background shadow-sm dark:bg-background-dark" : ""}`}
        >
          <Text className={`text-sm font-medium ${t.value === value ? "text-foreground dark:text-foreground-dark" : "text-muted-foreground"}`}>{t.label}</Text>
        </Pressable>
      ))}
    </View>
  );
}

type PaginationProps = { page: number; pageCount: number; onPageChange?: (page: number) => void; testID?: string };

export function Pagination({ page, pageCount, onPageChange, testID }: PaginationProps) {
  return (
    <View testID={testID} className="flex-row items-center gap-2">
      <Button title="‹ Sebelumnya" variant="outline" size="sm" disabled={page <= 1} onPress={() => onPageChange?.(page - 1)} testID={testID ? `${testID}-prev` : undefined} />
      <Text className="text-sm text-muted-foreground dark:text-muted-foreground-dark">{`${page} / ${pageCount}`}</Text>
      <Button title="Berikutnya ›" variant="outline" size="sm" disabled={page >= pageCount} onPress={() => onPageChange?.(page + 1)} testID={testID ? `${testID}-next` : undefined} />
    </View>
  );
}

type BreadcrumbProps = { items: string[]; onPress?: (index: number) => void };

export function Breadcrumb({ items, onPress }: BreadcrumbProps) {
  return (
    <View className="flex-row flex-wrap items-center gap-1.5">
      {items.map((label, i) => (
        <View key={`${i}`} className="flex-row items-center gap-1.5">
          {i > 0 ? <Text className="text-sm text-muted-foreground">/</Text> : null}
          <Pressable onPress={() => onPress?.(i)}>
            <Text className={`text-sm ${i === items.length - 1 ? "font-medium text-foreground dark:text-foreground-dark" : "text-muted-foreground"}`}>{label}</Text>
          </Pressable>
        </View>
      ))}
    </View>
  );
}

// ---------------------------------------------------------------------------------------------
// Isi & daftar

type AccordionItemProps = { title: string; children?: Child; defaultOpen?: boolean; testID?: string };

/** Satu bagian yang bisa dibuka-tutup. Susun beberapa untuk accordion. */
export function AccordionItem({ title, children, defaultOpen = false, testID }: AccordionItemProps) {
  const [open, setOpen] = useState(defaultOpen);
  return (
    <View className="border-b border-border dark:border-border-dark">
      <Pressable testID={testID} onPress={() => setOpen(!open)} className="flex-row items-center justify-between py-4">
        <Text className="flex-1 text-sm font-medium text-foreground dark:text-foreground-dark">{title}</Text>
        <Text className="text-muted-foreground" style={{ rotate: open ? 180 : 0, transitionDuration: 200 }}>
          ⌄
        </Text>
      </Pressable>
      {open ? <View className="pb-4">{children}</View> : null}
    </View>
  );
}

type ListItemProps = {
  title: string;
  subtitle?: string;
  /** Di kiri, mis. Avatar. */
  leading?: Child;
  /** Teks kecil di kanan, mis. waktu atau harga. */
  trailing?: string;
  /** Tampilkan › di kanan. */
  chevron?: boolean;
  onPress?: () => void;
  testID?: string;
};

export function ListItem({ title, subtitle, leading, trailing, chevron = false, onPress, testID }: ListItemProps) {
  return (
    <Pressable testID={testID} onPress={onPress} className="flex-row items-center gap-3 px-4 py-3 active:bg-accent dark:active:bg-accent-dark">
      {leading}
      <View className="flex-1 gap-0.5">
        <Text className="text-sm font-medium text-foreground dark:text-foreground-dark" numberOfLines={1}>
          {title}
        </Text>
        {subtitle ? (
          <Text className="text-xs text-muted-foreground" numberOfLines={2}>
            {subtitle}
          </Text>
        ) : null}
      </View>
      {trailing ? <Text className="text-xs text-muted-foreground">{trailing}</Text> : null}
      {chevron ? <Text className="text-lg text-muted-foreground">›</Text> : null}
    </Pressable>
  );
}

type ListProps = { children?: Child; lazy?: boolean; className?: string };

/** Kontainer daftar dengan garis pemisah. `lazy` untuk daftar panjang (dirender sebagian di native). */
export function List({ children, lazy = false, className }: ListProps) {
  return (
    <ScrollView lazy={lazy} className={cx("divide-y divide-border rounded-xl border border-border bg-background dark:divide-border-dark dark:border-border-dark dark:bg-background-dark", className)}>
      {children}
    </ScrollView>
  );
}

type EmptyStateProps = { icon?: string; title: string; description?: string; action?: Child };

export function EmptyState({ icon = "📭", title, description, action }: EmptyStateProps) {
  return (
    <View className="items-center gap-2 rounded-xl border border-dashed border-input px-6 py-10 dark:border-input-dark">
      <Text className="text-4xl">{icon}</Text>
      <Text className="text-base font-semibold text-foreground dark:text-foreground-dark">{title}</Text>
      {description ? <Text className="text-center text-sm text-muted-foreground">{description}</Text> : null}
      {action}
    </View>
  );
}

// ---------------------------------------------------------------------------------------------
// Umpan balik

const ALERT_VARIANTS: Record<string, string> = {
  default: "border-border bg-background dark:border-border-dark dark:bg-background-dark",
  info: "border-blue-200 bg-blue-50",
  success: "border-green-200 bg-green-50",
  warning: "border-amber-200 bg-amber-50",
  destructive: "border-red-200 bg-red-50",
};

const ALERT_TEXT: Record<string, string> = {
  default: "text-foreground dark:text-foreground-dark",
  info: "text-blue-900",
  success: "text-green-900",
  warning: "text-amber-900",
  destructive: "text-red-900",
};

const ALERT_ICONS: Record<string, string> = { default: "ℹ️", info: "ℹ️", success: "✅", warning: "⚠️", destructive: "⛔" };

type AlertProps = { title: string; description?: string; variant?: "default" | "info" | "success" | "warning" | "destructive"; testID?: string };

export function Alert({ title, description, variant = "default", testID }: AlertProps) {
  return (
    <View testID={testID} className={`flex-row gap-3 rounded-lg border p-4 ${ALERT_VARIANTS[variant] ?? ""}`}>
      <Text className="text-base">{ALERT_ICONS[variant] ?? ""}</Text>
      <View className="flex-1 gap-1">
        <Text className={`text-sm font-semibold ${ALERT_TEXT[variant] ?? ""}`}>{title}</Text>
        {description ? <Text className={`text-sm opacity-80 ${ALERT_TEXT[variant] ?? ""}`}>{description}</Text> : null}
      </View>
    </View>
  );
}

type ProgressProps = { value: number; className?: string };

/** Bar progres 0–100. */
export function Progress({ value, className }: ProgressProps) {
  const v = Math.max(0, Math.min(100, value));
  return (
    <View className={cx("h-2 w-full overflow-hidden rounded-full bg-muted dark:bg-secondary-dark", className)}>
      <View className="h-full rounded-full bg-primary dark:bg-primary-dark" style={{ width: `${v}%`, transitionDuration: 300 }} />
    </View>
  );
}

/** `color` kosong = warna token primary. */
type SpinnerProps = { size?: "small" | "large"; color?: string; label?: string };

export function Spinner({ size = "small", color, label }: SpinnerProps) {
  return (
    <View className="flex-row items-center gap-2 self-start">
      <ActivityIndicator size={size} color={color} className="text-primary dark:text-primary-dark" />
      {label ? <Text className="text-sm text-muted-foreground">{label}</Text> : null}
    </View>
  );
}

type SkeletonProps = { width?: number; height?: number; circle?: boolean; className?: string };

/** Placeholder saat memuat. `width` dalam persen lebar parent; `circle` = bulat seukuran `height`. */
export function Skeleton({ width = 100, height = 16, circle = false, className }: SkeletonProps) {
  if (circle) return <View className={cx("animate-pulse rounded-full bg-muted dark:bg-secondary-dark", className)} style={{ width: height, height }} />;
  return <View className={cx("animate-pulse rounded-md bg-muted dark:bg-secondary-dark", className)} style={{ width: `${width}%`, height }} />;
}

// ---------------------------------------------------------------------------------------------
// Lapisan di atas layar

type DialogProps = {
  open: boolean;
  onOpenChange?: (open: boolean) => void;
  title: string;
  description?: string;
  children?: Child;
  /** Tombol di bawah, mis. Batal / Simpan. */
  footer?: Child;
  testID?: string;
};

export function Dialog({ open, onOpenChange, title, description, children, footer, testID }: DialogProps) {
  return (
    <Modal visible={open} onRequestClose={() => onOpenChange?.(false)}>
      <View testID={testID} className="w-full max-w-md gap-4 rounded-xl bg-background p-6 shadow-lg dark:bg-background-dark">
        <View className="gap-1.5">
          <Text className="text-lg font-semibold text-foreground dark:text-foreground-dark">{title}</Text>
          {description ? <Text className="text-sm text-muted-foreground">{description}</Text> : null}
        </View>
        {children}
        {footer ? <View className="flex-row justify-end gap-2">{footer}</View> : null}
      </View>
    </Modal>
  );
}

type SheetProps = { open: boolean; onOpenChange?: (open: boolean) => void; title?: string; children?: Child; testID?: string };

/** Panel dari bawah layar (bottom sheet). */
export function Sheet({ open, onOpenChange, title, children, testID }: SheetProps) {
  return (
    <Modal visible={open} onRequestClose={() => onOpenChange?.(false)} className="justify-end p-0">
      <View testID={testID} className="w-full gap-4 rounded-t-2xl bg-background p-6 pb-10 dark:bg-background-dark" entering={{ translateY: 80, opacity: 0, duration: 220 }}>
        <View className="h-1.5 w-10 self-center rounded-full bg-input" />
        {title ? <Text className="text-lg font-semibold text-foreground dark:text-foreground-dark">{title}</Text> : null}
        {children}
      </View>
    </Modal>
  );
}

/** State toast dari useToast. */
export type ToastState = { message: string; visible: boolean; show: (message: string) => void };

/** `const toast = useToast(); toast.show("Tersimpan")` lalu `<Toast state={toast} />`. */
export function useToast(duration = 2500): ToastState {
  const [message, setMessage] = useState("");
  const [seq, setSeq] = useState(0);
  const [visible, setVisible] = useState(false);
  useEffect(() => {
    if (seq === 0) return;
    const t = setTimeout(() => setVisible(false), duration);
    return () => clearTimeout(t);
  }, [seq, duration]);
  return {
    message,
    visible,
    show: (m: string) => {
      setMessage(m);
      setVisible(true);
      setSeq((s) => s + 1);
    },
  };
}

type ToastProps = { state: ToastState; testID?: string };

export function Toast({ state, testID }: ToastProps) {
  if (!state.visible) return null;
  return (
    <View testID={testID} className="absolute bottom-6 left-4 right-4 items-center" entering={{ translateY: 24, opacity: 0, duration: 200 }}>
      <View className="rounded-lg bg-primary px-4 py-3 shadow-lg dark:bg-primary-dark">
        <Text className="text-sm font-medium text-primary-foreground dark:text-primary-foreground-dark">{state.message}</Text>
      </View>
    </View>
  );
}
