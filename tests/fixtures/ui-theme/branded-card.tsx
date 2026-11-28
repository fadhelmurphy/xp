// UI kit dengan design token sendiri (brand.css).
import { Button, Card, CardContent, CardHeader, CardTitle } from "@xp/runtime/ui";
import "./brand.css";

export default function BrandedCard() {
  return (
    <Card testID="kartu">
      <CardHeader>
        <CardTitle>Promo</CardTitle>
      </CardHeader>
      <CardContent>
        <Button title="Ambil" testID="ambil" />
      </CardContent>
    </Card>
  );
}
