

// =============================================================================
// DEVELOPER 3 - STAFF COUNTER DISPATCH API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controller: StaffDispatchController.java (/api/staff/*)
//
// Available Backend Endpoints:
//   POST /api/staff/counters/{counterId}/call-next?tenantId=1&branchId=1&serviceId=1
//   POST /api/staff/tokens/{tokenId}/start?tenantId=1
//   POST /api/staff/tokens/{tokenId}/complete?tenantId=1
//
// CROSS-DEVELOPER LINKS:
//   - counterId & serviceId come from Dev 2 (/counter/fetchall, /service/fetchall).
//   - After Dev 3 builds StaffConsolePage.jsx, tell Dev 1 to change STAFF redirect
//     in dev1-auth-admin/pages/LoginPage.jsx from "/kiosk" to "/staff"!
// =============================================================================

import httpClient from "../../../shared/api/httpClient.js";

export const dispatchApi = {

    // 1. Call next token
    callNext: async (counterId, tenantId = 1, branchId = 1, serviceId = 1) => {

        const response = await httpClient.post(
            `/api/staff/counters/${counterId}/call-next`,
            null,
            {
                params: {
                    tenantId,
                    branchId,
                    serviceId
                }
            }
        );

        return response.data;
    },

    // 2. Start service
    startService: async (tokenId, tenantId = 1) => {

        const response = await httpClient.post(
            `/api/staff/tokens/${tokenId}/start`,
            null,
            {
                params: {
                    tenantId
                }
            }
        );

        return response.data;
    },

    // 3. Complete service
    completeService: async (tokenId, tenantId = 1) => {

        const response = await httpClient.post(
            `/api/staff/tokens/${tokenId}/complete`,
            null,
            {
                params: {
                    tenantId
                }
            }
        );

        return response.data;
    }
};
