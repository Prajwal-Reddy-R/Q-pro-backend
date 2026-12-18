import { Link } from "react-router-dom";
import "../dev3.css";

// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Staff Walk-In & Counter Dispatch Console (/staff)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function StaffConsolePage() {
  const active = "/staff";
  return (
    <div className="container">
      <div className="subnav">
        <Link to="/booking" className={active === "/booking" ? "active" : ""}>Book Token</Link>
        <Link to="/recover" className={active === "/recover" ? "active" : ""}>Recover Ticket</Link>
        <Link to="/staff" className={active === "/staff" ? "active" : ""}>Staff Console</Link>
        <Link to="/queue" className={active === "/queue" ? "active" : ""}>Live Queue</Link>
      </div>

      <div className="card">
        <span className="badge badge-amber">DEVELOPER 3 MODULE - TO BE IMPLEMENTED</span>
        <h2 style={{ marginTop: "8px" }}>Staff Walk-In & Counter Dispatch Console</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev3-queue-tokens/pages/StaffConsolePage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/dispatchApi.js</code> &amp; <code>api/tokenApi.js</code> (source = <code>"WALK_IN"</code>)</li>
          <li><strong>Link with Dev 1:</strong> Tell Dev 1 to change the STAFF login redirect in <code>LoginPage.jsx</code> from <code>/kiosk</code> to <code>/staff</code> once ready.</li>
          <li><strong>Link with Dev 2:</strong> Load counters from <code>GET /counter/fetchall</code> and services from <code>GET /service/fetchall</code>.</li>
        </ul>
      </div>
    </div>
  );
}
