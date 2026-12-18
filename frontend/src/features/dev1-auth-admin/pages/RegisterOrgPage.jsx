import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { authApi } from "../api/authApi.js";
import { tenantBranchApi } from "../api/tenantBranchApi.js";
import { saveUser } from "../utils/session.js";
import { INDUSTRY_PRESETS, saveOrgLabels } from "../utils/orgLabels.js";
import { getErrorMessage } from "../../../shared/api/httpClient.js";
import "../dev1.css";

// =============================================================================
// DEVELOPER 1 - REGISTER NEW ORGANIZATION PAGE (/register-org)
// Creates 3 records in order:
//   1. POST /api/tenants        -> creates organization
//   2. POST /api/branches       -> creates main branch under tenant.id
//   3. POST /api/auth/register  -> creates ORG_ADMIN account
// =============================================================================
export default function RegisterOrgPage() {
  const navigate = useNavigate();

  const [industry, setIndustry] = useState("COLLEGE");
  const [orgName, setOrgName] = useState("");
  const [orgCode, setOrgCode] = useState("");
  const [visitorLabel, setVisitorLabel] = useState("Student");
  const [stationLabel, setStationLabel] = useState("Desk");
  const [branchName, setBranchName] = useState("Main Campus");
  const [branchAddress, setBranchAddress] = useState("");
  const [fullName, setFullName] = useState("");
  const [staffPin, setStaffPin] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handlePresetChange(newIndustry) {
    setIndustry(newIndustry);
    const preset = INDUSTRY_PRESETS[newIndustry] || INDUSTRY_PRESETS.GENERAL;
    setVisitorLabel(preset.visitor);
    setStationLabel(preset.station);
    setBranchName(preset.defaultBranch);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const cleanCode = orgCode.trim().toUpperCase();

      // Step 1: Create Tenant
      const tenant = await tenantBranchApi.createTenant({
        orgCode: cleanCode,
        name: orgName.trim(),
        vipEnabled: false,
        maxActiveTokens: 1,
        noShowGraceSeconds: 90,
        priorityGraceSeconds: 180,
        autoDispatchSeconds: 15,
      });

      // Step 2: Create Primary Branch
      const branch = await tenantBranchApi.createBranch({
        tenantId: tenant.id,
        code: `${cleanCode}-MAIN`,
        name: branchName.trim(),
        address: branchAddress.trim(),
        latitude: 12.9716,
        longitude: 77.5946,
        geofenceRadiusMeters: 150,
        openTime: "09:00:00",
        closeTime: "18:00:00",
        cutoffMinutes: 30,
        isActive: true,
      });

      // Step 3: Create ORG_ADMIN User
      const adminUser = await authApi.register({
        tenantId: tenant.id,
        branchId: branch.id,
        fullName: fullName.trim(),
        email: email.trim(),
        passwordHash: password,
        staffPin: staffPin.trim(),
        role: "ORG_ADMIN",
        isActive: true,
      });

      const preset = INDUSTRY_PRESETS[industry] || INDUSTRY_PRESETS.GENERAL;
      saveOrgLabels(cleanCode, {
        industry,
        visitor: visitorLabel.trim(),
        station: stationLabel.trim(),
        location: preset.location,
      });

      saveUser(adminUser);
      navigate("/admin");
    } catch (err) {
      setError(getErrorMessage(err));
      setLoading(false);
    }
  }

  return (
    <div className="container">
      <div className="card dev1-register-card">
        <span className="badge">ORGANIZATION ONBOARDING</span>
        <h2 style={{ marginTop: "8px" }}>Register Your Organization</h2>
        <p className="muted-text">
          Creates your workspace, primary location, and ORG_ADMIN account.
        </p>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="industryPreset">Sector / Industry Preset</label>
            <select
              id="industryPreset"
              className="form-control"
              value={industry}
              onChange={(e) => handlePresetChange(e.target.value)}
            >
              <option value="COLLEGE">University / College Admin Block</option>
              <option value="BANK">Bank / Financial Branch</option>
              <option value="VISA">Visa / Passport / Govt Office</option>
              <option value="CLINIC">Hospital / Diagnostic Clinic</option>
              <option value="GENERAL">Other / Custom Organization</option>
            </select>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label htmlFor="orgName">Organization Name</label>
              <input
                id="orgName"
                className="form-control"
                type="text"
                placeholder="e.g. Apex University"
                value={orgName}
                onChange={(e) => setOrgName(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="orgCode">Unique Organization Code</label>
              <input
                id="orgCode"
                className="form-control"
                type="text"
                placeholder="e.g. APEX-UNIV"
                value={orgCode}
                onChange={(e) => setOrgCode(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="visitorLabel">Visitor Label</label>
              <input
                id="visitorLabel"
                className="form-control"
                type="text"
                value={visitorLabel}
                onChange={(e) => setVisitorLabel(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="stationLabel">Service Station Label</label>
              <input
                id="stationLabel"
                className="form-control"
                type="text"
                value={stationLabel}
                onChange={(e) => setStationLabel(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="branchName">Primary Location Name</label>
              <input
                id="branchName"
                className="form-control"
                type="text"
                value={branchName}
                onChange={(e) => setBranchName(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="branchAddress">Street Address</label>
              <input
                id="branchAddress"
                className="form-control"
                type="text"
                placeholder="MG Road, Bengaluru"
                value={branchAddress}
                onChange={(e) => setBranchAddress(e.target.value)}
                required
              />
            </div>
          </div>

          <hr className="divider" />

          <div className="grid-2">
            <div className="form-group">
              <label htmlFor="fullName">Admin Full Name</label>
              <input
                id="fullName"
                className="form-control"
                type="text"
                placeholder="Ananya Rao"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="staffPin">4-Digit Admin PIN</label>
              <input
                id="staffPin"
                className="form-control"
                type="text"
                placeholder="1234"
                maxLength="4"
                pattern="\d{4}"
                value={staffPin}
                onChange={(e) => setStaffPin(e.target.value)}
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="email">Admin Work Email</label>
            <input
              id="email"
              className="form-control"
              type="email"
              placeholder="admin@organization.org"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
              id="password"
              className="form-control"
              type="password"
              placeholder="Minimum 6 characters"
              minLength="6"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
            {loading ? "Creating Workspace..." : "Create Workspace & Sign In"}
          </button>
        </form>

        {error && <div className="alert alert-error">{error}</div>}

        <p style={{ marginTop: "14px", fontSize: "13px" }}>
          Already registered? <Link to="/login">Sign in here</Link>
        </p>
      </div>
    </div>
  );
}
