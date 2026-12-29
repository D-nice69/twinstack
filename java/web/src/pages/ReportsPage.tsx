import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isShop, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { MonthPicker } from "../components/MonthPicker";
import { NameFilter } from "../components/NameFilter";
import { Pager } from "../components/Pager";
import { currentMonthUi, formatQty, formatVnd, parseMonthUi } from "../format";
import { t } from "../i18n";
import { LIST_PAGE_SIZE, listQuery, parsePage } from "../listQuery";
import type { ShopMonthReport, WasteReport } from "../types";

export function ReportsPage() {
  const shop = isShop(useAuth().user);
  const [params, setParams] = useSearchParams();
  const month = params.get("month") ?? currentMonthUi();
  const name = params.get("name") ?? "";
  const pageNumber = parsePage(params.get("page"));
  const pickerMonth = parseMonthUi(month) ? month : currentMonthUi();
  const [draftName, setDraftName] = useState(name);
  const [waste, setWaste] = useState<WasteReport | null>(null);
  const [shopMonth, setShopMonth] = useState<ShopMonthReport | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setDraftName(name);
  }, [name]);

  useEffect(() => {
    let cancelled = false;
    setWaste(null);
    setShopMonth(null);
    setError(null);
    const path = shop ? "/reports/shop-month" : "/reports/waste";
    const query = listQuery({ month, name, page: pageNumber, size: LIST_PAGE_SIZE });
    api<WasteReport | ShopMonthReport>(`${path}${query}`)
      .then((body) => {
        if (!cancelled) {
          if (shop) {
            setShopMonth(body as ShopMonthReport);
          } else {
            setWaste(body as WasteReport);
          }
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
  }, [month, name, pageNumber, shop]);

  const shown = (shop ? shopMonth?.month : waste?.month) ?? month;
  const invalid = shop ? shopMonth?.monthInvalid : waste?.monthInvalid;
  const loaded = shop ? shopMonth : waste;
  const pagination = shop ? shopMonth?.pagination : waste?.pagination;

  function setPage(next: number) {
    const query = new URLSearchParams(params);
    query.set("month", month);
    if (next <= 1) {
      query.delete("page");
    } else {
      query.set("page", String(next));
    }
    setParams(query);
  }

  return (
    <>
      <div className="topbar">
        <h1>{shop ? t("reports.shopTitle", { month: shown }) : t("reports.title", { month: shown })}</h1>
        <MonthPicker
          value={pickerMonth}
          ariaLabel={t("reports.monthAria")}
          onChange={(next) => {
            const query = new URLSearchParams();
            query.set("month", next);
            if (name) {
              query.set("name", name);
            }
            setParams(query);
          }}
        />
      </div>
      <NameFilter
        value={draftName}
        onChange={setDraftName}
        showClear={Boolean(name)}
        onSubmit={() => {
          const query = new URLSearchParams();
          query.set("month", month);
          if (draftName.trim()) {
            query.set("name", draftName.trim());
          }
          setParams(query);
        }}
        onClear={() => {
          const query = new URLSearchParams();
          query.set("month", month);
          setParams(query);
        }}
      />
      {error ? <Alert kind="error" text={error} /> : null}
      {invalid ? <Alert kind="warn" text={t("reports.invalidMonth")} /> : null}
      {!loaded && !error ? <p className="muted">{t("common.loading")}</p> : null}
      {shop && shopMonth ? <ShopMonthView data={shopMonth} filtered={Boolean(name)} /> : null}
      {!shop && waste ? <WasteView data={waste} filtered={Boolean(name)} /> : null}
      {pagination ? (
        <Pager page={pagination.page} totalPages={pagination.totalPages} onPage={setPage} />
      ) : null}
    </>
  );
}

function WasteView({ data, filtered }: { data: WasteReport; filtered: boolean }) {
  return (
    <>
      <section className="cards">
        <div className="card card-expired">
          <span className="muted">{t("reports.total")}</span>
          <strong>{data.total}</strong>
        </div>
      </section>
      <section className="panel">
        {data.lines.length === 0 ? (
          <p className="muted">{filtered ? t("common.filter.empty") : t("reports.empty", { month: data.month })}</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>{t("reports.col.name")}</th>
                  <th>{t("reports.col.count")}</th>
                  <th>{t("reports.col.qty")}</th>
                </tr>
              </thead>
              <tbody>
                {data.lines.map((line) => (
                  <tr key={`${line.itemName}-${line.unit}`}>
                    <td className="item-name">{line.itemName}</td>
                    <td>{line.discardCount}</td>
                    <td>{formatQty(line.discardedQty, line.unit)}</td>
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

function ShopMonthView({ data, filtered }: { data: ShopMonthReport; filtered: boolean }) {
  return (
    <>
      <section className="cards">
        <div className="card card-buy">
          <span className="muted">{t("reports.shop.revenue")}</span>
          <strong>{formatVnd(data.totals.revenue)}</strong>
        </div>
        <div className="card">
          <span className="muted">{t("reports.shop.cogs")}</span>
          <strong>{formatVnd(data.totals.cogs)}</strong>
        </div>
        <div className="card">
          <span className="muted">{t("reports.shop.invested")}</span>
          <strong>{formatVnd(data.totals.invested)}</strong>
        </div>
        <div className="card card-expired">
          <span className="muted">{t("reports.shop.waste")}</span>
          <strong>{data.totals.wasted}</strong>
        </div>
      </section>
      <section className="panel">
        {data.lines.length === 0 ? (
          <p className="muted">{filtered ? t("common.filter.empty") : t("reports.shop.empty", { month: data.month })}</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>{t("reports.col.name")}</th>
                  <th>{t("reports.shop.col.closing")}</th>
                  <th>{t("reports.shop.col.sold")}</th>
                  <th>{t("reports.shop.col.consumed")}</th>
                  <th>{t("reports.shop.col.wasted")}</th>
                  <th>{t("reports.shop.col.revenue")}</th>
                  <th>{t("reports.shop.col.cogs")}</th>
                </tr>
              </thead>
              <tbody>
                {data.lines.map((line) => (
                  <tr key={`${line.itemName}-${line.unit}-${line.deleted ? "deleted" : "live"}`}>
                    <td className="item-name">
                      {line.deleted ? t("reports.shop.deletedName", { name: line.itemName }) : line.itemName}
                    </td>
                    <td>{formatQty(line.closingQty, line.unit)}</td>
                    <td>{formatQty(line.soldQty, line.unit)}</td>
                    <td>{formatQty(line.consumedQty, line.unit)}</td>
                    <td>{formatQty(line.wastedQty, line.unit)}</td>
                    <td>{formatVnd(line.revenue)}</td>
                    <td>{formatVnd(line.cogs)}</td>
                  </tr>
                ))}
              </tbody>
              <tfoot>
                <tr>
                  <th>{t("reports.shop.totals")}</th>
                  <th>—</th>
                  <th>—</th>
                  <th>—</th>
                  <th>—</th>
                  <th>{formatVnd(data.totals.revenue)}</th>
                  <th>{formatVnd(data.totals.cogs)}</th>
                </tr>
              </tfoot>
            </table>
          </div>
        )}
        <p className="muted">{t("reports.shop.hint")}</p>
      </section>
    </>
  );
}
