import { Link } from "react-router-dom";
import { canSeeReports, isManager, isShop, useAuth } from "../auth";
import { t, type MessageKey } from "../i18n";

type HelpScreen = {
  id: string;
  to: string;
  title: MessageKey;
  who: MessageKey;
  purpose: MessageKey;
  example: MessageKey;
  access: "all" | "manager" | "reports" | "shopReports";
};

const SCREENS: HelpScreen[] = [
  {
    id: "dashboard",
    to: "/dashboard",
    title: "nav.dashboard",
    who: "help.who.all",
    purpose: "help.dashboard.purpose",
    example: "help.dashboard.example",
    access: "all",
  },
  {
    id: "items",
    to: "/items",
    title: "nav.items",
    who: "help.who.all",
    purpose: "help.items.purpose",
    example: "help.items.example",
    access: "all",
  },
  {
    id: "itemNew",
    to: "/items/new",
    title: "help.itemNew.title",
    who: "help.who.owner",
    purpose: "help.itemNew.purpose",
    example: "help.itemNew.example",
    access: "manager",
  },
  {
    id: "expiry",
    to: "/expiry",
    title: "nav.expiry",
    who: "help.who.all",
    purpose: "help.expiry.purpose",
    example: "help.expiry.example",
    access: "all",
  },
  {
    id: "shopping",
    to: "/shopping",
    title: "nav.shopping",
    who: "help.who.all",
    purpose: "help.shopping.purpose",
    example: "help.shopping.example",
    access: "all",
  },
  {
    id: "reports",
    to: "/reports",
    title: "nav.reports",
    who: "help.who.owner",
    purpose: "help.reports.purpose",
    example: "help.reports.example",
    access: "reports",
  },
  {
    id: "overview",
    to: "/reports/overview",
    title: "nav.overview",
    who: "help.who.shopReports",
    purpose: "help.overview.purpose",
    example: "help.overview.example",
    access: "shopReports",
  },
  {
    id: "members",
    to: "/members",
    title: "nav.members",
    who: "help.who.owner",
    purpose: "help.members.purpose",
    example: "help.members.example",
    access: "manager",
  },
  {
    id: "lookups",
    to: "/lookups",
    title: "nav.lookups",
    who: "help.who.manager",
    purpose: "help.lookups.purpose",
    example: "help.lookups.example",
    access: "manager",
  },
  {
    id: "account",
    to: "/account",
    title: "nav.account",
    who: "help.who.all",
    purpose: "help.account.purpose",
    example: "help.account.example",
    access: "all",
  },
];

function shopHelpWho(shop: boolean, screen: HelpScreen): MessageKey {
  if (shop && screen.id === "reports") {
    return "help.who.shopReports";
  }
  return screen.who;
}

function shopHelpPurpose(shop: boolean, screen: HelpScreen): MessageKey {
  if (shop && screen.id === "reports") {
    return "help.reports.shop.purpose";
  }
  if (shop && screen.id === "items") {
    return "help.items.shop.purpose";
  }
  return screen.purpose;
}

function shopHelpExample(shop: boolean, screen: HelpScreen): MessageKey {
  if (shop && screen.id === "reports") {
    return "help.reports.shop.example";
  }
  if (shop && screen.id === "items") {
    return "help.items.shop.example";
  }
  return screen.example;
}

function canOpen(access: HelpScreen["access"], manager: boolean, reports: boolean, shop: boolean) {
  if (access === "manager") {
    return manager;
  }
  if (access === "reports") {
    return reports;
  }
  if (access === "shopReports") {
    return shop && reports;
  }
  return true;
}

export function HelpPage() {
  const user = useAuth().user;
  const manager = isManager(user);
  const reports = canSeeReports(user);
  const shop = isShop(user);
  const visibleLinks = SCREENS.filter((screen) => canOpen(screen.access, manager, reports, shop));

  return (
    <>
      <div className="topbar">
        <h1>{t("help.title")}</h1>
      </div>

      <section className="panel help-section">
        <h2>{t("help.about.title")}</h2>
        <p>{t("help.about.p1")}</p>
        <p>{t("help.about.p2")}</p>
      </section>

      <section className="panel help-section">
        <h2>{t("help.story.title")}</h2>
        <p>{t("help.story.body")}</p>
        <ol className="help-list">
          <li>{t("help.story.1")}</li>
          <li>{t("help.story.2")}</li>
          <li>{t("help.story.3")}</li>
          <li>{t("help.story.4")}</li>
          <li>{t("help.story.5")}</li>
        </ol>
      </section>

      <section className="panel help-section">
        <h2>{t("help.links.title")}</h2>
        <p className="muted">{t("help.links.hint")}</p>
        <div className="help-links">
          {visibleLinks.map((screen) => (
            <Link key={screen.id} className="btn btn-ghost btn-small" to={screen.to}>
              {t(screen.title)}
            </Link>
          ))}
        </div>
      </section>

      <h2 className="help-menus-title">{t("help.menus.title")}</h2>
      {SCREENS.map((screen) => (
        <section className="panel help-section" key={screen.id} id={`help-${screen.id}`}>
          <div className="help-section-head">
            <h2>
              {canOpen(screen.access, manager, reports, shop) ? (
                <Link to={screen.to}>{t(screen.title)}</Link>
              ) : (
                t(screen.title)
              )}
            </h2>
            {canOpen(screen.access, manager, reports, shop) ? (
              <Link className="btn btn-ghost btn-small" to={screen.to}>
                {t("help.open")}
              </Link>
            ) : null}
          </div>
          <p className="help-who">{t(shopHelpWho(shop, screen))}</p>
          <p>{t(shopHelpPurpose(shop, screen))}</p>
          <p className="muted">{t(shopHelpExample(shop, screen))}</p>
        </section>
      ))}
    </>
  );
}
