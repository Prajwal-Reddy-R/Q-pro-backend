import { Link } from "react-router-dom";
import "../dev3.css";

// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Recover Digital Ticket (/recover)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function RecoverTicketPage() {
  const active = "/recover";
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
        <h2 style={{ marginTop: "8px" }}>Recover Digital Ticket</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev3-queue-tokens/pages/RecoverTicketPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/tokenApi.js</code> (<code>POST /api/public/tokens/recover</code>)</li>
          <li><strong>Seed test:</strong> Try tokenNumber <code>GEN-003</code> with PIN <code>3003</code> (tenantId 1, branchId 1).</li>
        </ul>
      </div>
    </div>
  );
}
