import { t } from "./i18n";
import { lookupLabel } from "./lookups";

export function formatDate(iso: string | null | undefined): string {
  if (!iso) {
    return t("common.emptyDate");
  }
  const [year, month, day] = iso.slice(0, 10).split("-");
  if (!year || !month || !day) {
    return t("common.emptyDate");
  }
  return `${day}/${month}/${year}`;
}

export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) {
    return t("common.emptyDate");
  }
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return formatDate(iso);
  }
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${pad(date.getDate())}/${pad(date.getMonth() + 1)}/${date.getFullYear()} ${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

export function formatNumber(value: number): string {
  return Number.isInteger(value) ? String(value) : String(value);
}

export function formatQty(value: number, unit: string): string {
  return `${formatNumber(value)} ${lookupLabel("unit", unit)}`;
}

export function formatVnd(value: number): string {
  return `${new Intl.NumberFormat("vi-VN").format(value)} ₫`;
}

export function parseVnd(raw: string): number | null {
  const trimmed = raw.trim();
  if (!trimmed) {
    return 0;
  }
  if (!/^\d+$/.test(trimmed)) {
    return null;
  }
  return Number(trimmed);
}

export function parseDecimal(raw: string): number | null {
  const trimmed = raw.trim();
  if (!trimmed) {
    return null;
  }
  const value = Number(trimmed.replace(",", "."));
  return Number.isFinite(value) ? value : Number.NaN;
}

export function uiDateToIso(raw: string): string | null {
  const trimmed = raw.trim();
  if (!trimmed) {
    return null;
  }
  const ui = /^(\d{2})\/(\d{2})\/(\d{4})$/;
  const iso = /^(\d{4})-(\d{2})-(\d{2})$/;
  let year: number;
  let month: number;
  let day: number;
  const uiMatch = trimmed.match(ui);
  const isoMatch = trimmed.match(iso);
  if (uiMatch) {
    day = Number(uiMatch[1]);
    month = Number(uiMatch[2]);
    year = Number(uiMatch[3]);
  } else if (isoMatch) {
    year = Number(isoMatch[1]);
    month = Number(isoMatch[2]);
    day = Number(isoMatch[3]);
  } else {
    return "";
  }
  const date = new Date(Date.UTC(year, month - 1, day));
  if (
    date.getUTCFullYear() !== year ||
    date.getUTCMonth() !== month - 1 ||
    date.getUTCDate() !== day
  ) {
    return "";
  }
  return `${String(year).padStart(4, "0")}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
}

export function currentMonthUi(today = new Date()): string {
  return formatMonthUi(today.getFullYear(), today.getMonth() + 1);
}

export function formatMonthUi(year: number, month: number): string {
  return `${String(month).padStart(2, "0")}/${year}`;
}

export function parseMonthUi(raw: string): { year: number; month: number } | null {
  const match = raw.trim().match(/^(\d{2})\/(\d{4})$/);
  if (!match) {
    return null;
  }
  const month = Number(match[1]);
  const year = Number(match[2]);
  if (month < 1 || month > 12) {
    return null;
  }
  return { year, month };
}

export function badgeClass(status: string): string {
  if (status === "SOON") {
    return "badge-soon";
  }
  if (status === "EXPIRED") {
    return "badge-expired";
  }
  return "badge-ok";
}
