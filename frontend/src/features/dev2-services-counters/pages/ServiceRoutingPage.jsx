import { Link } from "react-router-dom";
import "../dev2.css";

// =============================================================================
// DEVELOPER 2 - STARTER PAGE: Service Routing Graph (/service-routing)
// Replace this stub component with your form, state (useState/useEffect), and table.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function ServiceRoutingPage() {
  const active = "/service-routing";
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
        <h2 style={{ marginTop: "8px" }}>Service Routing Graph</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev2-services-counters/pages/ServiceRoutingPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/serviceEdgeApi.js</code> (<code>/serviceedge/fetchall</code>, <code>/serviceedge/insert</code>, <code>/serviceedge/update/{'{id}'}</code>, <code>/serviceedge/delete/{'{id}'}</code>)</li>
          <li><strong>Link with Dev 1 &amp; Dev 2:</strong> Choose <code>branchId</code> from Dev 1 and <code>fromServiceId</code> / <code>toServiceId</code> from your own <code>serviceApi</code>.</li>
        </ul>
      </div>
    </div>
  );
}
