import { useState, useEffect } from "react";

export default function StaffFormAndTable({ stationLabel, branches, users, onCreateUser }) {
  const [branchId, setBranchId] = useState("");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [staffPin, setStaffPin] = useState("");
  const [role, setRole] = useState("STAFF");
  const [saving, setSaving] = useState(false);

  // Set default branch once branches finish loading
  useEffect(() => {
    if (!branchId && branches.length > 0) {
      setBranchId(String(branches[0].id));
    }
  }, [branches, branchId]);

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    const success = await onCreateUser({
      branchId: Number(branchId),
      fullName: fullName.trim(),
      email: email.trim(),
      passwordHash: password,
      staffPin: staffPin.trim(),
      role,
      isActive: true,
    });
    if (success) {
      setFullName("");
      setEmail("");
      setPassword("");
      setStaffPin("");
      setRole("STAFF");
    }
    setSaving(false);
  }

  return (
    <div className="card">
      <h3>{stationLabel} Staff &amp; Admin Accounts</h3>

      <form onSubmit={handleSubmit}>
        <div className="grid-2">
          <div className="form-group">
            <label htmlFor="userBranch">Assigned Branch</label>
            <select
              id="userBranch"
              className="form-control"
              value={branchId}
              onChange={(e) => setBranchId(e.target.value)}
              required
            >
              {branches.map((branch) => (
                <option key={branch.id} value={branch.id}>
                  {branch.name} (ID: {branch.id})
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="userFullName">Full Name</label>
            <input
              id="userFullName"
              className="form-control"
              type="text"
              placeholder="e.g. Kiran Patel"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="userEmail">Work Email</label>
            <input
              id="userEmail"
              className="form-control"
              type="email"
              placeholder="kiran@organization.org"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="userPassword">Password</label>
            <input
              id="userPassword"
              className="form-control"
              type="password"
              placeholder="Minimum 6 characters"
              minLength="6"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="userPin">4-Digit Staff PIN</label>
            <input
              id="userPin"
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

          <div className="form-group">
            <label htmlFor="userRole">Role</label>
            <select
              id="userRole"
              className="form-control"
              value={role}
              onChange={(e) => setRole(e.target.value)}
            >
              <option value="STAFF">STAFF</option>
              <option value="ORG_ADMIN">ORG_ADMIN</option>
            </select>
          </div>
        </div>

        <button type="submit" className="btn btn-primary btn-full" disabled={saving}>
          {saving ? "Creating Account..." : "Create Staff Account"}
        </button>
      </form>

      <div className="table-wrap">
        <table className="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Branch ID</th>
              <th>Role</th>
              <th>Active</th>
            </tr>
          </thead>
          <tbody>
            {users.length === 0 ? (
              <tr>
                <td colSpan="6" className="text-center muted-text">
                  No staff accounts found yet.
                </td>
              </tr>
            ) : (
              users.map((u) => (
                <tr key={u.id}>
                  <td>{u.id}</td>
                  <td>{u.fullName}</td>
                  <td>{u.email}</td>
                  <td>{u.branchId ?? "-"}</td>
                  <td>{u.role}</td>
                  <td>{u.isActive ? "Yes" : "No"}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
