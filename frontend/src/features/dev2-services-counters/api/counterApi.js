import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 2 - COUNTER API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controller: CounterController.java (/counter/*)
//
// Available Backend Endpoints:
//   GET    /counter/fetchall
//   GET    /counter/fetch/{id}
//   POST   /counter/insert          -> body: { tenantId, branchId, serviceId, counterCode, counterLabel, assignedStaffId, status, isWheelchairAccessible }
//   POST   /counter/insertmany
//   PUT    /counter/update/{id}
//   DELETE /counter/delete/{id}
//
// CROSS-DEVELOPER LINKS:
//   - serviceId comes from serviceApi (Dev 2).
//   - assignedStaffId comes from Dev 1: authApi.getUsersByTenant(tenantId)!
//   - status values in schema.sql: "OPEN", "DRAINING", "PAUSED", "CLOSED".
//   - Dev 3 reads /counter/fetchall to fill the counter dropdown on StaffConsolePage!
// =============================================================================

export const counterApi = {
  // Add your axios calls using httpClient here
};
