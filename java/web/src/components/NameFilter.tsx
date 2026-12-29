import { t } from "../i18n";

export function NameFilter({
  value,
  onChange,
  onSubmit,
  onClear,
  showClear,
}: {
  value: string;
  onChange: (value: string) => void;
  onSubmit: () => void;
  onClear: () => void;
  showClear: boolean;
}) {
  return (
    <form
      className="toolbar"
      onSubmit={(event) => {
        event.preventDefault();
        onSubmit();
      }}
    >
      <input
        aria-label={t("common.filter.name")}
        placeholder={t("common.filter.namePlaceholder")}
        value={value}
        onChange={(event) => onChange(event.target.value)}
      />
      <button className="btn btn-ghost btn-small" type="submit">
        {t("common.filter.apply")}
      </button>
      {showClear ? (
        <button className="btn btn-ghost btn-small" type="button" onClick={onClear}>
          {t("common.filter.clear")}
        </button>
      ) : null}
    </form>
  );
}
