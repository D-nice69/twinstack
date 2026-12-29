import { useEffect, useState } from "react";
import { api, errorMessage } from "../api";
import { Alert } from "../components/Alert";
import { formatVnd } from "../format";
import { t } from "../i18n";
import type { ShopOverview } from "../types";

export function OverviewReportsPage() {
  const [data, setData] = useState<ShopOverview | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    api<ShopOverview>("/reports/shop-overview")
      .then((body) => {
        if (!cancelled) {
          setData(body);
        }
      })
      .catch((err: unknown) => {
        if (!cancelled) {
          setError(errorMessage(err));
        }
      });
    return () => {
      cancelled = true;
    };
  }, []);

  return (
    <>
      <div className="topbar">
        <h1>{t("reports.overview.title")}</h1>
      </div>
      {error ? <Alert kind="error" text={error} /> : null}
      {!data && !error ? <p className="muted">{t("common.loading")}</p> : null}
      {data ? (
        <>
          <section className="cards">
            <div className="card">
              <span className="muted">{t("reports.shop.invested")}</span>
              <strong>{formatVnd(data.invested)}</strong>
            </div>
            <div className="card card-buy">
              <span className="muted">{t("reports.shop.revenue")}</span>
              <strong>{formatVnd(data.revenue)}</strong>
            </div>
            <div className="card">
              <span className="muted">{t("reports.shop.cogs")}</span>
              <strong>{formatVnd(data.cogs)}</strong>
            </div>
            <div className="card card-expired">
              <span className="muted">{t("reports.overview.waste")}</span>
              <strong>{formatVnd(data.wasteCost)}</strong>
            </div>
            <div className="card">
              <span className="muted">{t("reports.overview.consume")}</span>
              <strong>{formatVnd(data.consumeCost)}</strong>
            </div>
            <div className="card">
              <span className="muted">{t("reports.overview.profit")}</span>
              <strong>{formatVnd(data.profit)}</strong>
            </div>
            <div className="card">
              <span className="muted">{t("reports.overview.salesProfit")}</span>
              <strong>{formatVnd(data.salesProfit)}</strong>
            </div>
          </section>
          <p className="muted">{t("reports.overview.hint")}</p>
        </>
      ) : null}
    </>
  );
}
