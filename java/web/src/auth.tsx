import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { api, ensureCsrf } from "./api";

export type Role =
  | "PENDING"
  | "SUPER_ADMIN"
  | "HOUSEHOLD_OWNER"
  | "HOUSEHOLD_MEMBER"
  | "SHOP_ADMIN"
  | "SHOP_MEMBER";

export type SessionUser = {
  id: string;
  email: string;
  displayName: string;
  role: Role;
  status: string;
  groupId?: string | null;
  groupName?: string | null;
  ownerName?: string | null;
};

type AuthState = {
  user: SessionUser | null;
  loading: boolean;
  refresh: () => Promise<SessionUser | null>;
  logout: () => Promise<void>;
};

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(null);
  const [loading, setLoading] = useState(true);

  async function refresh() {
    try {
      await ensureCsrf();
      const me = await api<SessionUser>("/auth/me");
      setUser(me);
      return me;
    } catch {
      setUser(null);
      return null;
    } finally {
      setLoading(false);
    }
  }

  async function logout() {
    await api("/auth/logout", { method: "POST" });
    setUser(null);
  }

  useEffect(() => {
    void refresh();
    function onUnauthenticated() {
      setUser(null);
    }
    window.addEventListener("pantrykeep:unauthenticated", onUnauthenticated);
    return () => window.removeEventListener("pantrykeep:unauthenticated", onUnauthenticated);
  }, []);

  const value = useMemo(() => ({ user, loading, refresh, logout }), [user, loading]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("AuthProvider missing");
  }
  return ctx;
}

export function isSuperAdmin(user: SessionUser | null) {
  return user?.role === "SUPER_ADMIN";
}

export function isOwner(user: SessionUser | null) {
  return user?.role === "HOUSEHOLD_OWNER";
}

export function isShopAdmin(user: SessionUser | null) {
  return user?.role === "SHOP_ADMIN";
}

export function isShop(user: SessionUser | null) {
  return user?.role === "SHOP_ADMIN" || user?.role === "SHOP_MEMBER";
}

export function isManager(user: SessionUser | null) {
  return user?.role === "HOUSEHOLD_OWNER" || user?.role === "SHOP_ADMIN";
}

export function canSeeReports(user: SessionUser | null) {
  return isManager(user) || user?.role === "SHOP_MEMBER";
}
