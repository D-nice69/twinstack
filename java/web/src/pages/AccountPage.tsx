import { useState, type FormEvent } from "react";
import { api, errorMessage } from "../api";
import { useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { t } from "../i18n";

export function AccountPage() {
  const { user } = useAuth();
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [ok, setOk] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (newPassword !== confirm) {
      setError(t("auth.passwordMismatch"));
      setOk(null);
      return;
    }
    setSaving(true);
    setError(null);
    setOk(null);
    try {
      await api("/auth/password", {
        method: "PUT",
        body: JSON.stringify({ currentPassword, newPassword }),
      });
      setCurrentPassword("");
      setNewPassword("");
      setConfirm("");
      setOk(t("account.passwordSaved"));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <h1>{t("account.title")}</h1>
      <p className="muted">{user?.email}</p>
      {ok ? <Alert kind="success" text={ok} /> : null}
      {error ? <Alert kind="error" text={error} /> : null}
      <form className="panel form-grid" onSubmit={(event) => void onSubmit(event)}>
        <h2 className="full">{t("account.passwordTitle")}</h2>
        <div className="full">
          <label htmlFor="current-password">{t("account.currentPassword")}</label>
          <input
            id="current-password"
            type="password"
            required
            value={currentPassword}
            onChange={(event) => setCurrentPassword(event.target.value)}
          />
        </div>
        <div>
          <label htmlFor="new-password">{t("members.newPassword")}</label>
          <input
            id="new-password"
            type="password"
            required
            minLength={8}
            value={newPassword}
            onChange={(event) => setNewPassword(event.target.value)}
          />
        </div>
        <div>
          <label htmlFor="confirm-password">{t("auth.passwordConfirm")}</label>
          <input
            id="confirm-password"
            type="password"
            required
            value={confirm}
            onChange={(event) => setConfirm(event.target.value)}
          />
        </div>
        <div className="full form-actions">
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? t("common.saving") : t("account.savePassword")}
          </button>
        </div>
      </form>
    </>
  );
}
