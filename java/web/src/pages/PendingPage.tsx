import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { api, errorMessage } from "../api";
import { useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { ThemeToggle } from "../components/ThemeToggle";
import { t } from "../i18n";

export function PendingPage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [ok, setOk] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  async function onLogout() {
    await logout();
    navigate("/login", { replace: true });
  }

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
    <div className="auth-wrap">
      <div className="auth-shell">
        <aside className="auth-aside">
          <div className="brand">{t("app.brand")}</div>
          <h2>{t("auth.asideTitle")}</h2>
          <p>{t("auth.asideBody")}</p>
        </aside>
        <div className="auth-card">
          <div className="auth-card-top">
            <div className="brand">{t("app.brand")}</div>
            <ThemeToggle />
          </div>
          <h1>{t("auth.pendingTitle")}</h1>
          <p>{t("auth.pendingBody", { email: user?.email ?? "" })}</p>
          {ok ? <Alert kind="success" text={ok} /> : null}
          {error ? <Alert kind="error" text={error} /> : null}
          <form onSubmit={(event) => void onSubmit(event)}>
            <h2>{t("account.passwordTitle")}</h2>
            <label htmlFor="pending-current">{t("account.currentPassword")}</label>
            <input
              id="pending-current"
              type="password"
              required
              value={currentPassword}
              onChange={(event) => setCurrentPassword(event.target.value)}
            />
            <label htmlFor="pending-new">{t("members.newPassword")}</label>
            <input
              id="pending-new"
              type="password"
              required
              minLength={8}
              value={newPassword}
              onChange={(event) => setNewPassword(event.target.value)}
            />
            <label htmlFor="pending-confirm">{t("auth.passwordConfirm")}</label>
            <input
              id="pending-confirm"
              type="password"
              required
              value={confirm}
              onChange={(event) => setConfirm(event.target.value)}
            />
            <button className="btn btn-primary" type="submit" disabled={saving}>
              {saving ? t("common.saving") : t("account.savePassword")}
            </button>
          </form>
          <button className="btn btn-ghost" type="button" onClick={() => void onLogout()}>
            {t("auth.logout")}
          </button>
        </div>
      </div>
    </div>
  );
}
