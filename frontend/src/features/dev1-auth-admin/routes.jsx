import LandingPage from "./pages/LandingPage.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import RegisterOrgPage from "./pages/RegisterOrgPage.jsx";
import ResetPasswordPage from "./pages/ResetPasswordPage.jsx";
import AdminDashboardPage from "./pages/AdminDashboardPage.jsx";
import KioskQrPage from "./pages/KioskQrPage.jsx";

// =============================================================================
// DEVELOPER 1 ROUTES (Imported by src/App.jsx)
// =============================================================================
const dev1Routes = [
  { path: "/", element: <LandingPage /> },
  { path: "/login", element: <LoginPage /> },
  { path: "/register-org", element: <RegisterOrgPage /> },
  { path: "/reset-password", element: <ResetPasswordPage /> },
  { path: "/admin", element: <AdminDashboardPage /> },
  { path: "/kiosk", element: <KioskQrPage /> },
];

export default dev1Routes;
