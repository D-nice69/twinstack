import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isManager, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { Badge } from "../components/Badge";
import { formatDate } from "../format";
import { t } from "../i18n";
import { lookupLabel } from "../lookups";
import type { Dashboard } from "../types";

export function DashboardPage() {
  const { user } = useAuth();
  const owner = isManager(user);
  const [data, setData] = useState<Dashboard | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    api<Dashboard>("/dashboard")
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

  if (error) {
    return <Alert kind="error" text={error} />;
  }
  if (!data) {
    return <p className="muted">{t("common.loading")}</p>;
  }

  return (
    <>
      <div className="topbar">
        <div>
          <div className="page-kicker">{t("common.today", { date: formatDate(data.today) })}</div>
          <h1>{t("dashboard.hello", { name: user?.displayName ?? "" })}</h1>
        </div>
        {owner ? (
          <Link className="btn btn-primary btn-small" to="/items/new">
            {t("common.addItem")}
          </Link>
        ) : null}
      </div>
      <section className="cards">
        <div className="card card-soon">
          <span className="muted">{t("dashboard.soon")}</span>
          <strong>{data.soonCount}</strong>
        </div>
        <div className="card card-expired">
          <span className="muted">{t("dashboard.expired")}</span>
          <strong>{data.expiredCount}</strong>
        </div>
        <div className="card card-buy">
          <span className="muted">{t("dashboard.toBuy")}</span>
          <strong>{data.toBuyCount}</strong>
        </div>
      </section>
      <section className="panel">
        <div className="topbar">
          <h2>{t("dashboard.alerts")}</h2>
          <Link to="/expiry">{t("dashboard.seeAll")}</Link>
        </div>
        {data.alerts.length === 0 ? (
          <p className="muted">{t("dashboard.empty")}</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>{t("dashboard.col.name")}</th>
                  <th>{t("dashboard.col.location")}</th>
                  <th>{t("dashboard.col.expiry")}</th>
                  <th>{t("dashboard.col.status")}</th>
                </tr>
              </thead>
              <tbody>
                {data.alerts.map((item) => (
                  <tr key={item.id}>
                    <td className="item-name">{item.name}</td>
                    <td>{lookupLabel("location", item.location)}</td>
                    <td>{formatDate(item.expiryDate)}</td>
                    <td>
                      <Badge status={item.expiryStatus} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
