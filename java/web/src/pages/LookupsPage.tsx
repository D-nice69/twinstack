import { useState, type FormEvent } from "react";
import { api, errorMessage } from "../api";
import { Alert } from "../components/Alert";
import { ConfirmDialog } from "../components/ConfirmDialog";
import { IconButton } from "../components/IconButton";
import { t } from "../i18n";
import { useLookups, type LookupRow } from "../lookups";

const KINDS = [
  { kind: "CATEGORY", key: "lookups.category", rows: "categories" },
  { kind: "LOCATION", key: "lookups.location", rows: "locations" },
  { kind: "UNIT", key: "lookups.unit", rows: "units" },
] as const;

export function LookupsPage() {
  const { lookups, refresh } = useLookups();
  const [error, setError] = useState<string | null>(null);
  const [ok, setOk] = useState<string | null>(null);
  const [drafts, setDrafts] = useState<Record<string, string>>({
    CATEGORY: "",
    LOCATION: "",
    UNIT: "",
  });
  const [saving, setSaving] = useState<string | null>(null);
  const [editing, setEditing] = useState<LookupRow | null>(null);
  const [editLabel, setEditLabel] = useState("");
  const [pendingDelete, setPendingDelete] = useState<LookupRow | null>(null);
  const [deleting, setDeleting] = useState(false);

  async function add(kind: string, event: FormEvent) {
    event.preventDefault();
    const label = drafts[kind]?.trim() ?? "";
    setSaving(kind);
    setError(null);
    setOk(null);
    try {
      await api("/lookups", {
        method: "POST",
        body: JSON.stringify({ kind, label }),
      });
      setDrafts((current) => ({ ...current, [kind]: "" }));
      await refresh();
      setOk(t("lookups.added", { name: label }));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(null);
    }
  }

  async function saveEdit(event: FormEvent) {
    event.preventDefault();
    if (!editing) {
      return;
    }
    setSaving(editing.id);
    setError(null);
    setOk(null);
    try {
      await api(`/lookups/${editing.id}`, {
        method: "PUT",
        body: JSON.stringify({ label: editLabel }),
      });
      setEditing(null);
      await refresh();
      setOk(t("lookups.renamed", { name: editLabel.trim() }));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(null);
    }
  }

  async function confirmDelete() {
    if (!pendingDelete) {
      return;
    }
    setDeleting(true);
    setError(null);
    setOk(null);
    try {
      await api(`/lookups/${pendingDelete.id}`, { method: "DELETE" });
      setOk(t("lookups.deleted", { name: pendingDelete.label }));
      setPendingDelete(null);
      await refresh();
    } catch (err) {
      setPendingDelete(null);
      setError(errorMessage(err));
    } finally {
      setDeleting(false);
    }
  }

  return (
    <>
      <div className="topbar">
        <h1>{t("lookups.title")}</h1>
      </div>
      <p className="muted">{t("lookups.hint")}</p>
      {error ? <Alert kind="error" text={error} /> : null}
      {ok ? <Alert kind="success" text={ok} /> : null}
      {KINDS.map((section) => {
        const rows = lookups[section.rows];
        return (
          <section className="panel" key={section.kind}>
            <h2>{t(section.key)}</h2>
            <form className="lookup-add" onSubmit={(event) => void add(section.kind, event)}>
              <input
                aria-label={t("lookups.newLabel")}
                placeholder={t("lookups.newPlaceholder")}
                maxLength={40}
                value={drafts[section.kind] ?? ""}
                onChange={(event) => setDrafts((current) => ({ ...current, [section.kind]: event.target.value }))}
              />
              <button className="btn btn-primary btn-small" type="submit" disabled={saving === section.kind}>
                {t("lookups.add")}
              </button>
            </form>
            <div className="table-wrap">
              <table className="lookups-table">
                <thead>
                  <tr>
                    <th>{t("lookups.col.label")}</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((row) => (
                    <tr key={row.id}>
                      <td>{row.label}</td>
                      <td className="row-actions">
                        <IconButton
                          icon="edit"
                          label={t("lookups.edit")}
                          onClick={() => {
                            setEditing(row);
                            setEditLabel(row.label);
                          }}
                        />
                        <IconButton icon="trash" tone="danger" label={t("lookups.delete")} onClick={() => setPendingDelete(row)} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        );
      })}
      {editing ? (
        <div className="dialog-backdrop" role="presentation">
          <form className="panel dialog" onSubmit={(event) => void saveEdit(event)}>
            <h2>{t("lookups.editTitle")}</h2>
            <label htmlFor="lookup-edit">{t("lookups.col.label")}</label>
            <input
              id="lookup-edit"
              maxLength={40}
              required
              value={editLabel}
              onChange={(event) => setEditLabel(event.target.value)}
            />
            <div className="form-actions">
              <button className="btn btn-primary" type="submit" disabled={saving === editing.id}>
                {t("lookups.save")}
              </button>
              <button className="btn btn-ghost" type="button" onClick={() => setEditing(null)}>
                {t("common.cancel")}
              </button>
            </div>
          </form>
        </div>
      ) : null}
      <ConfirmDialog
        open={pendingDelete !== null}
        title={t("lookups.confirmDeleteTitle")}
        body={pendingDelete ? t("lookups.confirmDelete", { name: pendingDelete.label }) : ""}
        confirmLabel={t("lookups.delete")}
        busy={deleting}
        onCancel={() => setPendingDelete(null)}
        onConfirm={() => void confirmDelete()}
      />
    </>
  );
}
