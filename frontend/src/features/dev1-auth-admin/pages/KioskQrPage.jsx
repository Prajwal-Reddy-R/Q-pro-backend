import { useState, useEffect } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { QRCodeSVG } from "qrcode.react";
import { tenantBranchApi } from "../api/tenantBranchApi.js";
import { getUser } from "../utils/session.js";
import { getErrorMessage } from "../../../shared/api/httpClient.js";
import "../dev1.css";

// =============================================================================
// DEVELOPER 1 - ROTATING LOBBY QR DISPLAY (/kiosk)
// LINKING NOTE FOR DEV 3:
//   The QR code encodes:
//     /booking?org=<ORG_CODE>&tenantId=<TENANT_ID>&branchId=<BRANCH_ID>&qr=<TOKEN>
//   In BookingPage.jsx, read these params with useSearchParams()!
// =============================================================================
export default function KioskQrPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const user = getUser();

  const [orgCode, setOrgCode] = useState("ORG");
  const [tenantName, setTenantName] = useState("QueueWise Pro");
  const [branches, setBranches] = useState([]);
  const [selectedBranchId, setSelectedBranchId] = useState("");
  const [qrToken, setQrToken] = useState("");
  const [error, setError] = useState("");

  async function loadQrForBranch(branchId) {
    if (!branchId) return;
    setError("");
    try {
      const data = await tenantBranchApi.getBranchQr(branchId);
      setQrToken(data.qrToken);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  // Load tenant and branch list on first render
  useEffect(() => {
    if (!user) {
      navigate("/login");
      return;
    }

    async function init() {
      try {
        const [allTenants, branchList] = await Promise.all([
          tenantBranchApi.getTenants(),
          tenantBranchApi.getBranchesByTenant(user.tenantId),
        ]);
        const myTenant = allTenants.find((t) => t.id === user.tenantId);
        if (myTenant) {
          setOrgCode(myTenant.orgCode);
          setTenantName(myTenant.name);
        }
        setBranches(branchList);

        const paramBranch = searchParams.get("branchId");
        const defaultBranch =
          paramBranch ||
          (user.branchId ? String(user.branchId) : "") ||
          (branchList[0] ? String(branchList[0].id) : "");

        setSelectedBranchId(defaultBranch);
      } catch (err) {
        setError(getErrorMessage(err));
      }
    }

    init();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Load QR immediately when branch changes, then refresh every 30 seconds
  useEffect(() => {
    if (!selectedBranchId) return;
    loadQrForBranch(selectedBranchId);

    const timer = setInterval(() => {
      loadQrForBranch(selectedBranchId);
    }, 30000);

    return () => clearInterval(timer);
  }, [selectedBranchId]);

  function handleFullscreen() {
    if (!document.fullscreenElement) {
      document.documentElement.requestFullscreen().catch(() => {});
    } else {
      document.exitFullscreen().catch(() => {});
    }
  }

  if (!user) return null;

  const joinUrl = qrToken
    ? `${window.location.origin}/booking?org=${encodeURIComponent(orgCode)}&tenantId=${user.tenantId}&branchId=${selectedBranchId}&qr=${encodeURIComponent(qrToken)}`
    : "";

  return (
    <div className="container">
      <div className="card dev1-kiosk-card">
        <span className="badge badge-green">ROTATING 5-MIN LOBBY QR</span>
        <h2 style={{ marginTop: "10px", marginBottom: "4px" }}>{tenantName}</h2>
        <p className="muted-text">Scan to open the booking &amp; arrival check-in page.</p>

        <div className="form-group" style={{ maxWidth: "320px", margin: "0 auto" }}>
          <label htmlFor="kioskBranchSelect">Active Location</label>
          <select
            id="kioskBranchSelect"
            className="form-control"
            value={selectedBranchId}
            onChange={(e) => setSelectedBranchId(e.target.value)}
          >
            {branches.map((branch) => (
              <option key={branch.id} value={branch.id}>
                {branch.name} ({branch.code})
              </option>
            ))}
          </select>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <div className="dev1-qr-box">
          {joinUrl ? (
            <QRCodeSVG value={joinUrl} size={220} />
          ) : (
            <p className="muted-text">Loading QR code...</p>
          )}
        </div>

        {joinUrl && (
          <div className="mono-box" style={{ marginBottom: "14px" }}>
            {joinUrl}
          </div>
        )}

        <p className="muted-text">Refreshes automatically every 30 seconds.</p>

        <div className="btn-row" style={{ justifyContent: "center" }}>
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => loadQrForBranch(selectedBranchId)}
          >
            Refresh QR Now
          </button>
          <button type="button" className="btn btn-outline" onClick={handleFullscreen}>
            Full Screen
          </button>
          {user.role === "ORG_ADMIN" && (
            <Link to="/admin" className="btn btn-dark">
              Back to Admin
            </Link>
          )}
        </div>
      </div>
    </div>
  );
}
