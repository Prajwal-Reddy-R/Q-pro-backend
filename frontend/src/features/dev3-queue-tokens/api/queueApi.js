//import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 3 - LIVE QUEUE BOARD API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controller: QueueController.java (/api/queue/*)
//
// Available Backend Endpoint:
//   GET /api/queue/branch/{branchId}/live?tenantId=1
//   Returns: { tenantId, branchId, totalTokens, booked, ready, called, inService, completed, tokens: [...] }
//
// TIP: Use setInterval(..., 5000) inside useEffect (with clearInterval cleanup)
//      to auto-refresh the queue board every 5 seconds.
// =============================================================================

// =============================================================================
// DEVELOPER 3 - LIVE QUEUE BOARD API
// =============================================================================

// =============================================================================
// DEVELOPER 3 - LIVE QUEUE BOARD API
// =============================================================================
import httpClient from "../../../shared/api/httpClient.js";

const BASE_URL = "/api/queue";

export const queueApi = {

    // Get live queue details for a branch
    getLiveQueue: async (branchId = 1, tenantId = 1) => {

        const response = await httpClient.get(
            `${BASE_URL}/branch/${branchId}/live`,
            {
                params: {
                    tenantId
                }
            }
        );

        return response.data;
    }
};