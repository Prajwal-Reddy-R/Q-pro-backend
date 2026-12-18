import { Link } from "react-router-dom";
import "../dev4.css";

// =============================================================================
// DEVELOPER 4 - STARTER PAGE: Customers Directory (/customers)
// Replace this stub component with your form, state (useState/useEffect), and tables/charts.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function CustomersPage() {
  const active = "/customers";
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
        <h2 style={{ marginTop: "8px" }}>Customers Directory</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev4-analytics-feedback/pages/CustomersPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/customerApi.js</code> (<code>/customer/fetch</code>, <code>/customer/insert</code>, <code>/customer/update/{'{id}'}</code>, <code>/customer/delete/{'{id}'}</code>)</li>
          <li><strong>Link with Dev 1 &amp; Dev 3:</strong> Uses <code>tenantId</code> from Dev 1; Dev 3 uses <code>customer.id</code> when booking tokens.</li>
        </ul>
      </div>
    </div>
  );
}
