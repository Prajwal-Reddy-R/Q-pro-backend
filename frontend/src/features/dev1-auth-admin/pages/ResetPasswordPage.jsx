import { useState } from "react";
import { Link } from "react-router-dom";
import { authApi } from "../api/authApi.js";
import { getErrorMessage } from "../../../shared/api/httpClient.js";
import "../dev1.css";

// =============================================================================
// DEVELOPER 1 - PASSWORD RESET PAGE (/reset-password)
// Step 1 calls POST /api/auth/forgot-password?email=...
// Step 2 calls POST /api/auth/reset-password?token=...&newPassword=...
// =============================================================================
export default function ResetPasswordPage() {
  const [forgotEmail, setForgotEmail] = useState("");
  const [generatedToken, setGeneratedToken] = useState("");
  const [resetToken, setResetToken] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function handleRequestToken(e) {
    e.preventDefault();
    setMessage("");
    setError("");
    try {
      const data = await authApi.forgotPassword(forgotEmail.trim());
      setGeneratedToken(data.resetToken);
      setResetToken(data.resetToken);
      setMessage("Reset token generated and filled below.");
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  async function handleResetPassword(e) {
    e.preventDefault();
    setMessage("");
    setError("");
    try {
      const data = await authApi.resetPassword(resetToken.trim(), newPassword);
      setMessage(data.message || "Password updated successfully.");
      setNewPassword("");
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  return (
    <div className="container">
      <div className="card dev1-auth-card">
        <h2>1. Request Reset Token</h2>
        <form onSubmit={handleRequestToken}>
          <div className="form-group">
            <label htmlFor="forgotEmail">Account Email</label>
            <input
              id="forgotEmail"
              className="form-control"
              type="email"
              placeholder="priya@citycare.org"
              value={forgotEmail}
              onChange={(e) => setForgotEmail(e.target.value)}
              required
            />
          </div>
          <button type="submit" className="btn btn-primary btn-full">
            Generate Reset Token
          </button>
        </form>

        {generatedToken && (
          <div className="mono-box" style={{ marginTop: "12px" }}>
            Token: {generatedToken}
          </div>
        )}

        <hr className="divider" />

        <h2>2. Set New Password</h2>
        <form onSubmit={handleResetPassword}>
          <div className="form-group">
            <label htmlFor="resetToken">Reset Token</label>
            <input
              id="resetToken"
              className="form-control"
              type="text"
              value={resetToken}
              onChange={(e) => setResetToken(e.target.value)}
              required
            />
          </div>
          <div className="form-group">
            <label htmlFor="newPassword">New Password</label>
            <input
              id="newPassword"
              className="form-control"
              type="password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              required
            />
          </div>
          <button type="submit" className="btn btn-success btn-full">
            Update Password
          </button>
        </form>

        {message && <div className="alert alert-success">{message}</div>}
        {error && <div className="alert alert-error">{error}</div>}

        <p style={{ marginTop: "14px", fontSize: "13px" }}>
          <Link to="/login">Back to Sign In</Link>
        </p>
      </div>
    </div>
  );
}
