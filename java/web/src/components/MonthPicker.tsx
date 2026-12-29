import { useEffect, useId, useRef, useState } from "react";
import { currentMonthUi, formatMonthUi, parseMonthUi } from "../format";
import { t, type MessageKey } from "../i18n";

const MONTHS = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12] as const;

type MonthPickerProps = {
  value: string;
  onChange: (next: string) => void;
  ariaLabel: string;
};

export function MonthPicker({ value, onChange, ariaLabel }: MonthPickerProps) {
  const selected = parseMonthUi(value) ?? parseMonthUi(currentMonthUi());
  const yearNow = selected?.year ?? new Date().getFullYear();
  const monthNow = selected?.month ?? new Date().getMonth() + 1;
  const [open, setOpen] = useState(false);
  const [year, setYear] = useState(yearNow);
  const rootRef = useRef<HTMLDivElement>(null);
  const panelId = useId();

  useEffect(() => {
    if (open) {
      setYear(yearNow);
    }
  }, [open, yearNow]);

  useEffect(() => {
    if (!open) {
      return;
    }
    function onPointer(event: MouseEvent) {
      if (!rootRef.current?.contains(event.target as Node)) {
        setOpen(false);
      }
    }
    function onKey(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setOpen(false);
      }
    }
    document.addEventListener("mousedown", onPointer);
    window.addEventListener("keydown", onKey);
    return () => {
      document.removeEventListener("mousedown", onPointer);
      window.removeEventListener("keydown", onKey);
    };
  }, [open]);

  return (
    <div className="month-picker" ref={rootRef}>
      <button
        className="month-picker-trigger"
        type="button"
        aria-label={ariaLabel}
        aria-haspopup="dialog"
        aria-expanded={open}
        aria-controls={panelId}
        onClick={() => setOpen((current) => !current)}
      >
        <span>{formatMonthUi(yearNow, monthNow)}</span>
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <rect x="3.5" y="5" width="17" height="15.5" rx="2.5" />
          <path d="M8 3.5v3M16 3.5v3M3.5 10h17" />
        </svg>
      </button>
      {open ? (
        <div className="month-picker-panel" id={panelId} role="dialog" aria-label={t("reports.monthOpen")}>
          <div className="month-picker-year">
            <button
              className="btn btn-ghost btn-icon"
              type="button"
              aria-label={t("reports.prevYear")}
              onClick={() => setYear((current) => current - 1)}
            >
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M15 6 9 12l6 6" />
              </svg>
            </button>
            <strong>{year}</strong>
            <button
              className="btn btn-ghost btn-icon"
              type="button"
              aria-label={t("reports.nextYear")}
              onClick={() => setYear((current) => current + 1)}
            >
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M9 6l6 6-6 6" />
              </svg>
            </button>
          </div>
          <div className="month-picker-grid">
            {MONTHS.map((month) => {
              const active = year === yearNow && month === monthNow;
              return (
                <button
                  key={month}
                  className={`month-picker-cell${active ? " is-selected" : ""}`}
                  type="button"
                  aria-pressed={active}
                  onClick={() => {
                    onChange(formatMonthUi(year, month));
                    setOpen(false);
                  }}
                >
                  {t(`month.short.${month}` as MessageKey)}
                </button>
              );
            })}
          </div>
        </div>
      ) : null}
    </div>
  );
}
