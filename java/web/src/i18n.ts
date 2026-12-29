import vi from "./locales/vi.json";

export type MessageKey = keyof typeof vi;

export function t(key: MessageKey, params?: Record<string, string | number>): string {
  let text: string = vi[key];
  if (params) {
    for (const [name, value] of Object.entries(params)) {
      text = text.replaceAll(`{${name}}`, String(value));
    }
  }
  return text;
}

export function label(prefix: string, code: string): string {
  const key = `${prefix}.${code}` as MessageKey;
  return key in vi ? t(key) : code;
}
