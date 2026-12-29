import type { ButtonHTMLAttributes } from "react";

export type IconName = "save" | "lock" | "unlock" | "edit" | "trash" | "sliders";

const PATHS: Record<IconName, string> = {
  save: "M5 12.5 9.5 17 19 7",
  lock: "M8 11V8a4 4 0 0 1 8 0v3M7 11h10v9H7z",
  unlock: "M8 11V8a4 4 0 0 1 7.5-2M7 11h10v9H7z",
  edit: "M4 16.5V20h3.5L18 9.5 14.5 6 4 16.5zM13.5 7l3.5 3.5",
  trash: "M5 7h14M10 7V5h4v2M8 7l.6 12h6.8L16 7",
  sliders: "M4 7h16M4 12h16M4 17h16M8 5v4M16 10v4M10 15v4",
};

type Props = ButtonHTMLAttributes<HTMLButtonElement> & {
  icon: IconName;
  label: string;
  tone?: "primary" | "ghost" | "danger";
};

export function IconButton({ icon, label, tone = "ghost", className, ...rest }: Props) {
  const toneClass = tone === "primary" ? "btn-primary" : tone === "danger" ? "btn-danger" : "btn-ghost";
  return (
    <button
      className={`btn btn-icon ${toneClass}${className ? ` ${className}` : ""}`}
      type="button"
      aria-label={label}
      title={label}
      {...rest}
    >
      <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d={PATHS[icon]} />
      </svg>
    </button>
  );
}
