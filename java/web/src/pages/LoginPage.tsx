import { useEffect, useState, type FormEvent } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { api, apiOrigin, errorMessage } from "../api";
import { useAuth, type SessionUser } from "../auth";
import { Alert } from "../components/Alert";
import { ThemeToggle } from "../components/ThemeToggle";
import { t } from "../i18n";

export function LoginPage() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const { refresh } = useAuth();
  const [email, setEmail] = useState("admin@local");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (params.get("error") === "google_cancelled") {
      setError(t("auth.googleCancelled"));
    }
  }, [params]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const me = await api<SessionUser>("/auth/login", {
        method: "POST",
        body: JSON.stringify({ email, password }),
      });
      await refresh();
      navigate(me.role === "PENDING" ? "/pending" : me.role === "SUPER_ADMIN" ? "/groups" : "/dashboard", {
        replace: true,
      });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  async function google() {
    setError(null);
    try {
      const status = await api<{ configured: boolean }>("/auth/google-status");
      if (!status.configured) {
        setError(t("auth.googleUnconfigured"));
        return;
      }
      window.location.href = `${apiOrigin()}/oauth2/authorization/google`;
    } catch (err) {
      setError(errorMessage(err));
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
        <form className="auth-card" onSubmit={(event) => void onSubmit(event)}>
          <div className="auth-card-top">
            <div className="brand">{t("app.brand")}</div>
            <ThemeToggle />
          </div>
          <h1>{t("auth.loginTitle")}</h1>
          <p className="muted">{t("auth.demoHint")}</p>
          {error ? <Alert kind="error" text={error} /> : null}
          <label htmlFor="email">{t("auth.email")}</label>
          <input id="email" type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
          <label htmlFor="password">{t("auth.password")}</label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          />
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? t("common.saving") : t("auth.login")}
          </button>
          <button className="btn btn-google" type="button" onClick={() => void google()}>
            {t("auth.google")}
          </button>
        </form>
      </div>
    </div>
  );
}
