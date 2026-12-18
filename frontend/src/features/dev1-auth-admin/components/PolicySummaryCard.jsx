import { Link } from "react-router-dom";

// Simple summary card shown at the top of AdminDashboardPage
// LINKS TO:
//  - Dev 2: /services
//  - Dev 3: /queue
//  - Dev 4: /analytics
//  - Dev 1: /kiosk
export default function PolicySummaryCard({ tenant, labels }) {
  if (!tenant) {
    return (
      <div className="card">
        <h3>Workspace &amp; Queue Policies</h3>
        <p className="muted-text">Loading organization details...</p>
      </div>
    );
  }

  return (
    <div className="card">
      <div className="dev1-policy-header">
        <div>
          <span className="badge">
            tenant_id: {tenant.id} | {tenant.orgCode}
          </span>
          <span className={tenant.vipEnabled ? "badge badge-green" : "badge badge-amber"}>
            VIP Priority: {tenant.vipEnabled ? "ON" : "OFF"}
          </span>

          <h3 style={{ marginTop: "8px", marginBottom: "4px" }}>
            {tenant.name} — Workspace Policies
          </h3>

          <p className="muted-text" style={{ margin: 0 }}>
            Labels: {labels.visitor} / {labels.station} | Max Active Tokens:{" "}
            {tenant.maxActiveTokens} | No-Show Grace: {tenant.noShowGraceSeconds}s |
            Priority Grace: {tenant.priorityGraceSeconds}s | Auto-Dispatch:{" "}
            {tenant.autoDispatchSeconds}s
          </p>
        </div>

        <div className="btn-row" style={{ marginTop: 0 }}>
          {/* Links to Dev 2, Dev 3, Dev 4, and Dev 1 Kiosk */}
          <Link to="/services" className="btn btn-dark">
            Services &amp; Counters (Dev 2)
          </Link>
          <Link to="/queue" className="btn btn-outline">
            Live Queue (Dev 3)
          </Link>
          <Link to="/analytics" className="btn btn-outline">
            Analytics (Dev 4)
          </Link>
          <Link to="/kiosk" className="btn btn-primary">
            Open Lobby QR
          </Link>
        </div>
      </div>
    </div>
  );
}
