// UI kit @xp/runtime/ui: token warna bawaan dan token milik pemakai (@theme di CSS komponen).
import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";
import { mkdtempSync, readFileSync } from "node:fs";
import { tmpdir } from "node:os";
import path from "node:path";
import { test } from "node:test";
import { runJs } from "./native/scenarios";

const ROOT = path.resolve(import.meta.dirname, "..");

function build(dir: string, only: string) {
  const out = mkdtempSync(path.join(tmpdir(), "xp-ui-"));
  execFileSync(process.execPath, ["cli/xp.mjs", "build", dir, "--only", only, "--out", out, "--yes"], { cwd: ROOT, stdio: "pipe" });
  return out;
}

async function ssr(dist: string, name: string): Promise<string> {
  const m = JSON.parse(readFileSync(path.join(dist, "manifest.json"), "utf8"));
  const mod = { exports: {} as any };
  new Function("module", "exports", readFileSync(path.join(dist, m.components[name].ssr.file), "utf8"))(mod, mod.exports);
  const r = await mod.exports.renderHTML({});
  return typeof r === "string" ? r : r.html;
}

function find(tree: any[], testID: string): any {
  for (const n of tree) {
    if (n?.props?.testID === testID) return n;
    const hit = n?.children && find(n.children, testID);
    if (hit) return hit;
  }
}

test("token bawaan: warna netral", () => {
  const dist = build("examples", "ui-gallery");
  const [tree] = runJs(dist, { component: "ui-gallery", props: {}, env: { width: 400, height: 800, dark: false }, steps: [] });
  assert.equal(find(tree, "daftar").props.style.backgroundColor, "#171717");
});

test("token milik pemakai menimpa bawaan, di native dan web", async () => {
  const dist = build("tests/fixtures/ui-theme", "branded-card");
  const [tree] = runJs(dist, { component: "branded-card", props: {}, env: { width: 400, height: 800, dark: false }, steps: [] });
  const button = find(tree, "ambil");
  assert.equal(button.props.style.backgroundColor, "#e11d48");
  const card = find(tree, "kartu");
  assert.equal(card.props.style.borderColor, "#fda4af");
  assert.equal(card.props.style.borderRadius, 24);
  const html = await ssr(dist, "branded-card");
  assert.match(html, /background-color:#e11d48/);
  assert.match(html, /border-radius:24px/);
});
