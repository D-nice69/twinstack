import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { Alert } from "../components/Alert";
import { Badge } from "../components/Badge";
import { ConfirmDialog } from "../components/ConfirmDialog";
import { Pager } from "../components/Pager";
import { formatDate, formatQty, formatVnd } from "../format";
import { label, t } from "../i18n";
import { isManager, isShop, isShopAdmin, useAuth } from "../auth";
import { LIST_PAGE_SIZE, listQuery, parsePage } from "../listQuery";
import { EXPIRY_STATUSES, LOCATIONS, type Item, type Page } from "../types";

export function ItemsPage() {
  const { user } = useAuth();
  const owner = isManager(user);
  const shop = isShop(user);
  const shopAdmin = isShopAdmin(user);
  const [params, setParams] = useSearchParams();
  const location = params.get("location") ?? "";
  const expiry = params.get("expiry") ?? "";
  const name = params.get("name") ?? "";
  const pageNumber = parsePage(params.get("page"));
  const [draftLocation, setDraftLocation] = useState(location);
  const [draftExpiry, setDraftExpiry] = useState(expiry);
  const [draftName, setDraftName] = useState(name);
  const [page, setPage] = useState<Page<Item> | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [pendingDelete, setPendingDelete] = useState<Item | null>(null);
  const [deleting, setDeleting] = useState(false);
  const filtered = Boolean(location || expiry || name);

  useEffect(() => {
    setDraftLocation(location);
    setDraftExpiry(expiry);
    setDraftName(name);
  }, [location, expiry, name]);

  function queryOf(nextPage = pageNumber) {
    return listQuery({
      location,
      expiry,
      name,
      page: nextPage,
      size: LIST_PAGE_SIZE,
    });
  }

  useEffect(() => {
    let cancelled = false;
    setPage(null);
    setError(null);
    api<Page<Item>>(`/items${queryOf()}`)
      .then((body) => {
        if (!cancelled) {
          setPage(body);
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
  }, [location, expiry, name, pageNumber]);

  function applyFilters() {
    const next = new URLSearchParams();
    if (draftLocation) {
      next.set("location", draftLocation);
    }
    if (draftExpiry) {
      next.set("expiry", draftExpiry);
    }
    if (draftName.trim()) {
      next.set("name", draftName.trim());
    }
    setParams(next);
  }

  async function deleteItem() {
    if (!pendingDelete) {
      return;
    }
    const item = pendingDelete;
    setDeleting(true);
    setError(null);
    try {
      await api(`/items/${item.id}`, { method: "DELETE" });
      setPendingDelete(null);
      const body = await api<Page<Item>>(`/items${queryOf()}`);
      setPage(body);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setDeleting(false);
    }
  }

  return (
    <>
      <div className="topbar">
        <h1>{shop ? t("items.titleShop") : t("items.title")}</h1>
        {owner ? (
          <Link className="btn btn-primary btn-small" to="/items/new">
            {t("common.addItem")}
          </Link>
        ) : null}
      </div>
      {error ? <Alert kind="error" text={error} /> : null}
      <form
        className="toolbar"
        onSubmit={(event) => {
          event.preventDefault();
          applyFilters();
        }}
      >
        <input
          aria-label={t("common.filter.name")}
          placeholder={t("common.filter.namePlaceholder")}
          value={draftName}
          onChange={(event) => setDraftName(event.target.value)}
        />
        <select
          aria-label={t("items.filter.location")}
          value={draftLocation}
          onChange={(event) => setDraftLocation(event.target.value)}
        >
          <option value="">{t("items.filter.allLocations")}</option>
          {LOCATIONS.map((code) => (
            <option key={code} value={code}>
              {label("location", code)}
            </option>
          ))}
        </select>
        <select
          aria-label={t("items.filter.expiry")}
          value={draftExpiry}
          onChange={(event) => setDraftExpiry(event.target.value)}
        >
          <option value="">{t("items.filter.allExpiry")}</option>
          {EXPIRY_STATUSES.map((code) => (
            <option key={code} value={code}>
              {label("expiryStatus", code)}
            </option>
          ))}
        </select>
        <button className="btn btn-ghost btn-small" type="submit">
          {t("items.filter.apply")}
        </button>
        {filtered ? (
          <Link to="/items">{t("items.filter.clear")}</Link>
        ) : null}
      </form>
      <section className="panel">
        {!page && !error ? <p className="muted">{t("common.loading")}</p> : null}
        {page && page.data.length === 0 ? (
          <p className="muted">{filtered ? t("items.emptyFilter") : owner ? t("items.empty") : t("items.emptyMember")}</p>
        ) : null}
        {page && page.data.length > 0 ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>{t("items.col.name")}</th>
                  <th>{t("items.col.location")}</th>
                  <th>{t("items.col.qty")}</th>
                  {shop ? <th>{t("items.col.cost")}</th> : null}
                  {shop ? <th>{t("items.col.sell")}</th> : <th>{t("items.col.threshold")}</th>}
                  <th>{t("items.col.expiry")}</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {page.data.map((item) => (
                  <tr key={item.id}>
                    <td className="item-name">{item.name}</td>
                    <td>{label("location", item.location)}</td>
                    <td>{formatQty(item.quantity, item.unit)}</td>
                    {shop ? <td>{formatVnd(item.costPrice ?? 0)}</td> : null}
                    {shop ? <td>{formatVnd(item.sellPrice ?? 0)}</td> : <td>{formatQty(item.reorderThreshold, item.unit)}</td>}
                    <td>
                      <span>{formatDate(item.expiryDate)} </span>
                      <Badge status={item.expiryStatus} />
                    </td>
                    <td>
                      {owner ? (
                        <div className="row-actions">
                          {shopAdmin ? (
                            <Link className="btn btn-ghost btn-small" to={`/items/${item.id}/sell`}>
                              {t("items.sell")}
                            </Link>
                          ) : null}
                          <Link className="btn btn-ghost btn-small" to={`/items/${item.id}/stock`}>
                            {t("items.adjust")}
                          </Link>
                          <Link className="btn btn-ghost btn-small" to={`/items/${item.id}/edit`}>
                            {t("items.edit")}
                          </Link>
                          <button
                            className="btn btn-ghost btn-small"
                            type="button"
                            onClick={() => {
                              setError(null);
                              setPendingDelete(item);
                            }}
                          >
                            {t("items.delete")}
                          </button>
                        </div>
                      ) : null}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : null}
        {page ? (
          <Pager
            page={page.pagination.page}
            totalPages={page.pagination.totalPages}
            onPage={(next) => {
              const query = new URLSearchParams(params);
              if (next <= 1) {
                query.delete("page");
              } else {
                query.set("page", String(next));
              }
              setParams(query);
            }}
          />
        ) : null}
      </section>
      <ConfirmDialog
        open={pendingDelete !== null}
        title={t("items.confirmDeleteTitle")}
        body={pendingDelete ? t("items.confirmDelete", { name: pendingDelete.name }) : ""}
        confirmLabel={t("items.delete")}
        busy={deleting}
        onCancel={() => {
          if (!deleting) {
            setPendingDelete(null);
          }
        }}
        onConfirm={() => void deleteItem()}
      />
    </>
  );
}
