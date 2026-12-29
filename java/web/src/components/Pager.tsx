import { t } from "../i18n";

export function Pager({
  page,
  totalPages,
  onPage,
}: {
  page: number;
  totalPages: number;
  onPage: (page: number) => void;
}) {
  if (totalPages <= 1) {
    return null;
  }
  return (
    <nav className="pager" aria-label={t("common.page.nav")}>
      <button
        className="btn btn-ghost btn-small"
        type="button"
        disabled={page <= 1}
        onClick={() => onPage(page - 1)}
      >
        {t("common.page.prev")}
      </button>
      <span className="muted">{t("common.page.status", { page, totalPages })}</span>
      <button
        className="btn btn-ghost btn-small"
        type="button"
        disabled={page >= totalPages}
        onClick={() => onPage(page + 1)}
      >
        {t("common.page.next")}
      </button>
    </nav>
  );
}
