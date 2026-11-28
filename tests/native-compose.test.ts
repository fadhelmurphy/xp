// Mode compose: komponen dikompilasi ke fungsi @Composable (cli/native-typed.mjs, compose: true) dan
// dijalankan dengan Recomposer Compose sungguhan. Tree hasilnya harus sama dengan bundle JS setelah
// setiap langkah skenario (tests/native/scenarios.ts).
//
// Butuh kotlinc dan jar compose-runtime (+ androidx.collection, androidx.annotation) di env
// XP_COMPOSE_CP, dipisah ":". Kalau salah satunya tidak ada, tes ini dilewati.
import assert from "node:assert/strict";
import { execFileSync, spawnSync } from "node:child_process";
import { existsSync, mkdirSync, mkdtempSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import path from "node:path";
import { before, test } from "node:test";
import { compileTypedKotlin } from "../cli/native-typed.mjs";
import { xpClassTable } from "../cli/tailwind-xp.mjs";
import { COMPONENTS, runJs, SCRIPTS, type Script } from "./native/scenarios";

const ROOT = path.resolve(import.meta.dirname, "..");
const SDK = path.join(ROOT, "adapters/android/xp-android/src/main/kotlin/dev/xp/android");
const RUNTIME = path.join(ROOT, "runtime");
const COMPOSE = ["promo-modal", "promo-slider", "jadwal-kelas", "promo-chip", "promo-card", "ui-gallery"];

function findKotlinc(): string | null {
  if (process.env.KOTLINC && existsSync(process.env.KOTLINC)) return process.env.KOTLINC;
  const r = spawnSync("sh", ["-c", "command -v kotlinc"], { encoding: "utf8" });
  return r.status === 0 ? r.stdout.trim() : null;
}

const kotlinc = findKotlinc();
const composeCp = (process.env.XP_COMPOSE_CP ?? "").split(":").filter((f) => f && existsSync(f));
const skip = !kotlinc ? "kotlinc tidak ditemukan" : composeCp.length < 3 ? "XP_COMPOSE_CP (jar compose-runtime) tidak diisi" : false;
const work = mkdtempSync(path.join(tmpdir(), "xp-native-compose-"));
let classpath = "";
let dist = "";

before(async () => {
  if (skip) return;
  dist = path.join(work, "dist");
  for (const dir of new Set(COMPOSE.map((n) => COMPONENTS[n]))) {
    const only = COMPOSE.filter((n) => COMPONENTS[n] === dir).join(",");
    execFileSync(process.execPath, ["cli/xp.mjs", "build", dir, "--only", only, "--out", dist, "--yes"], { cwd: ROOT, stdio: "pipe" });
  }
  const gen = path.join(work, "gen");
  mkdirSync(gen);
  const entries: string[] = [];
  for (const name of COMPOSE) {
    const dir = path.join(ROOT, COMPONENTS[name]);
    const file = path.join(dir, `${name}.tsx`);
    const classes = await xpClassTable(file, { projectDir: dir, runtimeDir: RUNTIME });
    const r = compileTypedKotlin({ file, name, projectDir: dir, classes, compose: true });
    writeFileSync(path.join(gen, `${r.typeName}.kt`), r.code);
    entries.push(`${JSON.stringify(name)} to ${r.typeName}`);
  }
  writeFileSync(
    path.join(gen, "XPComposeComponents.kt"),
    `package dev.xp.generated\n\nimport dev.xp.android.typed.XPComposeComponent\nimport dev.xp.android.typed.XPComposeRegistry\n\nobject XPComposeComponents : XPComposeRegistry {\n    override val components: Map<String, XPComposeComponent> = mapOf(${entries.join(", ")})\n}\n`,
  );
  const lib = path.join(path.dirname(path.dirname(kotlinc!)), "lib");
  const deps = [...composeCp, path.join(lib, "kotlinx-coroutines-core-jvm.jar")];
  const jar = path.join(work, "compose.jar");
  const sources = [
    ...["XPTyped.kt", "XPClassName.kt", "XPCompose.kt"].map((f) => path.join(SDK, "typed", f)),
    path.join(SDK, "XPStats.kt"),
    ...["XPJs.kt", "JsBuiltins.kt", "XPComponentRuntime.kt"].map((f) => path.join(SDK, "compiled", f)),
    path.join(SDK, "XPJson.kt"),
    gen,
    path.join(ROOT, "tests/native/ComposeHarness.kt"),
  ];
  const out = spawnSync(kotlinc!, [`-Xplugin=${path.join(lib, "compose-compiler-plugin.jar")}`, "-cp", deps.join(path.delimiter), ...sources, "-d", jar], { encoding: "utf8" });
  assert.equal(out.status, 0, `kotlinc gagal:\n${out.stderr}`);
  const warnings = out.stderr.split("\n").filter((l) => (l.includes(gen) || l.includes("XPCompose.kt")) && /warning:/.test(l));
  assert.deepEqual(warnings, [], "peringatan di kode Kotlin mode compose");
  classpath = [jar, ...deps, path.join(lib, "kotlin-stdlib.jar")].join(path.delimiter);
});

function runCompose(script: Script) {
  const file = path.join(work, `${script.component}-${Math.random().toString(36).slice(2)}.json`);
  writeFileSync(file, JSON.stringify(script));
  const out = execFileSync("java", ["-cp", classpath, "ComposeHarnessKt", file], { encoding: "utf8", stdio: ["ignore", "pipe", "pipe"] });
  return JSON.parse(out.trim().split("\n").at(-1)!);
}

for (const script of SCRIPTS.filter((s) => COMPOSE.includes(s.component))) {
  test(`Compose = JS: ${script.component}`, { skip }, () => {
    const js = runJs(dist, script);
    const kt = runCompose(script);
    assert.equal(kt.length, js.length);
    js.forEach((tree: unknown, i: number) => assert.deepEqual(kt[i], tree, `langkah ${i}`));
  });
}
