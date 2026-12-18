import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 1 - AUTH API (matches backend AuthController at /api/auth/*)
// SHARED WITH DEV 2:
//   Dev 2 can call authApi.getUsersByTenant(tenantId) to fill the
//   "Assigned Staff" dropdown when creating a counter!
// =============================================================================
export const authApi = {
  async login(email, password) {
    // Backend uses @RequestParam email & password
    const res = await httpClient.post("/api/auth/login", null, {
      params: { email, password },
    });
    return res.data;
  },

  async register(userData) {
    const res = await httpClient.post("/api/auth/register", userData);
    return res.data;
  },

  async getUsersByTenant(tenantId) {
    const res = await httpClient.get(`/api/auth/tenants/${tenantId}/users`);
    return res.data;
  },

  async forgotPassword(email) {
    const res = await httpClient.post("/api/auth/forgot-password", null, {
      params: { email },
    });
    return res.data;
  },

  async resetPassword(token, newPassword) {
    const res = await httpClient.post("/api/auth/reset-password", null, {
      params: { token, newPassword },
    });
    return res.data;
  },
};
