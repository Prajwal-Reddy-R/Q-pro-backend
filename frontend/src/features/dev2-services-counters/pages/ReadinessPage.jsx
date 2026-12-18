import { Link } from "react-router-dom";
import "../dev2.css";

// =============================================================================
// DEVELOPER 2 - STARTER PAGE: Token Document Readiness Checks (/readiness)
// Replace this stub component with your form, state (useState/useEffect), and table.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function ReadinessPage() {
  const active = "/readiness";
  return (
    <div className="container">
      <div className="subnav">
        <Link to="/services" className={active === "/services" ? "active" : ""}>Services</Link>
        <Link to="/counters" className={active === "/counters" ? "active" : ""}>Counters</Link>
        <Link to="/service-routing" className={active === "/service-routing" ? "active" : ""}>Service Routing</Link>
        <Link to="/readiness" className={active === "/readiness" ? "active" : ""}>Document Readiness</Link>
      </div>

      <div className="card">
        <span className="badge badge-amber">DEVELOPER 2 MODULE - TO BE IMPLEMENTED</span>
        <h2 style={{ marginTop: "8px" }}>Token Document Readiness Checks</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev2-services-counters/pages/ReadinessPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/readinessApi.js</code> (<code>/tokenreadiness/fetchall</code>, <code>/tokenreadiness/insert</code>, <code>/tokenreadiness/update/{'{id}'}</code>, <code>/tokenreadiness/delete/{'{id}'}</code>)</li>
          <li><strong>Link with Dev 3:</strong> <code>tokenId</code> references Dev 3's tokens (<code>/tokens/fetch</code>). Seed token <code>id = 4</code> (GEN-004) has pending document check!</li>
          <li><strong>Link with Dev 1:</strong> <code>verifiedByUserId</code> comes from <code>getUser().id</code>.</li>
        </ul>
      </div>
    </div>
  );
}
