import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { authApi } from "../api/authApi.js";
import { saveUser } from "../utils/session.js";
import { getErrorMessage } from "../../../shared/api/httpClient.js";
import "../dev1.css";

// =============================================================================
// DEVELOPER 1 - LOGIN PAGE (/login)
// NOTE FOR DEV 3:
//   Currently STAFF users redirect to "/kiosk" because Dev 1's kiosk is complete.
//   Once Dev 3 builds StaffConsolePage.jsx, change "/kiosk" below to "/staff"!
// =============================================================================
export default function LoginPage() {
  const navigate = useNavigate();
  const [selectedTab, setSelectedTab] = useState("ORG_ADMIN");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const user = await authApi.login(email.trim(), password);
      saveUser(user);

      if (user.role === "ORG_ADMIN") {
        navigate("/admin");
      } else {
        // Change to "/staff" after Dev 3 finishes StaffConsolePage.jsx
        navigate("/kiosk");
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="container">
      <div className="card dev1-auth-card">
        <h2>Sign In to QueueWise Pro</h2>
        <p className="muted-text">Sign in with your organization email and password.</p>

        <div className="dev1-role-tabs">
          <button
            type="button"
            className={
              selectedTab === "ORG_ADMIN" ? "dev1-role-tab active" : "dev1-role-tab"
            }
            onClick={() => setSelectedTab("ORG_ADMIN")}
          >
            Organization Admin
          </button>
          <button
            type="button"
            className={selectedTab === "STAFF" ? "dev1-role-tab active" : "dev1-role-tab"}
            onClick={() => setSelectedTab("STAFF")}
          >
            Counter Staff
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="loginEmail">Work Email</label>
            <input
              id="loginEmail"
              className="form-control"
              type="email"
              placeholder={
                selectedTab === "ORG_ADMIN"
                  ? "admin@citycare.org"
                  : "priya@citycare.org"
              }
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="loginPassword">Password</label>
            <div className="dev1-password-row">
              <input
                id="loginPassword"
                className="form-control"
                type={showPassword ? "text" : "password"}
                placeholder="Enter password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? "Hide" : "Show"}
              </button>
            </div>
          </div>

          <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
            {loading ? "Signing In..." : "Sign In"}
          </button>
        </form>

        {error && <div className="alert alert-error">{error}</div>}

        <div className="dev1-demo-hint">
          <strong>Seeded Test Logins (from schema.sql):</strong>
          <br />
          Admin: <code>admin@citycare.org</code> / <code>Pass@123</code>
          <br />
          Staff: <code>priya@citycare.org</code> / <code>Pass@123</code>
        </div>

        <p style={{ marginTop: "14px", fontSize: "13px" }}>
          <Link to="/reset-password">Forgot / Reset Password?</Link>
        </p>
        <hr className="divider" />
        <p style={{ fontSize: "13px", margin: 0 }}>
          New organization? <Link to="/register-org">Create an account</Link>
        </p>
      </div>
    </div>
  );
}
