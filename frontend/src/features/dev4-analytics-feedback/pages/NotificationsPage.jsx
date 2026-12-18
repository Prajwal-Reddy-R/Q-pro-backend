import { Link } from "react-router-dom";
import "../dev4.css";

// =============================================================================
// DEVELOPER 4 - STARTER PAGE: Notifications Center (/notifications)
// Replace this stub component with your form, state (useState/useEffect), and tables/charts.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function NotificationsPage() {
  const active = "/notifications";
  return (
    <div className="container">
      <div className="subnav">
        <Link to="/customers" className={active === "/customers" ? "active" : ""}>Customers</Link>
        <Link to="/notifications" className={active === "/notifications" ? "active" : ""}>Notifications</Link>
        <Link to="/feedback" className={active === "/feedback" ? "active" : ""}>Feedback</Link>
        <Link to="/analytics" className={active === "/analytics" ? "active" : ""}>Analytics</Link>
      </div>

      <div className="card">
        <span className="badge badge-amber">DEVELOPER 4 MODULE - TO BE IMPLEMENTED</span>
        <h2 style={{ marginTop: "8px" }}>Notifications Center</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev4-analytics-feedback/pages/NotificationsPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/notificationApi.js</code> (<code>/notification/fetch</code>, <code>/notification/insert</code>, <code>/notification/update/{'{id}'}</code>, <code>/notification/delete/{'{id}'}</code>)</li>
          <li><strong>Link with Dev 3:</strong> Shows alerts tied to <code>tokenId</code> and <code>customerId</code> (3 seeded rows exist in <code>schema.sql</code>).</li>
        </ul>
      </div>
    </div>
  );
}
