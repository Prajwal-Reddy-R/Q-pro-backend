import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 2 - SERVICE ROUTING GRAPH API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controller: ServiceEdgeController.java (/serviceedge/*)
//
// Available Backend Endpoints:
//   GET    /serviceedge/fetchall
//   GET    /serviceedge/fetch/{id}
//   POST   /serviceedge/insert      -> body: { tenantId, branchId, fromServiceId, toServiceId, transitionWalkMins, isMandatory }
//   POST   /serviceedge/insertmany
//   PUT    /serviceedge/update/{id}
//   DELETE /serviceedge/delete/{id}
//
// CROSS-DEVELOPER LINKS:
//   - fromServiceId and toServiceId reference services.id in the same branchId.
//   - tenantId & branchId come from Dev 1's session.js / tenantBranchApi.js.
// =============================================================================

export const serviceEdgeApi = {
  // Add your axios calls using httpClient here
};
