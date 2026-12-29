import { useEffect, useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { Alert } from "../components/Alert";
import { IconButton } from "../components/IconButton";
import { NameFilter } from "../components/NameFilter";
import { Pager } from "../components/Pager";
import { label, t } from "../i18n";
import { LIST_PAGE_SIZE, listQuery, parsePage } from "../listQuery";
import type { Page, PantryGroupRow } from "../types";

export function GroupsPage() {
  const [params, setParams] = useSearchParams();
  const name = params.get("name") ?? "";
  const pageNumber = parsePage(params.get("page"));
  const [draftName, setDraftName] = useState(name);
  const [page, setPage] = useState<Page<PantryGroupRow> | null>(null);
  const groups = page?.data ?? null;
  const [error, setError] = useState<string | null>(null);
  const [ok, setOk] = useState<string | null>(null);
  const [addOpen, setAddOpen] = useState(false);
  const [kind, setKind] = useState("HOUSEHOLD");
  const [groupName, setGroupName] = useState("");
  const [ownerName, setOwnerName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [saving, setSaving] = useState(false);

  async function reload() {
    setPage(await api<Page<PantryGroupRow>>(`/admin/groups${listQuery({ name, page: pageNumber, size: LIST_PAGE_SIZE })}`));
  }

  useEffect(() => {
    setDraftName(name);
  }, [name]);

  useEffect(() => {
    reload().catch((err: unknown) => setError(errorMessage(err)));
  }, [name, pageNumber]);

  async function createGroup(event: FormEvent) {
    event.preventDefault();
    if (password !== confirm) {
      setError(t("auth.passwordMismatch"));
      setOk(null);
      return;
    }
    setSaving(true);
    setError(null);
    setOk(null);
    try {
      const created = await api<PantryGroupRow>("/admin/groups", {
        method: "POST",
        body: JSON.stringify({ kind, groupName, ownerName, email, password }),
      });
      setGroupName("");
      setOwnerName("");
      setEmail("");
      setPassword("");
      setConfirm("");
      setAddOpen(false);
      await reload();
      setOk(t("groups.created", { name: created.name, email: created.ownerEmail ?? email }));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  async function toggleOwner(group: PantryGroupRow) {
    setError(null);
    setOk(null);
    const status = group.ownerStatus === "ACTIVE" ? "DISABLED" : "ACTIVE";
    try {
      await api(`/admin/groups/${group.id}/owner-status`, {
        method: "PATCH",
        body: JSON.stringify({ status }),
      });
      await reload();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <div className="topbar">
        <h1>{t("groups.title")}</h1>
        <button
          className="btn btn-primary btn-small"
          type="button"
          aria-expanded={addOpen}
          aria-controls="groups-add-form"
          onClick={() => setAddOpen((open) => !open)}
        >
          {addOpen ? t("common.cancel") : t("groups.add")}
        </button>
      </div>
      {ok ? <Alert kind="success" text={ok} /> : null}
      {error ? <Alert kind="error" text={error} /> : null}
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
      {addOpen ? (
        <form id="groups-add-form" className="panel form-grid members-add" onSubmit={(event) => void createGroup(event)}>
          <h2 className="full">{t("groups.addTitle")}</h2>
          <div>
            <label htmlFor="group-kind">{t("groups.kind")}</label>
            <select id="group-kind" value={kind} onChange={(event) => setKind(event.target.value)}>
              <option value="HOUSEHOLD">{t("groups.kind.HOUSEHOLD")}</option>
              <option value="SHOP">{t("groups.kind.SHOP")}</option>
            </select>
          </div>
          <div>
            <label htmlFor="group-name">{t("groups.name")}</label>
            <input
              id="group-name"
              maxLength={80}
              required
              value={groupName}
              onChange={(event) => setGroupName(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="group-owner">{t("groups.ownerName")}</label>
            <input
              id="group-owner"
              maxLength={80}
              required
              value={ownerName}
              onChange={(event) => setOwnerName(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="group-email">{t("auth.email")}</label>
            <input
              id="group-email"
              type="email"
              required
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="group-password">{t("auth.password")}</label>
            <input
              id="group-password"
              type="password"
              minLength={8}
              required
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="group-confirm">{t("auth.passwordConfirm")}</label>
            <input
              id="group-confirm"
              type="password"
              minLength={8}
              required
              value={confirm}
              onChange={(event) => setConfirm(event.target.value)}
            />
          </div>
          <div className="full form-actions">
            <button className="btn btn-primary" type="submit" disabled={saving}>
              {saving ? t("common.saving") : t("groups.add")}
            </button>
          </div>
        </form>
      ) : null}
      {!groups && !error ? <p className="muted">{t("common.loading")}</p> : null}
      {groups && groups.length === 0 ? (
        <p className="muted">{name ? t("common.filter.empty") : t("groups.empty")}</p>
      ) : null}
      {groups && groups.length > 0 ? (
        <section className="panel">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>{t("groups.col.kind")}</th>
                  <th>{t("groups.col.name")}</th>
                  <th>{t("groups.col.owner")}</th>
                  <th>{t("groups.col.members")}</th>
                  <th>{t("groups.col.status")}</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {groups.map((group) => (
                  <tr key={group.id}>
                    <td>{label("groups.kind", group.kind)}</td>
                    <td className="item-name">{group.name}</td>
                    <td>
                      {group.ownerName}
                      <div className="muted">{group.ownerEmail}</div>
                    </td>
                    <td>{group.memberCount}</td>
                    <td>
                      <span className={`badge ${group.ownerStatus === "ACTIVE" ? "badge-ok" : "badge-expired"}`}>
                        {group.ownerStatus ? label("userStatus", group.ownerStatus) : ""}
                      </span>
                    </td>
                    <td>
                      <IconButton
                        icon={group.ownerStatus === "ACTIVE" ? "lock" : "unlock"}
                        label={group.ownerStatus === "ACTIVE" ? t("members.lock") : t("members.unlock")}
                        onClick={() => void toggleOwner(group)}
                      />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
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
      ) : null}
    </>
  );
}
