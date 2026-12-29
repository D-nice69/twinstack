import { useEffect, useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { canSeeReports, isManager, isShop, isSuperAdmin, useAuth } from "../auth";
import { NavIcon, type NavIconName } from "../components/NavIcon";
import { ThemeToggle } from "../components/ThemeToggle";
import { label, t } from "../i18n";

const NAV_KEY = "pantrykeep.navCollapsed";
const MOBILE_QUERY = "(max-width: 960px)";

function initials(name: string) {
  const parts = name.trim().split(/\s+/).filter(Boolean);
  if (parts.length === 0) {
    return "PK";
  }
  if (parts.length === 1) {
    return parts[0].slice(0, 2).toUpperCase();
  }
  return `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase();
}

function readCollapsed() {
  try {
    const saved = localStorage.getItem(NAV_KEY);
    if (saved === "1" || saved === "0") {
      return saved === "1";
    }
  } catch {
    // Ignore storage access issues and fall back to viewport.
  }
  return window.matchMedia(MOBILE_QUERY).matches;
}

export function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const manager = isManager(user);
  const reports = canSeeReports(user);
  const shop = isShop(user);
  const superAdmin = isSuperAdmin(user);
  const [collapsed, setCollapsed] = useState(readCollapsed);
  const [navReady, setNavReady] = useState(false);
  const links: { to: string; key: "nav.dashboard" | "nav.items" | "nav.expiry" | "nav.shopping" | "nav.reports" | "nav.overview" | "nav.members" | "nav.lookups" | "nav.groups" | "nav.account" | "nav.help"; icon: NavIconName; visible: boolean }[] = [
    { to: "/groups", key: "nav.groups", icon: "groups", visible: superAdmin },
    { to: "/dashboard", key: "nav.dashboard", icon: "dashboard", visible: !superAdmin },
    { to: "/items", key: "nav.items", icon: "items", visible: !superAdmin },
    { to: "/expiry", key: "nav.expiry", icon: "expiry", visible: !superAdmin },
    { to: "/shopping", key: "nav.shopping", icon: "shopping", visible: !superAdmin },
    { to: "/reports", key: "nav.reports", icon: "reports", visible: reports && !superAdmin },
    { to: "/reports/overview", key: "nav.overview", icon: "reports", visible: shop && reports && !superAdmin },
    { to: "/members", key: "nav.members", icon: "members", visible: manager },
    { to: "/lookups", key: "nav.lookups", icon: "lookups", visible: manager },
    { to: "/account", key: "nav.account", icon: "account", visible: true },
    { to: "/help", key: "nav.help", icon: "help", visible: !superAdmin },
  ];

  useEffect(() => {
    const frame = window.requestAnimationFrame(() => setNavReady(true));
    return () => window.cancelAnimationFrame(frame);
  }, []);

  useEffect(() => {
    try {
      localStorage.setItem(NAV_KEY, collapsed ? "1" : "0");
    } catch {
      // Preference stays in memory if storage is blocked.
    }
  }, [collapsed]);

  useEffect(() => {
    function onKey(event: KeyboardEvent) {
      if (event.key === "Escape" && window.matchMedia(MOBILE_QUERY).matches) {
        setCollapsed(true);
      }
    }
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, []);

  function toggle() {
    setCollapsed((value) => !value);
  }

  function closeOnMobile() {
    if (window.matchMedia(MOBILE_QUERY).matches) {
      setCollapsed(true);
    }
  }

  async function onLogout() {
    await logout();
    navigate("/login", { replace: true });
  }

  const toggleLabel = collapsed ? t("nav.expand") : t("nav.collapse");

  return (
    <div className={`app${collapsed ? " nav-collapsed" : ""}${navReady ? " nav-animate" : ""}`}>
      <aside className="sidebar">
        <div className="sidebar-top">
          <NavLink className="brand-lockup" to={superAdmin ? "/groups" : "/dashboard"} onClick={closeOnMobile}>
            <span className="brand-mark" aria-hidden="true">
              PK
            </span>
            <span className="brand">
              {t("app.brand")}
              <small>
                {superAdmin
                  ? t("app.taglineSuper")
                  : user?.groupName
                    ? t("app.groupLine", { group: user.groupName })
                    : shop
                      ? t("app.taglineShop")
                      : t("app.tagline")}
              </small>
            </span>
          </NavLink>
          <div className="sidebar-actions">
            <ThemeToggle />
            <button
              className="btn btn-ghost btn-icon nav-toggle"
              type="button"
              aria-expanded={!collapsed}
              aria-controls="app-nav"
              aria-label={toggleLabel}
              title={toggleLabel}
              onClick={toggle}
            >
              <span className="nav-toggle-icons" aria-hidden="true">
                <NavIcon name="menu" />
                <NavIcon name="close" />
              </span>
            </button>
          </div>
        </div>
        <nav id="app-nav">
          {links
            .filter((link) => link.visible)
            .map((link) => (
              <NavLink
                key={link.to}
                to={link.to}
                end
                title={t(link.key)}
                className={({ isActive }) => (isActive ? "active" : undefined)}
                onClick={closeOnMobile}
              >
                <NavIcon name={link.icon} />
                <span className="nav-label">{t(link.key)}</span>
              </NavLink>
            ))}
        </nav>
        <div className="sidebar-foot">
          <div className="user-chip">
            <span className="user-avatar" aria-hidden="true">
              {initials(user?.displayName ?? "")}
            </span>
            <div>
              <strong>{user?.displayName}</strong>
              <span className="muted">{user ? label("role", user.role) : ""}</span>
            </div>
          </div>
          <button
            className="btn btn-ghost btn-small sidebar-logout"
            type="button"
            aria-label={t("auth.logout")}
            title={t("auth.logout")}
            onClick={() => void onLogout()}
          >
            <NavIcon name="logout" />
            <span className="nav-label">{t("auth.logout")}</span>
          </button>
        </div>
      </aside>
      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}
