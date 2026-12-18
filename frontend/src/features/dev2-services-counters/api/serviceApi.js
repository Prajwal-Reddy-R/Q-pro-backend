import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 2 - SERVICE CATALOG API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controller: ServiceController.java (/service/*)
// IMPORTANT: Always include the sub-path after /service/ so Vite proxy matches!
//
// Available Backend Endpoints:
//   GET    /service/fetchall
//   GET    /service/fetch/{id}
//   POST   /service/insert          -> body: { tenantId, branchId, serviceCode, serviceName, description, avgServiceMins, requiredDocs, optionalDocs, isActive }
//   POST   /service/insertmany      -> body: [ ... ]
//   PUT    /service/update/{id}
//   DELETE /service/delete/{id}     -> NOTE: Do NOT delete id=1 (GEN) while tokens exist! Test delete on id=5 (DENT).
//
// CROSS-DEVELOPER LINKS:
//   - tenantId & branchId come from Dev 1: getUser() in dev1-auth-admin/utils/session.js
//     and tenantBranchApi.getBranchesByTenant(tenantId).
//   - Dev 3 reads /service/fetchall to fill the service dropdown on Booking & Staff pages!
// =============================================================================

export const serviceApi = {
  // Example:
  // async fetchAll() {
  //   const res = await httpClient.get("/service/fetchall");
  //   return res.data;
  // },
};
