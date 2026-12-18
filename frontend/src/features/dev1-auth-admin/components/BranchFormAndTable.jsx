import { useState } from "react";
import { Link } from "react-router-dom";

// Helper: Chrome/Edge <input type="time"> can return "09:30" (5 chars).
// Spring Boot LocalTime works safely with "09:30:00".
function toSqlTime(value) {
  if (value && value.length === 5) {
    return value + ":00";
  }
  return value;
}

export default function BranchFormAndTable({ locationLabel, branches, onCreateBranch }) {
  const [code, setCode] = useState("");
  const [name, setName] = useState("");
  const [address, setAddress] = useState("");
  const [geofenceRadius, setGeofenceRadius] = useState(150);
  const [openTime, setOpenTime] = useState("09:00:00");
  const [closeTime, setCloseTime] = useState("18:00:00");
  const [saving, setSaving] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    const success = await onCreateBranch({
      code: code.trim().toUpperCase(),
      name: name.trim(),
      address: address.trim(),
      latitude: 12.9716,
      longitude: 77.5946,
      geofenceRadiusMeters: Number(geofenceRadius) || 150,
      openTime: toSqlTime(openTime),
      closeTime: toSqlTime(closeTime),
      cutoffMinutes: 30,
      isActive: true,
    });
    if (success) {
      setCode("");
      setName("");
      setAddress("");
      setGeofenceRadius(150);
      setOpenTime("09:00:00");
      setCloseTime("18:00:00");
    }
    setSaving(false);
  }

  return (
    <div className="card">
      <h3>{locationLabel}s &amp; Locations</h3>

      <form onSubmit={handleSubmit}>
        <div className="grid-2">
          <div className="form-group">
            <label htmlFor="branchCode">Location Code</label>
            <input
              id="branchCode"
              className="form-control"
              type="text"
              placeholder="e.g. MAIN-02"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="branchName">Location Name</label>
            <input
              id="branchName"
              className="form-control"
              type="text"
              placeholder="e.g. Indiranagar Clinic"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="branchAddress">Street Address</label>
            <input
              id="branchAddress"
              className="form-control"
              type="text"
              placeholder="100 Feet Road, Bengaluru"
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="geofenceRadius">Geofence Radius (meters)</label>
            <input
              id="geofenceRadius"
              className="form-control"
              type="number"
              min="50"
              value={geofenceRadius}
              onChange={(e) => setGeofenceRadius(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="openTime">Open Time</label>
            <input
              id="openTime"
              className="form-control"
              type="time"
              step="1"
              value={openTime}
              onChange={(e) => setOpenTime(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="closeTime">Close Time</label>
            <input
              id="closeTime"
              className="form-control"
              type="time"
              step="1"
              value={closeTime}
              onChange={(e) => setCloseTime(e.target.value)}
              required
            />
          </div>
        </div>

        <button type="submit" className="btn btn-primary btn-full" disabled={saving}>
          {saving ? "Adding Location..." : "Add Location"}
        </button>
      </form>

      <div className="table-wrap">
        <table className="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Code</th>
              <th>Name</th>
              <th>Address</th>
              <th>Hours</th>
              <th>Active</th>
              <th>Lobby QR</th>
            </tr>
          </thead>
          <tbody>
            {branches.length === 0 ? (
              <tr>
                <td colSpan="7" className="text-center muted-text">
                  No locations found yet.
                </td>
              </tr>
            ) : (
              branches.map((branch) => (
                <tr key={branch.id}>
                  <td>{branch.id}</td>
                  <td>{branch.code}</td>
                  <td>{branch.name}</td>
                  <td>{branch.address}</td>
                  <td>
                    {branch.openTime} - {branch.closeTime}
                  </td>
                  <td>{branch.isActive ? "Yes" : "No"}</td>
                  <td>
                    <Link
                      to={`/kiosk?branchId=${branch.id}`}
                      className="btn btn-outline btn-sm"
                    >
                      Open QR
                    </Link>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
