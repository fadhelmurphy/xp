// SSR: render komponen menjadi string HTML (tanpa DOM, tanpa effect).
import { jsx, type ComponentFn } from "../jsx-runtime";
import { ROOT_ID } from "../protocol";
import { createRoot, TEXT, type Host } from "../reconciler";
import { cssText, dividerCss, styleToCss, TAGS } from "./web-style";

type MemNode = { type: string; props: Record<string, any>; children: number[] };

class MemoryHost implements Host {
  nodes = new Map<number, MemNode>([[ROOT_ID, { type: "#root", props: {}, children: [] }]]);
  create(id: number, type: string) {
    this.nodes.set(id, { type, props: {}, children: [] });
  }
  setProps(id: number, changed: Record<string, unknown>) {
    const n = this.nodes.get(id)!;
    for (const [k, v] of Object.entries(changed)) (v === undefined ? delete n.props[k] : (n.props[k] = v));
  }
  setChildren(id: number, children: number[]) {
    this.nodes.get(id)!.children = children;
  }
  remove(id: number) {
    this.nodes.delete(id);
  }
  commit() {}
}

const esc = (s: string) =>
  s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");

/** Atribut HTML (non-style, non-event) per primitive. Dipakai juga oleh DOM host. */
export function htmlAttrs(type: string, p: Record<string, any>): Record<string, string> {
  const a: Record<string, string> = {};
  if (p.testID) a["data-testid"] = p.testID;
  if (p.__xpClass) a.class = p.__xpClass; // varian layar dari className (CSS @media)
  if (type === "Image") {
    a.src = p.src ?? "";
    a.alt = p.alt ?? "";
  }
  if (type === "Pressable") {
    a.role = "button";
    a.tabindex = p.disabled ? "-1" : "0";
    if (p.disabled) a["aria-disabled"] = "true";
  }
  if (type === "TextInput") {
    a.type = p.secure ? "password" : "text";
    if (p.value != null) a.value = String(p.value);
    if (p.placeholder) a.placeholder = p.placeholder;
  }
  if (type === "Switch") {
    a.type = "checkbox";
    a.role = "switch";
    if (p.value) a.checked = "";
  }
  if (type === "Slider") {
    a.type = "range";
    a.min = String(p.min ?? 0);
    a.max = String(p.max ?? 100);
    a.step = String(p.step ?? 1);
    a.value = String(p.value ?? 0);
  }
  if ((type === "Switch" || type === "Slider" || type === "Picker") && p.disabled) a.disabled = "";
  if (type === "ActivityIndicator") {
    a.role = "progressbar";
    a["aria-busy"] = "true";
  }
  if (type === "NativeView") a["data-xp-native"] = String(p.name ?? ""); // di web: tempat pengganti (children)
  if (type === "Modal") {
    a.role = "dialog";
    a["aria-modal"] = "true";
  }
  return a;
}

function serialize(host: MemoryHost, id: number, divider: Record<string, string> = {}): string {
  const n = host.nodes.get(id)!;
  if (n.type === TEXT) return esc(String(n.props.value ?? ""));
  const inner = n.children.map((c, i) => serialize(host, c, dividerCss(n.props.style, i, n.children.length))).join("");
  if (n.type === "#root") return inner;

  const tag = TAGS[n.type];
  if (!tag) throw new Error(`Primitive tidak dikenal: ${n.type}`);
  const attrs = { ...htmlAttrs(n.type, n.props), style: cssText({ ...styleToCss(n.type, n.props.style, n.props), ...divider }) };
  const attrText = Object.entries(attrs).map(([k, v]) => ` ${k}="${esc(v)}"`).join("");
  if (n.type === "Picker") return `<select${attrText}>${pickerOptions(n.props)}</select>`;
  return tag === "img" || tag === "input" ? `<${tag}${attrText}>` : `<${tag}${attrText}>${inner}</${tag}>`;
}

/** Isi `<select>` Picker: placeholder (kalau belum ada pilihan) lalu opsi-opsinya. */
export function pickerOptions(p: Record<string, any>): string {
  const options: { label: string; value: string }[] = Array.isArray(p.options) ? p.options : [];
  const selected = options.some((o) => o.value === p.value);
  const head = p.placeholder || !selected ? `<option value="" disabled${selected ? "" : " selected"}>${esc(String(p.placeholder ?? ""))}</option>` : "";
  return head + options.map((o) => `<option value="${esc(String(o.value))}"${o.value === p.value ? " selected" : ""}>${esc(String(o.label))}</option>`).join("");
}

export function renderToString(Component: ComponentFn, props: Record<string, unknown> = {}): string {
  const host = new MemoryHost();
  createRoot(host, { effects: false }).render(jsx(Component, props));
  return serialize(host, ROOT_ID);
}
