// Galeri @xp/runtime/ui: semua komponen UI kit dalam satu layar.
import { Text, View, useState } from "@xp/runtime";
import {
  AccordionItem,
  Alert,
  Avatar,
  Badge,
  Breadcrumb,
  Button,
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
  Checkbox,
  Chip,
  Dialog,
  EmptyState,
  HStack,
  Input,
  Kbd,
  List,
  ListItem,
  Pagination,
  Progress,
  RadioGroup,
  Select,
  Separator,
  Sheet,
  Skeleton,
  SliderField,
  Spinner,
  Stepper,
  SwitchField,
  Tabs,
  Toast,
  VStack,
  useToast,
} from "@xp/runtime/ui";

const PLANS = [
  { label: "Bulanan", value: "monthly" },
  { label: "Tahunan", value: "yearly" },
];

const CITIES = [
  { label: "Jakarta", value: "jkt" },
  { label: "Bandung", value: "bdg" },
  { label: "Surabaya", value: "sby" },
];

const TABS = [
  { label: "Akun", value: "account" },
  { label: "Notifikasi", value: "notif" },
];

const TOPICS = ["IELTS", "TOEFL", "Speaking", "Grammar"];

export default function UiGallery() {
  const [tab, setTab] = useState("account");
  const [name, setName] = useState("");
  const [agree, setAgree] = useState(false);
  const [plan, setPlan] = useState("monthly");
  const [city, setCity] = useState("");
  const [notify, setNotify] = useState(true);
  const [volume, setVolume] = useState(40);
  const [qty, setQty] = useState(1);
  const [topic, setTopic] = useState("IELTS");
  const [page, setPage] = useState(1);
  const [dialog, setDialog] = useState(false);
  const [sheet, setSheet] = useState(false);
  const toast = useToast();

  return (
    <View className="gap-6 p-4">
      <Breadcrumb items={["Beranda", "Kelas", "IELTS"]} />

      <Card testID="card">
        <CardHeader>
          <HStack>
            <Avatar name="Fadhel Ijlal" />
            <VStack gap={2}>
              <CardTitle>Kelas IELTS Intensif</CardTitle>
              <CardDescription>8 minggu · target band 7</CardDescription>
            </VStack>
          </HStack>
        </CardHeader>
        <CardContent>
          <HStack>
            <Badge label="Baru" />
            <Badge label="Sisa 3 kursi" variant="warning" />
            <Badge label="Online" variant="outline" />
          </HStack>
        </CardContent>
        <CardFooter>
          <Button title="Daftar" testID="daftar" onPress={() => setDialog(true)} />
          <Button title="Detail" variant="outline" testID="detail" onPress={() => setSheet(true)} />
          <Button title="Simpan" variant="ghost" testID="simpan" onPress={() => toast.show("Tersimpan ke favorit")} />
        </CardFooter>
      </Card>

      <Tabs tabs={TABS} value={tab} onValueChange={setTab} testID="tabs" />
      {tab === "account" ? (
        <VStack>
          <Input label="Nama" value={name} onChangeText={setName} placeholder="Nama lengkap" testID="nama" error={name.length > 0 && name.length < 3 ? "Minimal 3 huruf" : undefined} />
          <Select label="Kota" value={city} options={CITIES} onValueChange={setCity} testID="kota" />
          <RadioGroup options={PLANS} value={plan} onValueChange={setPlan} horizontal testID="plan" />
          <Checkbox checked={agree} onCheckedChange={setAgree} label="Saya setuju dengan syarat" testID="setuju" />
        </VStack>
      ) : (
        <VStack>
          <SwitchField label="Email promo" description="Maksimal seminggu sekali" value={notify} onValueChange={setNotify} testID="notif" />
          <SliderField label="Volume" value={volume} onValueChange={setVolume} unit="%" testID="volume" />
        </VStack>
      )}

      <Separator />

      <HStack>
        <Text className="text-sm">Peserta</Text>
        <Stepper value={qty} min={1} max={5} onValueChange={setQty} testID="qty" />
        <Kbd keys="Ctrl K" />
      </HStack>

      <View className="flex-row flex-wrap gap-2">
        {TOPICS.map((t) => (
          <Chip key={t} label={t} selected={t === topic} onPress={() => setTopic(t)} testID={`topik-${t}`} />
        ))}
      </View>

      <Progress value={qty * 20} />
      <HStack>
        <Spinner label="Memuat jadwal" />
        <Skeleton width={40} height={12} />
      </HStack>

      <Alert title="Jadwal berubah" description="Kelas Sabtu dipindah ke Minggu." variant="info" />

      <List>
        <ListItem title="Sesi 1 · Listening" subtitle="Senin 19.00" trailing="60 mnt" chevron leading={<Avatar name="Rina" size="sm" />} />
        <ListItem title="Sesi 2 · Reading" subtitle="Rabu 19.00" trailing="60 mnt" chevron leading={<Avatar name="Budi" size="sm" />} />
      </List>

      <AccordionItem title="Apa saja yang dipelajari?" testID="faq">
        <Text className="text-sm text-neutral-600">Keempat skill IELTS, simulasi tes, dan feedback speaking.</Text>
      </AccordionItem>

      <Pagination page={page} pageCount={3} onPageChange={setPage} testID="hal" />

      <EmptyState title="Belum ada sertifikat" description="Selesaikan kelas untuk mendapatkannya." action={<Button title="Lihat kelas" variant="secondary" size="sm" />} />

      <Dialog
        open={dialog}
        onOpenChange={setDialog}
        title="Daftar kelas?"
        description={`${qty} peserta · paket ${plan === "monthly" ? "bulanan" : "tahunan"}`}
        footer={<Button title="Batal" variant="outline" testID="batal" onPress={() => setDialog(false)} />}
        testID="dialog"
      >
        <Text className="text-sm">Pembayaran bisa lewat transfer bank atau e-wallet.</Text>
      </Dialog>

      <Sheet open={sheet} onOpenChange={setSheet} title="Detail kelas" testID="sheet">
        <Text className="text-sm">Kelas online lewat Zoom, rekaman tersedia 30 hari.</Text>
        <Button title="Tutup" block testID="tutup" onPress={() => setSheet(false)} />
      </Sheet>

      <Toast state={toast} testID="toast" />
    </View>
  );
}
