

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



import httpClient from "../../../shared/api/httpClient.js";

const BASE_URL = "/api/public/tokens";

export const tokenApi = {

    bookToken: async (bookingData) => {

        const response = await httpClient.post(
            `${BASE_URL}/book`,
            bookingData
        );

        return response.data;
    },

    markArrival: async (tokenId, tenantId = 1) => {

        const response = await httpClient.post(
            `${BASE_URL}/${tokenId}/arrive`,
            null,
            {
                params: { tenantId }
            }
        );

        return response.data;
    },

    recoverToken: async (recoveryData) => {

        const response = await httpClient.post(
            `${BASE_URL}/recover`,
            recoveryData
        );

        return response.data;
    }

};