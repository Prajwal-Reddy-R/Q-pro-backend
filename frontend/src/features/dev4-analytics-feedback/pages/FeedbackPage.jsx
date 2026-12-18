import { Link } from "react-router-dom";
import "../dev4.css";

// =============================================================================
// DEVELOPER 4 - STARTER PAGE: Post-Visit Feedback (/feedback)
// Replace this stub component with your form, state (useState/useEffect), and tables/charts.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function FeedbackPage() {
  const active = "/feedback";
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
        <h2 style={{ marginTop: "8px" }}>Post-Visit Feedback</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev4-analytics-feedback/pages/FeedbackPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/feedbackApi.js</code> (<code>/feedback/fetch</code>, <code>/feedback/insert</code>, <code>/feedback/update/{'{id}'}</code>, <code>/feedback/delete/{'{id}'}</code>)</li>
          <li><strong>Seed test note:</strong> Seed token <code>id = 7</code> (PHARM-001) has no feedback yet. Token <code>id = 8</code> already has feedback (<code>token_id</code> is UNIQUE).</li>
        </ul>
      </div>
    </div>
  );
}
