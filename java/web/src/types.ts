export type Item = {
  id: string;
  name: string;
  category: string;
  location: string;
  unit: string;
  quantity: number;
  reorderThreshold: number;
  expiryDate: string | null;
  note: string | null;
  expiryStatus: string;
  catalog?: string;
  costPrice?: number;
  sellPrice?: number;
};

export type Pagination = { page: number; size: number; total: number; totalPages: number };

export type Page<T> = {
  data: T[];
  pagination: Pagination;
};

export type Dashboard = {
  today: string;
  soonCount: number;
  expiredCount: number;
  toBuyCount: number;
  alerts: Item[];
};

export type ExpiryAlerts = {
  soon: Page<Item>;
  expired: Page<Item>;
};

export type ShoppingList = {
  open: Page<ShoppingLine>;
  purchased: Page<ShoppingLine>;
};

export type ShoppingLine = {
  id: string;
  itemId: string;
  itemName: string;
  unit: string;
  suggestedQty: number;
  quantity: number;
  reorderThreshold: number;
  status: string;
  purchasedAt: string | null;
  expiryDate: string | null;
  expiryStatus: string;
};

export type WasteReport = {
  month: string;
  monthInvalid: boolean;
  total: number;
  lines: { itemName: string; unit: string; discardCount: number; discardedQty: number }[];
  pagination: Pagination;
};

export type ShopMonthReport = {
  month: string;
  monthInvalid: boolean;
  lines: {
    itemName: string;
    unit: string;
    deleted: boolean;
    closingQty: number;
    soldQty: number;
    consumedQty: number;
    wastedQty: number;
    revenue: number;
    cogs: number;
  }[];
  totals: { revenue: number; cogs: number; wasted: number };
  pagination: Pagination;
};

export type ApiErrorBody = {
  code: string;
  message: string;
};

export type Member = {
  id: string;
  email: string;
  displayName: string;
  role: string;
  status: string;
  roleAssignedAt: string | null;
  roleAssignedBy: string | null;
  roleLocked: boolean;
  groupId?: string | null;
  groupName?: string | null;
  ownerName?: string | null;
};

export type PantryGroupRow = {
  id: string;
  kind: string;
  name: string;
  ownerUserId: string;
  ownerEmail: string | null;
  ownerName: string | null;
  ownerStatus: string | null;
  memberCount: number;
};

export const LOCATIONS = ["TU_LANH", "TU_DONG", "KE_BEP", "KHO"] as const;
export const CATEGORIES = ["THUC_PHAM", "DO_UONG", "GIA_VI", "VE_SINH", "KHAC"] as const;
export const UNITS = ["CAI", "HOP", "GOI", "G", "ML", "LIT"] as const;
export const EXPIRY_STATUSES = ["NONE", "FRESH", "SOON", "EXPIRED"] as const;
export const MOVEMENTS = ["CONSUME", "IN", "ADJUST", "DISCARD"] as const;
