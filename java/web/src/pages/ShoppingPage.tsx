import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isManager, isShop, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { DateField } from "../components/DateField";
import { NameFilter } from "../components/NameFilter";
import { Pager } from "../components/Pager";
import { formatDate, formatDateTime, formatNumber, formatQty, parseDecimal, uiDateToIso } from "../format";
import { t } from "../i18n";
import { useLookups } from "../lookups";
import { LIST_PAGE_SIZE, listQuery, parsePage } from "../listQuery";
import { type ShoppingLine, type ShoppingList } from "../types";

export function ShoppingPage() {
  const user = useAuth().user;
  const owner = isManager(user);
  const shop = isShop(user);
  const { lookups } = useLookups();
  const [params, setParams] = useSearchParams();
  const name = params.get("name") ?? "";
  const openPage = parsePage(params.get("openPage"));
  const purchasedPage = parsePage(params.get("purchasedPage"));
  const [draftName, setDraftName] = useState(name);
  const [manualName, setManualName] = useState("");
  const [manualQty, setManualQty] = useState("1");
  const [manualUnit, setManualUnit] = useState("CAI");
  const [list, setList] = useState<ShoppingList | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState<string | null>(null);
  const [qtyById, setQtyById] = useState<Record<string, string>>({});
  const [expiryById, setExpiryById] = useState<Record<string, string>>({});

  function queryOf() {
    return listQuery({
      name,
      openPage,
      purchasedPage,
      size: LIST_PAGE_SIZE,
    });
  }

  function applyLines(body: ShoppingList) {
    setList(body);
    const purchased = body.purchased.data;
    const next: Record<string, string> = {};
    for (const line of purchased) {
      next[line.id] = formatNumber(line.suggestedQty);
    }
    setQtyById((prev) => ({ ...next, ...prev }));
    const nextExpiry: Record<string, string> = {};
    for (const line of purchased) {
      nextExpiry[line.id] =
        line.expiryStatus === "EXPIRED" ? "" : line.expiryDate ? formatDate(line.expiryDate) : "";
    }
    setExpiryById((prev) => ({ ...nextExpiry, ...prev }));
  }

  async function reload() {
    applyLines(await api<ShoppingList>(`/shopping${queryOf()}`));
  }

  useEffect(() => {
    setDraftName(name);
  }, [name]);

  useEffect(() => {
    let cancelled = false;
    api<ShoppingList>(`/shopping${queryOf()}`)
      .then((body) => {
        if (!cancelled) {
          applyLines(body);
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
  }, [name, openPage, purchasedPage]);

  async function mark(id: string, purchased: boolean) {
    setBusy(id);
    setError(null);
    try {
      await api(`/shopping/${id}/purchased`, {
        method: "POST",
        body: JSON.stringify({ purchased }),
      });
      await reload();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(null);
    }
  }

  async function receive(line: ShoppingLine) {
    const raw = qtyById[line.id] ?? "";
    const qty = parseDecimal(raw);
    if (qty === null) {
      setError(t("shopping.receivedRequired"));
      return;
    }
    if (Number.isNaN(qty)) {
      setError(t("shopping.receivedInvalid"));
      return;
    }
    const expiryDate = uiDateToIso(expiryById[line.id] ?? "");
    if (expiryDate === "") {
      setError(t("stock.expiryInvalid"));
      return;
    }
    if (line.expiryStatus === "EXPIRED" && !expiryDate) {
      setError(t("stock.expiryRequired"));
      return;
    }
    setBusy(line.id);
    setError(null);
    try {
      await api(`/shopping/${line.id}/receive`, {
        method: "POST",
        body: JSON.stringify({ receivedQty: qty, expiryDate }),
      });
      await reload();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(null);
    }
  }

  function setPageParam(key: "openPage" | "purchasedPage", next: number) {
    const query = new URLSearchParams(params);
    if (next <= 1) {
      query.delete(key);
    } else {
      query.set(key, String(next));
    }
    setParams(query);
  }

  const open = list?.open.data ?? [];
  const purchased = list?.purchased.data ?? [];

  return (
    <>
      <h1>{t("shopping.title")}</h1>
      {owner ? (
        <form
          className="panel toolbar"
          onSubmit={(event) => {
            event.preventDefault();
            const qty = parseDecimal(manualQty);
            if (!manualName.trim() || qty === null || Number.isNaN(qty)) {
              setError(t("shopping.manualInvalid"));
              return;
            }
            void api("/shopping", {
              method: "POST",
              body: JSON.stringify({ name: manualName.trim(), unit: manualUnit, suggestedQty: qty }),
            })
              .then(() => {
                setManualName("");
                return reload();
              })
              .catch((err: unknown) => setError(errorMessage(err)));
          }}
        >
          <input
            aria-label={t("shopping.manualName")}
            placeholder={t("shopping.manualName")}
            value={manualName}
            onChange={(event) => setManualName(event.target.value)}
          />
          <input
            aria-label={t("shopping.manualQty")}
            inputMode="decimal"
            value={manualQty}
            onChange={(event) => setManualQty(event.target.value)}
          />
          <select value={manualUnit} onChange={(event) => setManualUnit(event.target.value)}>
            {lookups.units.map((row) => (
              <option key={row.code} value={row.code}>
                {row.label}
              </option>
            ))}
          </select>
          <button className="btn btn-primary btn-small" type="submit">
            {t("shopping.manualAdd")}
          </button>
        </form>
      ) : null}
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
      {!list && !error ? <p className="muted">{t("common.loading")}</p> : null}
      {list ? (
        <>
          <section className="panel">
            <h2>{t("shopping.openTitle")}</h2>
            {open.length === 0 ? (
              <p className="muted">{name ? t("common.filter.empty") : t("shopping.openEmpty")}</p>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>{t("shopping.col.name")}</th>
                      <th>{t("shopping.col.suggested")}</th>
                      <th>{t("shopping.col.stock")}</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {open.map((line) => (
                      <tr key={line.id}>
                        <td className="item-name">{line.itemName}</td>
                        <td>{formatQty(line.suggestedQty, line.unit)}</td>
                        <td>
                          {formatNumber(line.quantity)} / {formatQty(line.reorderThreshold, line.unit)}
                        </td>
                        <td>
                          <button
                            className="btn btn-ghost btn-small"
                            type="button"
                            disabled={busy === line.id}
                            onClick={() => void mark(line.id, true)}
                          >
                            {t("shopping.mark")}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            <Pager
              page={list.open.pagination.page}
              totalPages={list.open.pagination.totalPages}
              onPage={(next) => setPageParam("openPage", next)}
            />
          </section>
          <section className="panel">
            <h2>{t("shopping.purchasedTitle")}</h2>
            {purchased.length === 0 ? (
              <p className="muted">{name ? t("common.filter.empty") : t("shopping.purchasedEmpty")}</p>
            ) : (
              <div className="table-wrap">
                <table className="shopping-purchased">
                  <thead>
                    <tr>
                      <th>{t("shopping.col.name")}</th>
                      <th>{t("shopping.col.suggested")}</th>
                      <th>{t("shopping.col.ticked")}</th>
                      <th>{t("shopping.col.expiry")}</th>
                      <th>{t("shopping.col.receive")}</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {purchased.map((line) => (
                      <tr key={line.id}>
                        <td className="item-name">{line.itemName}</td>
                        <td>{formatQty(line.suggestedQty, line.unit)}</td>
                        <td>{formatDateTime(line.purchasedAt)}</td>
                        <td>
                          {owner ? (
                            <DateField
                              ariaLabel={t("shopping.expiryAria")}
                              value={expiryById[line.id] ?? ""}
                              onChange={(next) =>
                                setExpiryById((prev) => ({ ...prev, [line.id]: next }))
                              }
                            />
                          ) : (
                            formatDate(line.expiryDate)
                          )}
                        </td>
                        <td>
                          {owner ? (
                            <form
                              className="inline-form"
                              onSubmit={(event) => {
                                event.preventDefault();
                                void receive(line);
                              }}
                            >
                              <input
                                inputMode="decimal"
                                aria-label={t("shopping.receivedAria")}
                                value={qtyById[line.id] ?? ""}
                                onChange={(event) =>
                                  setQtyById((prev) => ({ ...prev, [line.id]: event.target.value }))
                                }
                              />
                              <button className="btn btn-primary btn-small" type="submit" disabled={busy === line.id}>
                                {t("shopping.receive")}
                              </button>
                            </form>
                          ) : (
                            shop ? t("shopping.waitShopAdmin") : t("shopping.waitOwner")
                          )}
                        </td>
                        <td>
                          <button
                            className="btn btn-ghost btn-small"
                            type="button"
                            disabled={busy === line.id}
                            onClick={() => void mark(line.id, false)}
                          >
                            {t("shopping.unmark")}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            <Pager
              page={list.purchased.pagination.page}
              totalPages={list.purchased.pagination.totalPages}
              onPage={(next) => setPageParam("purchasedPage", next)}
            />
          </section>
        </>
      ) : null}
    </>
  );
}
