import { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import { tenantBranchApi } from "../api/tenantBranchApi.js";
import "../dev1.css";

// =============================================================================
// DEVELOPER 1 - PUBLIC LANDING PAGE (/)
// LINKING NOTE FOR DEV 3:
//   When a visitor enters or clicks an Organization Code below, this page
//   redirects to: /booking?org=<ORG_CODE>&tenantId=<TENANT_ID>
//   In BookingPage.jsx, read those values using React Router's useSearchParams().
// =============================================================================
export default function LandingPage() {
  const navigate = useNavigate();
  const [orgCode, setOrgCode] = useState("");
  const [tenants, setTenants] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadTenants() {
      try {
        const list = await tenantBranchApi.getTenants();
        setTenants(Array.isArray(list) ? list : []);
      } catch {
        // Backend might be stopped while editing UI
      }
    }
    loadTenants();
  }, []);

  function goToBooking(tenant) {
    navigate(`/booking?org=${encodeURIComponent(tenant.orgCode)}&tenantId=${tenant.id}`);
  }

  async function handleJoinSubmit(e) {
    e.preventDefault();
    setError("");
    const code = orgCode.trim().toUpperCase();

    let list = tenants;
    if (list.length === 0) {
      try {
        list = await tenantBranchApi.getTenants();
        setTenants(list);
      } catch {
        setError("Cannot reach backend server on port 8082. Start Spring Boot first.");
        return;
      }
    }

    const match = list.find((t) => t.orgCode.toUpperCase() === code);
    if (!match) {
      setError(`No organization found with code "${code}".`);
      return;
    }

    goToBooking(match);
  }

  return (
    <div className="container">
      <section className="dev1-hero">
        <span className="badge">MULTI-TENANT | HOSPITALS | BANKS | COLLEGES | OFFICES</span>
        <h1>Eliminate Waiting Lines Across Any Organization.</h1>
        <p>
          Create organization workspaces, manage branches and staff accounts, display rotating
          lobby QR codes, and let visitors join digital queues smoothly.
        </p>
        <div className="btn-row">
          <Link to="/register-org" className="btn btn-primary">
            + Register Organization
          </Link>
          <Link to="/login" className="btn btn-dark">
            Admin / Staff Sign In
          </Link>
          <Link to="/queue" className="btn btn-success">
            View Live Queue (Dev 3)
          </Link>
        </div>
      </section>

      <div className="grid-2">
        <div className="card">
          <span className="badge badge-green">VISITOR QUICK JOIN</span>
          <h3 style={{ marginTop: "10px" }}>Have an Organization Code?</h3>
          <p className="muted-text">
            Enter the code shown at the reception desk to jump to the booking page.
          </p>

          <form onSubmit={handleJoinSubmit}>
            <div className="form-group">
              <label htmlFor="orgCodeInput">Organization Code</label>
              <input
                id="orgCodeInput"
                className="form-control"
                type="text"
                placeholder="e.g. CITY-HOSP or APEX-CLINIC"
                value={orgCode}
                onChange={(e) => setOrgCode(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-success btn-full">
              Find Venue &amp; Open Booking
            </button>
          </form>

          {error && <div className="alert alert-error">{error}</div>}

          {tenants.length > 0 && (
            <div style={{ marginTop: "16px" }}>
              <p className="muted-text" style={{ marginBottom: "6px", fontWeight: "bold" }}>
                Registered Organizations on Server:
              </p>
              <div className="dev1-org-pills">
                {tenants.map((t) => (
                  <button
                    key={t.id}
                    type="button"
                    className="dev1-pill-btn"
                    onClick={() => goToBooking(t)}
                  >
                    {t.name} ({t.orgCode})
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>

        <div className="card">
          <span className="badge">TEAM MODULE DIRECTORY</span>
          <h3 style={{ marginTop: "10px" }}>Where Each Developer Works</h3>
          <ul className="stub-list">
            <li>
              <strong>Dev 1 (Completed):</strong>{" "}
              <Link to="/register-org">Register Org</Link>, <Link to="/login">Login</Link>,{" "}
              <Link to="/reset-password">Reset Password</Link>,{" "}
              <Link to="/admin">Admin Dashboard</Link>, <Link to="/kiosk">Lobby QR Kiosk</Link>
            </li>
            <li>
              <strong>Dev 2 (Scaffold Ready):</strong>{" "}
              <Link to="/services">Services</Link>, <Link to="/counters">Counters</Link>,{" "}
              <Link to="/service-routing">Service Routing</Link>,{" "}
              <Link to="/readiness">Readiness Checks</Link>
            </li>
            <li>
              <strong>Dev 3 (Scaffold Ready):</strong>{" "}
              <Link to="/booking">Book Token</Link>, <Link to="/recover">Recover Ticket</Link>,{" "}
              <Link to="/staff">Staff Console</Link>, <Link to="/queue">Live Queue</Link>
            </li>
            <li>
              <strong>Dev 4 (Scaffold Ready):</strong>{" "}
              <Link to="/customers">Customers</Link>,{" "}
              <Link to="/notifications">Notifications</Link>,{" "}
              <Link to="/feedback">Feedback</Link>, <Link to="/analytics">Analytics</Link>
            </li>
          </ul>
        </div>
      </div>
    </div>
  );
}
