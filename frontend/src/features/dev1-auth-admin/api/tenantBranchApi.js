import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 1 - TENANT, BRANCH & QR API
// Matches backend TenantBranchController at /api/*
// SHARED WITH DEV 2, DEV 3 & DEV 4:
//   Use tenantBranchApi.getBranchesByTenant(tenantId) to fill branch dropdowns!
// =============================================================================
export const tenantBranchApi = {
  async getTenants() {
    const res = await httpClient.get("/api/tenants");
    return res.data;
  },

  async createTenant(tenantData) {
    const res = await httpClient.post("/api/tenants", tenantData);
    return res.data;
  },

  async getBranchesByTenant(tenantId) {
    const res = await httpClient.get(`/api/tenants/${tenantId}/branches`);
    return res.data;
  },

  async createBranch(branchData) {
    const res = await httpClient.post("/api/branches", branchData);
    return res.data;
  },

  async getBranchQr(branchId) {
    const res = await httpClient.get(`/api/branches/${branchId}/qr`);
    return res.data; // { qrToken: "CITY-MAIN-..." }
  },
};
