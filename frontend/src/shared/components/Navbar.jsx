import { Link, useLocation, useNavigate } from "react-router-dom";
import { getUser, logout } from "../../features/dev1-auth-admin/utils/session.js";

// =============================================================================
// SHARED NAVBAR (LINKS ALL 4 DEVELOPERS' SCREENS TOGETHER)
//  - Dev 1 routes: /, /login, /register-org, /admin, /kiosk
//  - Dev 2 routes: /services, /counters, /service-routing, /readiness
//  - Dev 3 routes: /booking, /recover, /staff, /queue
//  - Dev 4 routes: /customers, /notifications, /feedback, /analytics
// =============================================================================
export default function Navbar() {
  const location = useLocation();
  const navigate = useNavigate();

  // Re-reads localStorage whenever the route changes
  const user = getUser();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  function linkClass(path) {
    return location.pathname === path ? "nav-link active" : "nav-link";
  }

  return (
    <header className="navbar">
      <Link to="/" className="navbar-brand">
        Queue<span>Wise Pro</span>
      </Link>

      <nav className="navbar-links">
        {/* Public links (always visible) */}
        <Link to="/" className={linkClass("/")}>
          Home
        </Link>
        <Link to="/booking" className={linkClass("/booking")}>
          Book Token
        </Link>
        <Link to="/recover" className={linkClass("/recover")}>
          Recover
        </Link>
        <Link to="/queue" className={linkClass("/queue")}>
          Live Queue
        </Link>

        {/* When NOT logged in */}
        {!user && (
          <>
            <Link to="/login" className={linkClass("/login")}>
              Sign In
            </Link>
            <Link to="/register-org" className={linkClass("/register-org")}>
              Register Org
            </Link>
          </>
        )}

        {/* When logged in as ORG_ADMIN */}
        {user && user.role === "ORG_ADMIN" && (
          <>
            <Link to="/admin" className={linkClass("/admin")}>
              Admin
            </Link>
            <Link to="/services" className={linkClass("/services")}>
              Services
            </Link>
            <Link to="/staff" className={linkClass("/staff")}>
              Staff
            </Link>
            <Link to="/analytics" className={linkClass("/analytics")}>
              Analytics
            </Link>
            <Link to="/kiosk" className={linkClass("/kiosk")}>
              Lobby QR
            </Link>
            <button type="button" onClick={handleLogout} className="nav-link nav-btn-logout">
              Sign Out
            </button>
          </>
        )}

        {/* When logged in as STAFF (or another role) */}
        {user && user.role !== "ORG_ADMIN" && (
          <>
            <Link to="/staff" className={linkClass("/staff")}>
              Staff Console
            </Link>
            <Link to="/kiosk" className={linkClass("/kiosk")}>
              Lobby QR
            </Link>
            <button type="button" onClick={handleLogout} className="nav-link nav-btn-logout">
              Sign Out
            </button>
          </>
        )}
      </nav>
    </header>
  );
}
