export type NavIconName =
  | "dashboard"
  | "items"
  | "expiry"
  | "shopping"
  | "reports"
  | "members"
  | "lookups"
  | "groups"
  | "account"
  | "help"
  | "logout"
  | "menu"
  | "close"
  | "collapse"
  | "expand"
  | "sun"
  | "moon";

const PATHS: Record<NavIconName, string> = {
  dashboard: "M4 4h7v7H4zM13 4h7v5h-7zM13 11h7v9h-7zM4 13h7v7H4z",
  items: "M4 8 12 4l8 4-8 4-8-4zm0 4 8 4 8-4M4 16l8 4 8-4",
  expiry: "M12 7v5l3 2M12 21a9 9 0 1 1 0-18 9 9 0 0 1 0 18z",
  shopping: "M6 7h15l-1.5 9h-12zM6 7 5 4H2M9 20a1 1 0 1 0 0-2 1 1 0 0 0 0 2zm8 0a1 1 0 1 0 0-2 1 1 0 0 0 0 2z",
  reports: "M5 19V9M12 19V5M19 19v-7",
  members: "M16 19v-1a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v1M9.5 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zM20 19v-1a3.5 3.5 0 0 0-2.5-3.3M16.5 4.2a3.5 3.5 0 0 1 0 6.6",
  lookups: "M5 6h14M5 12h14M5 18h9M16 16l2 2 4-4",
  groups: "M4 7h16M4 12h10M4 17h13M18 15.5 21 18l-3 2.5",
  account: "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM5 20a7 7 0 0 1 14 0",
  help: "M12 17h.01M9.1 9a3 3 0 1 1 4.4 2.7c-.8.4-1.5 1.1-1.5 2.1M12 21a9 9 0 1 1 0-18 9 9 0 0 1 0 18z",
  logout: "M10 7V5h9v14h-9v-2M4 12h11M12 8l4 4-4 4",
  menu: "M4 7h16M4 12h16M4 17h16",
  close: "M6 6l12 12M18 6 6 18",
  collapse: "M15 6 9 12l6 6",
  expand: "M9 6l6 6-6 6",
  sun: "M12 4V2M12 22v-2M4 12H2M22 12h-2M5.6 5.6 4.2 4.2M19.8 19.8l-1.4-1.4M18.4 5.6l1.4-1.4M4.2 19.8l1.4-1.4M12 17a5 5 0 1 0 0-10 5 5 0 0 0 0 10z",
  moon: "M20 14.5A8.5 8.5 0 0 1 9.5 4 7 7 0 1 0 20 14.5z",
};

export function NavIcon({ name }: { name: NavIconName }) {
  return (
    <svg
      className="nav-icon"
      viewBox="0 0 24 24"
      width="18"
      height="18"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <path d={PATHS[name]} />
    </svg>
  );
}
