import { Link } from "react-router-dom";
import "../dev3.css";

// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Online Token Booking & Arrival Check-In (/booking)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
export default function BookingPage() {
  const active = "/booking";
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
        <h2 style={{ marginTop: "8px" }}>Online Token Booking & Arrival Check-In</h2>
        <p className="muted-text">
          Build this page inside <code>src/features/dev3-queue-tokens/pages/BookingPage.jsx</code>.
        </p>
        <ul className="stub-list">
          <li><strong>API files:</strong> <code>api/tokenApi.js</code> &amp; <code>api/predictionApi.js</code></li>
          <li><strong>Link from Dev 1:</strong> Read <code>org</code>, <code>tenantId</code>, <code>branchId</code>, and <code>qr</code> from the URL using <code>useSearchParams()</code> (sent by LandingPage &amp; KioskQrPage).</li>
          <li><strong>Link with Dev 2:</strong> Load service list from <code>GET /service/fetchall</code> to fill the service dropdown (<code>serviceId</code> + <code>serviceCode</code>).</li>
          <li><strong>Link with Dev 4:</strong> <code>customerId</code> links to Dev 4's customers (seed <code>customerId = 6</code> is ready for fresh booking tests).</li>
          <li><strong>Link to Dev 4:</strong> After a token becomes <code>COMPLETED</code>, you can link the visitor to <code>/feedback?tokenId=...</code>.</li>
        </ul>
      </div>
    </div>
  );
}
