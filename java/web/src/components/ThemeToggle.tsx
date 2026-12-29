import { NavIcon } from "./NavIcon";
import { t } from "../i18n";
import { useTheme } from "../theme";

export function ThemeToggle() {
  const { theme, toggleTheme } = useTheme();
  const label = theme === "dark" ? t("theme.toLight") : t("theme.toDark");
  return (
    <button
      className="btn btn-ghost btn-icon theme-toggle"
      type="button"
      aria-label={label}
      title={label}
      onClick={toggleTheme}
    >
      <NavIcon name={theme === "dark" ? "sun" : "moon"} />
    </button>
  );
}
