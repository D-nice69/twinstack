import { useEffect, useId, useLayoutEffect, useRef, useState } from "react";
import { createPortal } from "react-dom";
import { formatDate, formatMonthUi, uiDateToIso } from "../format";
import { t, type MessageKey } from "../i18n";

const WEEKDAYS = [1, 2, 3, 4, 5, 6, 7] as const;
const PANEL_WIDTH = 280;
const PANEL_GAP = 8;

type DateFieldProps = {
  id?: string;
  value: string;
  onChange: (next: string) => void;
  ariaLabel?: string;
  required?: boolean;
};

type PanelPos = { top: number; left: number };

function pad(n: number): string {
  return String(n).padStart(2, "0");
}

function toIso(year: number, month: number, day: number): string {
  return `${year}-${pad(month)}-${pad(day)}`;
}

function parseIso(iso: string | null): { year: number; month: number; day: number } | null {
  if (!iso) {
    return null;
  }
  const [year, month, day] = iso.split("-").map(Number);
  if (!year || !month || !day) {
    return null;
  }
  return { year, month, day };
}

function todayParts(): { year: number; month: number; day: number } {
  const now = new Date();
  return { year: now.getFullYear(), month: now.getMonth() + 1, day: now.getDate() };
}

function daysInMonth(year: number, month: number): number {
  return new Date(year, month, 0).getDate();
}

function mondayOffset(year: number, month: number): number {
  return (new Date(year, month - 1, 1).getDay() + 6) % 7;
}

function shiftMonth(year: number, month: number, delta: number): { year: number; month: number } {
  const date = new Date(year, month - 1 + delta, 1);
  return { year: date.getFullYear(), month: date.getMonth() + 1 };
}

function placePanel(trigger: HTMLElement): PanelPos {
  const rect = trigger.getBoundingClientRect();
  const estimatedHeight = 360;
  const spaceBelow = window.innerHeight - rect.bottom - PANEL_GAP;
  const openUp = spaceBelow < estimatedHeight && rect.top > estimatedHeight;
  const top = openUp ? rect.top - estimatedHeight - PANEL_GAP : rect.bottom + PANEL_GAP;
  let left = rect.left;
  if (left + PANEL_WIDTH > window.innerWidth - 8) {
    left = window.innerWidth - PANEL_WIDTH - 8;
  }
  if (left < 8) {
    left = 8;
  }
  return { top: Math.max(8, top), left };
}

export function DateField({ id, value, onChange, ariaLabel, required }: DateFieldProps) {
  const selectedIso = uiDateToIso(value);
  const selected = parseIso(selectedIso);
  const today = todayParts();
  const [open, setOpen] = useState(false);
  const [year, setYear] = useState(selected?.year ?? today.year);
  const [month, setMonth] = useState(selected?.month ?? today.month);
  const [pos, setPos] = useState<PanelPos>({ top: 0, left: 0 });
  const rootRef = useRef<HTMLDivElement>(null);
  const triggerRef = useRef<HTMLButtonElement>(null);
  const panelRef = useRef<HTMLDivElement>(null);
  const panelId = useId();
  const display = selectedIso ? formatDate(selectedIso) : t("date.placeholder");

  useEffect(() => {
    if (!open) {
      return;
    }
    const next = selected ?? todayParts();
    setYear(next.year);
    setMonth(next.month);
  }, [open, selected?.year, selected?.month]);

  useLayoutEffect(() => {
    if (!open || !triggerRef.current) {
      return;
    }
    function update() {
      if (triggerRef.current) {
        setPos(placePanel(triggerRef.current));
      }
    }
    update();
    window.addEventListener("resize", update);
    window.addEventListener("scroll", update, true);
    return () => {
      window.removeEventListener("resize", update);
      window.removeEventListener("scroll", update, true);
    };
  }, [open]);

  useEffect(() => {
    if (!open) {
      return;
    }
    function onPointer(event: MouseEvent) {
      const target = event.target as Node;
      if (rootRef.current?.contains(target) || panelRef.current?.contains(target)) {
        return;
      }
      setOpen(false);
    }
    function onKey(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setOpen(false);
        triggerRef.current?.focus();
      }
    }
    document.addEventListener("mousedown", onPointer);
    window.addEventListener("keydown", onKey);
    return () => {
      document.removeEventListener("mousedown", onPointer);
      window.removeEventListener("keydown", onKey);
    };
  }, [open]);

  const blanks = mondayOffset(year, month);
  const count = daysInMonth(year, month);
  const cells: Array<{ year: number; month: number; day: number; outside: boolean } | null> = [];
  const prev = shiftMonth(year, month, -1);
  const prevCount = daysInMonth(prev.year, prev.month);
  for (let i = 0; i < blanks; i += 1) {
    cells.push({ year: prev.year, month: prev.month, day: prevCount - blanks + i + 1, outside: true });
  }
  for (let day = 1; day <= count; day += 1) {
    cells.push({ year, month, day, outside: false });
  }
  const next = shiftMonth(year, month, 1);
  let nextDay = 1;
  while (cells.length % 7 !== 0) {
    cells.push({ year: next.year, month: next.month, day: nextDay, outside: true });
    nextDay += 1;
  }

  const panel = open
    ? createPortal(
        <div
          className="date-picker-panel"
          id={panelId}
          role="dialog"
          aria-label={t("date.open")}
          ref={panelRef}
          style={{ top: pos.top, left: pos.left }}
        >
          <div className="date-picker-nav">
            <button
              className="btn btn-ghost btn-icon"
              type="button"
              aria-label={t("date.prevMonth")}
              onClick={() => {
                const moved = shiftMonth(year, month, -1);
                setYear(moved.year);
                setMonth(moved.month);
              }}
            >
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M15 6 9 12l6 6" />
              </svg>
            </button>
            <strong>{formatMonthUi(year, month)}</strong>
            <button
              className="btn btn-ghost btn-icon"
              type="button"
              aria-label={t("date.nextMonth")}
              onClick={() => {
                const moved = shiftMonth(year, month, 1);
                setYear(moved.year);
                setMonth(moved.month);
              }}
            >
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M9 6l6 6-6 6" />
              </svg>
            </button>
          </div>
          <div className="date-picker-weekdays">
            {WEEKDAYS.map((day) => (
              <span key={day}>{t(`weekday.${day}` as MessageKey)}</span>
            ))}
          </div>
          <div className="date-picker-grid">
            {cells.map((cell) => {
              if (!cell) {
                return null;
              }
              const iso = toIso(cell.year, cell.month, cell.day);
              const isSelected = selectedIso === iso;
              const isToday = cell.year === today.year && cell.month === today.month && cell.day === today.day;
              return (
                <button
                  key={iso}
                  className={`date-picker-cell${isSelected ? " is-selected" : ""}${cell.outside ? " is-outside" : ""}${isToday ? " is-today" : ""}`}
                  type="button"
                  aria-pressed={isSelected}
                  onClick={() => {
                    onChange(formatDate(iso));
                    setOpen(false);
                    triggerRef.current?.focus();
                  }}
                >
                  {cell.day}
                </button>
              );
            })}
          </div>
          {selectedIso ? (
            <button
              className="btn btn-ghost btn-small date-picker-clear"
              type="button"
              onClick={() => {
                onChange("");
                setOpen(false);
                triggerRef.current?.focus();
              }}
            >
              {t("date.clear")}
            </button>
          ) : null}
        </div>,
        document.body,
      )
    : null;

  return (
    <div className="date-picker" ref={rootRef}>
      <button
        ref={triggerRef}
        id={id}
        className="date-picker-trigger"
        type="button"
        aria-label={ariaLabel}
        aria-haspopup="dialog"
        aria-expanded={open}
        aria-controls={panelId}
        aria-required={required || undefined}
        onClick={() => setOpen((current) => !current)}
      >
        <span className={selectedIso ? undefined : "is-placeholder"}>{display}</span>
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <rect x="3.5" y="5" width="17" height="15.5" rx="2.5" />
          <path d="M8 3.5v3M16 3.5v3M3.5 10h17" />
        </svg>
      </button>
      {panel}
    </div>
  );
}
