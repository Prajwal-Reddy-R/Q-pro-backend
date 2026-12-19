

// =============================================================================
// DEVELOPER 3 - WAIT PREDICTION / ETA API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controllers:
//   TokenPublicController.java    (/api/public/tokens/{id}/eta?tenantId=1)
//   WaitPredictionController.java (/wait-predictions/*)
//
// Main Workflow Endpoint:
//   POST /api/public/tokens/{id}/eta?tenantId=1
//   Returns: { predictedWaitMinutes, windowStartMinutes, windowEndMinutes, confidencePct, emaServiceMinutes }
// =============================================================================

import httpClient from "../../../shared/api/httpClient.js";

export const predictionApi = {

    // Calculate predicted waiting time for a token
    getEta: async (tokenId, tenantId = 1) => {

        const response = await httpClient.post(
            `/api/public/tokens/${tokenId}/eta`,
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