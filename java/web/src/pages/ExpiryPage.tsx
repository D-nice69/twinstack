import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isManager, isShop, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { NameFilter } from "../components/NameFilter";
import { Pager } from "../components/Pager";
import { formatDate, formatQty } from "../format";
import { t } from "../i18n";
import { lookupLabel } from "../lookups";
import { LIST_PAGE_SIZE, listQuery, parsePage } from "../listQuery";
import type { ExpiryAlerts, Item } from "../types";

function ExpiryTable({
  items,
  discard,
  owner,
  shop,
}: {
  items: Item[];
  discard: boolean;
  owner: boolean;
  shop: boolean;
}) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>{t("expiry.col.name")}</th>
            <th>{t("expiry.col.location")}</th>
            <th>{t("expiry.col.qty")}</th>
            <th>{t("expiry.col.expiry")}</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr key={item.id}>
              <td className="item-name">{item.name}</td>
              <td>{lookupLabel("location", item.location)}</td>
              <td>{formatQty(item.quantity, item.unit)}</td>
              <td>
                <span className={`badge ${discard ? "badge-expired" : "badge-soon"}`}>
                  {formatDate(item.expiryDate)}
                </span>
              </td>
              <td>
                {owner ? (
                  discard ? (
                    <Link className="btn btn-danger btn-small" to={`/items/${item.id}/stock?type=DISCARD`}>
                      {shop ? t("expiry.waste") : t("expiry.discard")}
                    </Link>
                  ) : (
                    <Link className="btn btn-ghost btn-small" to={`/items/${item.id}/stock`}>
                      {t("items.adjust")}
                    </Link>
                  )
                ) : null}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export function ExpiryPage() {
  const user = useAuth().user;
  const owner = isManager(user);
  const shop = isShop(user);
  const [params, setParams] = useSearchParams();
  const name = params.get("name") ?? "";
  const soonPage = parsePage(params.get("soonPage"));
  const expiredPage = parsePage(params.get("expiredPage"));
  const [draftName, setDraftName] = useState(name);
  const [data, setData] = useState<ExpiryAlerts | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [today, setToday] = useState<string | null>(null);

  useEffect(() => {
    setDraftName(name);
  }, [name]);

  useEffect(() => {
    let cancelled = false;
    const query = listQuery({
      name,
      soonPage,
      expiredPage,
      size: LIST_PAGE_SIZE,
    });
    Promise.all([api<ExpiryAlerts>(`/expiry${query}`), api<{ today: string }>("/dashboard")])
      .then(([expiry, dashboard]) => {
        if (!cancelled) {
          setData(expiry);
          setToday(dashboard.today);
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
  }, [name, soonPage, expiredPage]);

  function setPageParam(key: "soonPage" | "expiredPage", next: number) {
    const query = new URLSearchParams(params);
    if (next <= 1) {
      query.delete(key);
    } else {
      query.set(key, String(next));
    }
    setParams(query);
  }

  return (
    <>
      <div className="topbar">
        <h1>{t("expiry.title")}</h1>
        {today ? <span className="page-kicker">{t("common.today", { date: formatDate(today) })}</span> : null}
      </div>
      <NameFilter
        value={draftName}
        onChange={setDraftName}
        showClear={Boolean(name)}
        onSubmit={() => {
          const next = new URLSearchParams();
          if (draftName.trim()) {
            next.set("name", draftName.trim());
          }
          setParams(next);
        }}
        onClear={() => setParams(new URLSearchParams())}
      />
      {error ? <Alert kind="error" text={error} /> : null}
      {!data && !error ? <p className="muted">{t("common.loading")}</p> : null}
      {data ? (
        <>
          <section className="panel">
            <h2>{t("expiry.soonTitle")}</h2>
            {data.soon.data.length === 0 ? (
              <p className="muted">{name ? t("common.filter.empty") : t("expiry.soonEmpty")}</p>
            ) : (
              <ExpiryTable items={data.soon.data} discard={false} owner={owner} shop={shop} />
            )}
            <Pager
              page={data.soon.pagination.page}
              totalPages={data.soon.pagination.totalPages}
              onPage={(next) => setPageParam("soonPage", next)}
            />
          </section>
          <section className="panel">
            <h2>{t("expiry.expiredTitle")}</h2>
            {data.expired.data.length === 0 ? (
              <p className="muted">{name ? t("common.filter.empty") : t("expiry.expiredEmpty")}</p>
            ) : (
              <ExpiryTable items={data.expired.data} discard owner={owner} shop={shop} />
            )}
            <Pager
              page={data.expired.pagination.page}
              totalPages={data.expired.pagination.totalPages}
              onPage={(next) => setPageParam("expiredPage", next)}
            />
          </section>
        </>
      ) : null}
    </>
  );
}
