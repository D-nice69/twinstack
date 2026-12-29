import { useEffect, useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isShopAdmin, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { ConfirmDialog } from "../components/ConfirmDialog";
import { IconButton } from "../components/IconButton";
import { NameFilter } from "../components/NameFilter";
import { Pager } from "../components/Pager";
import { label, t } from "../i18n";
import { LIST_PAGE_SIZE, listQuery, parsePage } from "../listQuery";
import type { Member, Page } from "../types";

const HOUSEHOLD_ROLES = ["HOUSEHOLD_MEMBER"] as const;
const SHOP_ROLES = ["SHOP_MEMBER"] as const;
const HOUSEHOLD_CREATE = ["HOUSEHOLD_MEMBER"] as const;
const SHOP_CREATE = ["SHOP_MEMBER"] as const;

export function MembersPage() {
  const { user, refresh } = useAuth();
  const shopAdmin = isShopAdmin(user);
  const assignRoles = shopAdmin ? SHOP_ROLES : HOUSEHOLD_ROLES;
  const createRoles = shopAdmin ? SHOP_CREATE : HOUSEHOLD_CREATE;
  const defaultCreateRole = shopAdmin ? "SHOP_MEMBER" : "HOUSEHOLD_MEMBER";
  const [params, setParams] = useSearchParams();
  const name = params.get("name") ?? "";
  const pageNumber = parsePage(params.get("page"));
  const [draftName, setDraftName] = useState(name);
  const [page, setPage] = useState<Page<Member> | null>(null);
  const members = page?.data ?? null;
  const [error, setError] = useState<string | null>(null);
  const [ok, setOk] = useState<string | null>(null);
  const [draftRole, setDraftRole] = useState<Record<string, string>>({});
  const [displayName, setDisplayName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [newRole, setNewRole] = useState<string>(defaultCreateRole);
  const [saving, setSaving] = useState(false);
  const [addOpen, setAddOpen] = useState(false);
  const [editing, setEditing] = useState<Member | null>(null);
  const [editName, setEditName] = useState("");
  const [editEmail, setEditEmail] = useState("");
  const [editPassword, setEditPassword] = useState("");
  const [editConfirm, setEditConfirm] = useState("");
  const [editSaving, setEditSaving] = useState(false);
  const [pendingDelete, setPendingDelete] = useState<Member | null>(null);
  const [deleting, setDeleting] = useState(false);

  async function reload() {
    const body = await api<Page<Member>>(`/members${listQuery({ name, page: pageNumber, size: LIST_PAGE_SIZE })}`);
    setPage(body);
    const next: Record<string, string> = {};
    for (const member of body.data) {
      next[member.id] = member.role;
    }
    setDraftRole(next);
  }

  useEffect(() => {
    setDraftName(name);
  }, [name]);

  useEffect(() => {
    reload().catch((err: unknown) => setError(errorMessage(err)));
  }, [name, pageNumber]);

  async function addMember(event: FormEvent) {
    event.preventDefault();
    if (password !== confirm) {
      setError(t("auth.passwordMismatch"));
      setOk(null);
      return;
    }
    if (
      (newRole === "HOUSEHOLD_OWNER" || newRole === "SHOP_ADMIN") &&
      !window.confirm(shopAdmin ? t("members.confirmShopAdmin") : t("members.confirmOwner"))
    ) {
      return;
    }
    setSaving(true);
    setError(null);
    setOk(null);
    try {
      const created = await api<Member>("/members", {
        method: "POST",
        body: JSON.stringify({ displayName, email, password, role: newRole }),
      });
      setDisplayName("");
      setEmail("");
      setPassword("");
      setConfirm("");
      setNewRole(defaultCreateRole);
      setAddOpen(false);
      await reload();
      setOk(t("members.added", { email: created.email, role: label("role", created.role) }));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  async function saveRole(member: Member) {
    if (member.roleLocked) {
      return;
    }
    const role = draftRole[member.id] ?? member.role;
    if (
      ((role === "HOUSEHOLD_OWNER" && member.role !== "HOUSEHOLD_OWNER") ||
        (role === "SHOP_ADMIN" && member.role !== "SHOP_ADMIN")) &&
      !window.confirm(shopAdmin ? t("members.confirmShopAdmin") : t("members.confirmOwner"))
    ) {
      return;
    }
    setError(null);
    setOk(null);
    try {
      await api(`/members/${member.id}/role`, {
        method: "PUT",
        body: JSON.stringify({ role }),
      });
      await reload();
      setOk(t("members.saved", { role: label("role", role), email: member.email }));
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function toggleStatus(member: Member) {
    setError(null);
    setOk(null);
    const status = member.status === "ACTIVE" ? "DISABLED" : "ACTIVE";
    try {
      await api(`/members/${member.id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status }),
      });
      await reload();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  function canDelete(member: Member) {
    return Boolean(user && member.id !== user.id && !member.roleLocked && member.role !== "HOUSEHOLD_OWNER" && member.role !== "SHOP_ADMIN");
  }

  function askDelete(member: Member) {
    if (!canDelete(member)) {
      return;
    }
    setError(null);
    setOk(null);
    setPendingDelete(member);
  }

  async function deleteMember() {
    if (!pendingDelete || !canDelete(pendingDelete)) {
      return;
    }
    const member = pendingDelete;
    setDeleting(true);
    setError(null);
    setOk(null);
    try {
      await api(`/members/${member.id}`, { method: "DELETE" });
      if (editing?.id === member.id) {
        setEditing(null);
      }
      setPendingDelete(null);
      await reload();
      setOk(t("members.deleted", { email: member.email }));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setDeleting(false);
    }
  }

  function roleSelect(member: Member) {
    return (
      <select
        className="table-select"
        aria-label={t("members.col.role")}
        title={member.roleLocked ? t("members.roleLocked") : undefined}
        disabled={member.roleLocked}
        value={draftRole[member.id] ?? member.role}
        onChange={(event) =>
          setDraftRole((prev) => ({ ...prev, [member.id]: event.target.value }))
        }
      >
        {assignRoles.map((role) => (
          <option key={role} value={role}>
            {label("role", role)}
          </option>
        ))}
      </select>
    );
  }

  function toggleAdd() {
    setAddOpen((open) => !open);
    setEditing(null);
    setError(null);
  }

  function startEdit(member: Member) {
    setAddOpen(false);
    setEditing(member);
    setEditName(member.displayName);
    setEditEmail(member.email);
    setEditPassword("");
    setEditConfirm("");
    setError(null);
    setOk(null);
  }

  async function saveEdit(event: FormEvent) {
    event.preventDefault();
    if (!editing) {
      return;
    }
    if (editPassword || editConfirm) {
      if (editPassword !== editConfirm) {
        setError(t("auth.passwordMismatch"));
        setOk(null);
        return;
      }
    }
    setEditSaving(true);
    setError(null);
    setOk(null);
    try {
      const updated = await api<Member>(`/members/${editing.id}`, {
        method: "PUT",
        body: JSON.stringify({
          displayName: editName,
          email: editEmail,
          password: editPassword.trim() ? editPassword : null,
        }),
      });
      setEditing(null);
      await reload();
      if (user?.id === updated.id) {
        await refresh();
      }
      setOk(t("members.updated", { email: updated.email }));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setEditSaving(false);
    }
  }

  return (
    <>
      <div className="topbar">
        <h1>{shopAdmin ? t("members.titleShop") : t("members.title")}</h1>
        {user?.groupName ? (
          <p className="muted">
            {t("members.belongsTo", { owner: user.ownerName ?? user.displayName, group: user.groupName })}
          </p>
        ) : null}
        <button
          className="btn btn-primary btn-small"
          type="button"
          aria-expanded={addOpen}
          aria-controls="members-add-form"
          onClick={toggleAdd}
        >
          {addOpen ? t("common.cancel") : t("members.add")}
        </button>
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
      {ok ? <Alert kind="success" text={ok} /> : null}
      {error ? <Alert kind="error" text={error} /> : null}
      <div
        className={`members-add-wrap${addOpen ? " is-open" : ""}`}
        aria-hidden={!addOpen}
        inert={!addOpen}
      >
        <form
          id="members-add-form"
          className="panel form-grid members-add"
          onSubmit={(event) => void addMember(event)}
        >
          <h2 className="full">{t("members.addTitle")}</h2>
          <div>
            <label htmlFor="member-name">{t("auth.displayName")}</label>
            <input
              id="member-name"
              maxLength={80}
              required={addOpen}
              value={displayName}
              onChange={(event) => setDisplayName(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="member-email">{t("auth.email")}</label>
            <input
              id="member-email"
              type="email"
              required={addOpen}
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="member-password">{t("auth.password")}</label>
            <input
              id="member-password"
              type="password"
              required={addOpen}
              minLength={8}
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="member-confirm">{t("auth.passwordConfirm")}</label>
            <input
              id="member-confirm"
              type="password"
              required={addOpen}
              value={confirm}
              onChange={(event) => setConfirm(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="member-role">{t("members.col.role")}</label>
            <select
              id="member-role"
              value={newRole}
              onChange={(event) => setNewRole(event.target.value)}
            >
              {createRoles.map((role) => (
                <option key={role} value={role}>
                  {label("role", role)}
                </option>
              ))}
            </select>
          </div>
          <div className="full form-actions">
            <button className="btn btn-primary" type="submit" disabled={saving || !addOpen}>
              {saving ? t("common.saving") : t("members.add")}
            </button>
          </div>
        </form>
      </div>
      {editing ? (
        <form className="panel form-grid members-add" onSubmit={(event) => void saveEdit(event)}>
          <h2 className="full">{t("members.editTitle")}</h2>
          <div>
            <label htmlFor="edit-name">{t("auth.displayName")}</label>
            <input
              id="edit-name"
              maxLength={80}
              required
              value={editName}
              onChange={(event) => setEditName(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="edit-email">{t("auth.email")}</label>
            <input
              id="edit-email"
              type="email"
              required
              disabled={editing.roleLocked}
              value={editEmail}
              onChange={(event) => setEditEmail(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="edit-password">{t("members.newPassword")}</label>
            <input
              id="edit-password"
              type="password"
              minLength={8}
              value={editPassword}
              onChange={(event) => setEditPassword(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="edit-confirm">{t("auth.passwordConfirm")}</label>
            <input
              id="edit-confirm"
              type="password"
              value={editConfirm}
              onChange={(event) => setEditConfirm(event.target.value)}
            />
          </div>
          <p className="full muted">{t("members.passwordHint")}</p>
          <div className="full form-actions">
            <button className="btn btn-primary" type="submit" disabled={editSaving}>
              {editSaving ? t("common.saving") : t("members.edit")}
            </button>
            <button className="btn btn-ghost btn-small" type="button" onClick={() => setEditing(null)}>
              {t("common.cancel")}
            </button>
          </div>
        </form>
      ) : null}
      {!members && !error ? <p className="muted">{t("common.loading")}</p> : null}
      {members && members.length === 0 ? (
        <p className="muted">{name ? t("common.filter.empty") : t("common.filter.empty")}</p>
      ) : null}
      {members && members.length > 0 ? (
        <section className="panel">
          <div className="table-wrap members-desktop">
            <table className="members-table">
              <thead>
                <tr>
                  <th>{t("members.col.email")}</th>
                  <th>{t("members.col.name")}</th>
                  <th>{t("members.col.owner")}</th>
                  <th>{t("members.col.role")}</th>
                  <th>{t("members.col.status")}</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {members.map((member) => (
                  <tr key={member.id}>
                    <td>{member.email}</td>
                    <td className="item-name">{member.displayName}</td>
                    <td>{member.ownerName ?? "—"}</td>
                    <td>{roleSelect(member)}</td>
                    <td>
                      <span className={`badge ${member.status === "ACTIVE" ? "badge-ok" : "badge-expired"}`}>
                        {label("userStatus", member.status)}
                      </span>
                    </td>
                    <td>
                      <div className="row-actions">
                        <IconButton
                          icon="edit"
                          label={t("members.edit")}
                          onClick={() => startEdit(member)}
                        />
                        <IconButton
                          icon="save"
                          tone="primary"
                          label={member.roleLocked ? t("members.roleLocked") : t("members.saveRole")}
                          disabled={member.roleLocked}
                          onClick={() => void saveRole(member)}
                        />
                        <IconButton
                          icon={member.status === "ACTIVE" ? "lock" : "unlock"}
                          label={member.status === "ACTIVE" ? t("members.lock") : t("members.unlock")}
                          onClick={() => void toggleStatus(member)}
                        />
                        <IconButton
                          icon="trash"
                          tone="danger"
                          label={canDelete(member) ? t("members.delete") : t("members.deleteLocked")}
                          disabled={!canDelete(member)}
                          onClick={() => askDelete(member)}
                        />
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="member-list">
            {members.map((member) => (
              <article className="member-card" key={member.id}>
                <div className="member-card-head">
                  <div>
                    <strong>{member.displayName}</strong>
                    <span className="muted">{member.email}</span>
                    <span className="muted">
                      {t("members.belongsTo", {
                        owner: member.ownerName ?? "",
                        group: member.groupName ?? "",
                      })}
                    </span>
                  </div>
                  <span className={`badge ${member.status === "ACTIVE" ? "badge-ok" : "badge-expired"}`}>
                    {label("userStatus", member.status)}
                  </span>
                </div>
                <div className="member-card-row">
                  {roleSelect(member)}
                  <IconButton
                    icon="edit"
                    label={t("members.edit")}
                    onClick={() => startEdit(member)}
                  />
                  <IconButton
                    icon="save"
                    tone="primary"
                    label={member.roleLocked ? t("members.roleLocked") : t("members.saveRole")}
                    disabled={member.roleLocked}
                    onClick={() => void saveRole(member)}
                  />
                  <IconButton
                    icon={member.status === "ACTIVE" ? "lock" : "unlock"}
                    label={member.status === "ACTIVE" ? t("members.lock") : t("members.unlock")}
                    onClick={() => void toggleStatus(member)}
                  />
                  <IconButton
                    icon="trash"
                    tone="danger"
                    label={canDelete(member) ? t("members.delete") : t("members.deleteLocked")}
                    disabled={!canDelete(member)}
                    onClick={() => askDelete(member)}
                  />
                </div>
              </article>
            ))}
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
      <ConfirmDialog
        open={pendingDelete !== null}
        title={t("members.confirmDeleteTitle")}
        body={pendingDelete ? t("members.confirmDelete", { email: pendingDelete.email }) : ""}
        confirmLabel={t("members.delete")}
        busy={deleting}
        onCancel={() => {
          if (!deleting) {
            setPendingDelete(null);
          }
        }}
        onConfirm={() => void deleteMember()}
      />
    </>
  );
}
