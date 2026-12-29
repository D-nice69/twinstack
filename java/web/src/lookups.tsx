import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { api } from "./api";
import { isSuperAdmin, useAuth } from "./auth";
import { label } from "./i18n";

export type LookupRow = {
  id: string;
  kind: string;
  code: string;
  label: string;
};

export type Lookups = {
  categories: LookupRow[];
  locations: LookupRow[];
  units: LookupRow[];
};

const EMPTY: Lookups = { categories: [], locations: [], units: [] };

let cache: Lookups = EMPTY;

export function lookupLabel(kind: "category" | "location" | "unit", code: string): string {
  const rows = kind === "category" ? cache.categories : kind === "location" ? cache.locations : cache.units;
  return rows.find((row) => row.code === code)?.label ?? label(kind, code);
}

type LookupState = {
  lookups: Lookups;
  loading: boolean;
  refresh: () => Promise<Lookups>;
};

const LookupContext = createContext<LookupState | null>(null);

export function LookupsProvider({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  const [lookups, setLookups] = useState<Lookups>(EMPTY);
  const [loading, setLoading] = useState(false);

  async function refresh() {
    if (!user || isSuperAdmin(user) || user.role === "PENDING") {
      cache = EMPTY;
      setLookups(EMPTY);
      return EMPTY;
    }
    const body = await api<Lookups>("/lookups");
    cache = body;
    setLookups(body);
    return body;
  }

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    refresh()
      .catch(() => {
        if (!cancelled) {
          cache = EMPTY;
          setLookups(EMPTY);
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false);
        }
      });
    return () => {
      cancelled = true;
    };
  }, [user?.id, user?.role]);

  const value = useMemo(() => ({ lookups, loading, refresh }), [lookups, loading]);
  return <LookupContext.Provider value={value}>{children}</LookupContext.Provider>;
}

export function useLookups() {
  const value = useContext(LookupContext);
  if (!value) {
    throw new Error("LookupsProvider missing");
  }
  return value;
}
