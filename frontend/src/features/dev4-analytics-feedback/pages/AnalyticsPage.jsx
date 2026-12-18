import { Link } from "react-router-dom";
import "../dev4.css";

// =============================================================================
// DEVELOPER 4 - STARTER PAGE: Queue Analytics Dashboard (/analytics)
// Replace this stub component with your form, state (useState/useEffect), and tables/charts.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function AnalyticsPage() {
  const active = "/analytics";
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
        <h2 style={{ marginTop: "8px" }}>Queue Analytics Dashboard</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev4-analytics-feedback/pages/AnalyticsPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/analyticsApi.js</code> (<code>/analytics/fetch</code>, <code>/analytics/insert</code>, <code>/analytics/update/{'{id}'}</code>, <code>/analytics/delete/{'{id}'}</code>)</li>
          <li><strong>Link from Dev 1:</strong> Admin navbar &amp; PolicySummaryCard already link to <code>/analytics</code>.</li>
          <li><strong>Seed data:</strong> 5 hourly/daily rows are preloaded in <code>schema.sql</code> for <code>CITY-HOSP</code> (tenant 1, branch 1).</li>
        </ul>
      </div>
    </div>
  );
}
