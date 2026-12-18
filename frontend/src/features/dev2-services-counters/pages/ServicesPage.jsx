import { Link } from "react-router-dom";
import "../dev2.css";

// =============================================================================
// DEVELOPER 2 - STARTER PAGE: Services Management (/services)
// Replace this stub component with your form, state (useState/useEffect), and table.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function ServicesPage() {
  const active = "/services";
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
        <h2 style={{ marginTop: "8px" }}>Services Management</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev2-services-counters/pages/ServicesPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/serviceApi.js</code> (<code>/service/fetchall</code>, <code>/service/insert</code>, <code>/service/update/{'{id}'}</code>, <code>/service/delete/{'{id}'}</code>)</li>
          <li><strong>Link with Dev 1:</strong> Import <code>getUser()</code> from <code>dev1-auth-admin/utils/session.js</code> and <code>tenantBranchApi.getBranchesByTenant(tenantId)</code> for the branch dropdown.</li>
          <li><strong>Link to Dev 3:</strong> Dev 3's booking &amp; staff pages read your services (<code>id</code>, <code>serviceCode</code>, <code>serviceName</code>).</li>
          <li><strong>Seed test note:</strong> Test DELETE only on service <code>id = 5</code> (DENT), not <code>id = 1</code> (GEN).</li>
        </ul>
      </div>
    </div>
  );
}
