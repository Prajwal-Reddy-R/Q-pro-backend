import { Link } from "react-router-dom";
import "../dev3.css";

// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Live Queue Dashboard (/queue)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function LiveQueueBoardPage() {
  const active = "/queue";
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
        <h2 style={{ marginTop: "8px" }}>Live Queue Dashboard</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev3-queue-tokens/pages/LiveQueueBoardPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API file:</strong> <code>api/queueApi.js</code> (<code>GET /api/queue/branch/{'{branchId}'}/live?tenantId=1</code>)</li>
          <li><strong>Link with Dev 1:</strong> Load branches from <code>tenantBranchApi.getBranchesByTenant(tenantId)</code> for the branch selector.</li>
        </ul>
      </div>
    </div>
  );
}
