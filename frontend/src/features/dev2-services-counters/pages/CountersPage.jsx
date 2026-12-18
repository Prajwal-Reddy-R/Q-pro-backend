import { Link } from "react-router-dom";
import "../dev2.css";

// =============================================================================
// DEVELOPER 2 - STARTER PAGE: Counters / Desks Management (/counters)
// Replace this stub component with your form, state (useState/useEffect), and table.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function CountersPage() {
  const active = "/counters";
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
        <h2 style={{ marginTop: "8px" }}>Counters / Desks Management</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev2-services-counters/pages/CountersPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/counterApi.js</code> (<code>/counter/fetchall</code>, <code>/counter/insert</code>, <code>/counter/update/{'{id}'}</code>, <code>/counter/delete/{'{id}'}</code>)</li>
          <li><strong>Link with Dev 1:</strong> Import <code>authApi.getUsersByTenant(tenantId)</code> to populate the <code>assignedStaffId</code> dropdown.</li>
          <li><strong>Link with Dev 3:</strong> Dev 3's staff dispatch console uses your counter IDs to call tokens.</li>
        </ul>
      </div>
    </div>
  );
}
