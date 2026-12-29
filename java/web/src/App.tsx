import { Navigate, Outlet, Route, Routes, useParams } from "react-router-dom";
import { canSeeReports, isManager, isShop, isShopAdmin, isSuperAdmin, useAuth } from "./auth";
import { AppLayout } from "./layout/AppLayout";
import { DashboardPage } from "./pages/DashboardPage";
import { ExpiryPage } from "./pages/ExpiryPage";
import { ItemEditPage } from "./pages/ItemEditPage";
import { ItemNewPage } from "./pages/ItemNewPage";
import { ItemsPage } from "./pages/ItemsPage";
import { AccountPage } from "./pages/AccountPage";
import { GroupsPage } from "./pages/GroupsPage";
import { HelpPage } from "./pages/HelpPage";
import { LookupsPage } from "./pages/LookupsPage";
import { LoginPage } from "./pages/LoginPage";
import { MembersPage } from "./pages/MembersPage";
import { OverviewReportsPage } from "./pages/OverviewReportsPage";
import { PendingPage } from "./pages/PendingPage";
import { ReportsPage } from "./pages/ReportsPage";
import { ShoppingPage } from "./pages/ShoppingPage";
import { StockPage } from "./pages/StockPage";
import { t } from "./i18n";

function homeOf(role: string | undefined) {
  if (role === "PENDING") {
    return "/pending";
  }
  if (role === "SUPER_ADMIN") {
    return "/groups";
  }
  return "/dashboard";
}

function GuestOnly() {
  const { user, loading } = useAuth();
  if (loading) {
    return <p className="muted">{t("common.loading")}</p>;
  }
  if (user) {
    return <Navigate to={homeOf(user.role)} replace />;
  }
  return <Outlet />;
}

function RequireSession() {
  const { user, loading } = useAuth();
  if (loading) {
    return <p className="muted">{t("common.loading")}</p>;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (user.role === "PENDING") {
    return <Navigate to="/pending" replace />;
  }
  return <Outlet />;
}

function RequirePantry() {
  const { user } = useAuth();
  if (isSuperAdmin(user)) {
    return <Navigate to="/groups" replace />;
  }
  return <Outlet />;
}

function RequireSuperAdmin() {
  const { user } = useAuth();
  if (!isSuperAdmin(user)) {
    return <Navigate to={homeOf(user?.role)} replace />;
  }
  return <Outlet />;
}

function RequireManager() {
  const { user } = useAuth();
  if (!isManager(user)) {
    return <Navigate to="/dashboard" replace />;
  }
  return <Outlet />;
}

function RequireReports() {
  const { user } = useAuth();
  if (!canSeeReports(user)) {
    return <Navigate to="/dashboard" replace />;
  }
  return <Outlet />;
}

function RequireShopReports() {
  const { user } = useAuth();
  if (!isShop(user) || !canSeeReports(user)) {
    return <Navigate to="/dashboard" replace />;
  }
  return <Outlet />;
}

function RequireShopAdmin() {
  const { user } = useAuth();
  if (!isShopAdmin(user)) {
    return <Navigate to="/dashboard" replace />;
  }
  return <Outlet />;
}

function RequirePending() {
  const { user, loading } = useAuth();
  if (loading) {
    return <p className="muted">{t("common.loading")}</p>;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (user.role !== "PENDING") {
    return <Navigate to={homeOf(user.role)} replace />;
  }
  return <PendingPage />;
}

export default function App() {
  return (
    <Routes>
      <Route element={<GuestOnly />}>
        <Route path="/login" element={<LoginPage />} />
      </Route>
      <Route path="/pending" element={<RequirePending />} />
      <Route element={<RequireSession />}>
        <Route element={<AppLayout />}>
          <Route element={<RequireSuperAdmin />}>
            <Route path="/groups" element={<GroupsPage />} />
          </Route>
          <Route element={<RequirePantry />}>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/items" element={<ItemsPage />} />
            <Route path="/expiry" element={<ExpiryPage />} />
            <Route path="/shopping" element={<ShoppingPage />} />
            <Route path="/help" element={<HelpPage />} />
            <Route element={<RequireReports />}>
              <Route path="/reports" element={<ReportsPage />} />
            </Route>
            <Route element={<RequireShopReports />}>
              <Route path="/reports/overview" element={<OverviewReportsPage />} />
            </Route>
            <Route element={<RequireManager />}>
              <Route path="/items/new" element={<ItemNewPage />} />
              <Route path="/items/:id/edit" element={<ItemEditPage />} />
              <Route path="/items/:id/stock" element={<StockPage />} />
              <Route path="/members" element={<MembersPage />} />
              <Route path="/lookups" element={<LookupsPage />} />
            </Route>
            <Route element={<RequireShopAdmin />}>
              <Route path="/items/:id/sell" element={<SellToStockRedirect />} />
            </Route>
          </Route>
          <Route path="/account" element={<AccountPage />} />
          <Route path="*" element={<HomeRedirect />} />
        </Route>
      </Route>
    </Routes>
  );
}

function SellToStockRedirect() {
  const { id } = useParams();
  return <Navigate to={`/items/${id}/stock?type=SELL`} replace />;
}

function HomeRedirect() {
  const { user } = useAuth();
  return <Navigate to={homeOf(user?.role)} replace />;
}
