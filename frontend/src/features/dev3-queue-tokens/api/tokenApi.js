import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 3 - PUBLIC TOKEN API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controllers:
//   TokenPublicController.java (/api/public/tokens/*)
//   TokenController.java       (/tokens/*)
//   TokenEventController.java  (/token-events/*)
//   ServiceSequenceController.java (/service-sequences/*)
//
// Main Workflow Endpoints:
//   POST /api/public/tokens/book
//        body: { tenantId, branchId, serviceId, customerId, serviceCode, source }
//        source: "ONLINE" | "APPOINTMENT" | "WALK_IN"
//   POST /api/public/tokens/{id}/arrive?tenantId=1
//   POST /api/public/tokens/recover
//        body: { tenantId, branchId, tokenNumber, recoveryPin }
//
// CROSS-DEVELOPER LINKS:
//   - tenantId, branchId, and optional qr come from URL query params set by Dev 1:
//     /booking?org=CITY-HOSP&tenantId=1&branchId=1&qr=...
//   - serviceId & serviceCode come from Dev 2: GET /service/fetchall
//   - customerId comes from Dev 4: GET /customer/fetch (seed customerId = 6 is free!)
// =============================================================================

export const tokenApi = {
  // Add your axios calls using httpClient here
};
