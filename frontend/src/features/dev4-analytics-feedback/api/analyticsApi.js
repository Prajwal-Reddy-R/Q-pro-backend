import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 4 - ANALYTICS API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controller: AnalyticsController.java (/analytics/*)
//
// Available Backend Endpoints:
//   GET    /analytics/fetch
//   GET    /analytics/fetchbyid/{id}
//   POST   /analytics/insert         -> body: { tenantId, branchId, serviceId, bucketDate, bucketHour, granularity, tokensIssued, tokensCompleted, tokensNoShow, tokensAbandoned, avgWaitMinutes, avgServiceMinutes, queueHealthScore, jainsFairnessScore, counterUtilizationPct }
//   POST   /analytics/insertmany
//   PUT    /analytics/update/{id}
//   DELETE /analytics/delete/{id}
//
// CROSS-DEVELOPER LINKS:
//   - Linked from Dev 1's Navbar & Admin PolicySummaryCard ("Analytics" button).
//   - Filter rows by tenantId / branchId from Dev 1's getUser().
// =============================================================================

export const analyticsApi = {
  // Add your axios calls using httpClient here
};
