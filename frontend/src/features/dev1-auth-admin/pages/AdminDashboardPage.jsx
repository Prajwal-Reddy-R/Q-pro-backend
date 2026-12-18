import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { authApi } from "../api/authApi.js";
import { tenantBranchApi } from "../api/tenantBranchApi.js";
import { getUser } from "../utils/session.js";
import { getOrgLabels } from "../utils/orgLabels.js";
import { getErrorMessage } from "../../../shared/api/httpClient.js";
import PolicySummaryCard from "../components/PolicySummaryCard.jsx";
import BranchFormAndTable from "../components/BranchFormAndTable.jsx";
import StaffFormAndTable from "../components/StaffFormAndTable.jsx";
import "../dev1.css";

// =============================================================================
// DEVELOPER 1 - ORGANIZATION ADMIN DASHBOARD (/admin)
// Manages Tenant info, Branches/Locations, and Staff/Admin accounts.
// Also links out to Dev 2 (/services), Dev 3 (/queue), and Dev 4 (/analytics).
// =============================================================================
export default function AdminDashboardPage() {
  const navigate = useNavigate();
  const currentUser = getUser();

  const [tenant, setTenant] = useState(null);
  const [branches, setBranches] = useState([]);
  const [users, setUsers] = useState([]);
  const [error, setError] = useState("");
  const [successMsg, setSuccessMsg] = useState("");

  async function loadDashboard() {
    if (!currentUser) return;
    setError("");
    try {
      const [allTenants, branchList, userList] = await Promise.all([
        tenantBranchApi.getTenants(),
        tenantBranchApi.getBranchesByTenant(currentUser.tenantId),
        authApi.getUsersByTenant(currentUser.tenantId),
      ]);
      const foundTenant = allTenants.find((t) => t.id === currentUser.tenantId) || null;
      setTenant(foundTenant);
      setBranches(branchList);
      setUsers(userList);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  useEffect(() => {
    if (!currentUser) {
      navigate("/login");
      return;
    }
    if (currentUser.role !== "ORG_ADMIN") {
      navigate("/kiosk");
      return;
    }
    loadDashboard();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  if (!currentUser) return null;

  const labels = getOrgLabels(tenant ? tenant.orgCode : "");

  async function handleCreateBranch(branchPayload) {
    setError("");
    setSuccessMsg("");
    try {
      await tenantBranchApi.createBranch({
        tenantId: currentUser.tenantId,
        ...branchPayload,
      });
      setSuccessMsg("Location added successfully.");
      await loadDashboard();
      return true;
    } catch (err) {
      setError(getErrorMessage(err));
      return false;
    }
  }

  async function handleCreateUser(userPayload) {
    setError("");
    setSuccessMsg("");
    try {
      await authApi.register({
        tenantId: currentUser.tenantId,
        ...userPayload,
      });
      setSuccessMsg("Staff account created successfully.");
      await loadDashboard();
      return true;
    } catch (err) {
      setError(getErrorMessage(err));
      return false;
    }
  }

  return (
    <div className="container">
      <div style={{ marginBottom: "12px" }}>
        <h2 style={{ marginBottom: "4px" }}>Organization Admin Dashboard</h2>
        <p className="muted-text" style={{ margin: 0 }}>
          Signed in as <strong>{currentUser.fullName}</strong> ({currentUser.role})
        </p>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {successMsg && <div className="alert alert-success">{successMsg}</div>}

      <PolicySummaryCard tenant={tenant} labels={labels} />

      <BranchFormAndTable
        locationLabel={labels.location}
        branches={branches}
        onCreateBranch={handleCreateBranch}
      />

      <StaffFormAndTable
        stationLabel={labels.station}
        branches={branches}
        users={users}
        onCreateUser={handleCreateUser}
      />
    </div>
  );
}
