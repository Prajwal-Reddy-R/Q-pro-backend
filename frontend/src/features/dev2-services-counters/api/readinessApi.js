import httpClient from "../../../shared/api/httpClient.js";

// =============================================================================
// DEVELOPER 2 - TOKEN READINESS CHECKS API (STUB - IMPLEMENT YOUR METHODS HERE)
// Backend Controller: TokenReadinessCheckController.java (/tokenreadiness/*)
//
// Available Backend Endpoints:
//   GET    /tokenreadiness/fetchall
//   GET    /tokenreadiness/fetch/{id}
//   POST   /tokenreadiness/insert   -> body: { tenantId, tokenId, serviceId, documentName, isRequired, isVerified, verifiedByUserId, remarks }
//   POST   /tokenreadiness/insertmany
//   PUT    /tokenreadiness/update/{id}
//   DELETE /tokenreadiness/delete/{id}
//
// NOTE: Response also includes helper fields 'readinessStatus' ("VERIFIED"/"PENDING")
//       and 'guidanceText' computed by TokenReadinessCheck.java.
//
// CROSS-DEVELOPER LINKS:
//   - tokenId comes from Dev 3's tokens (/tokens/fetch). Seed token id=4 (GEN-004) is HOLD_DOCS!
//   - serviceId comes from serviceApi (Dev 2).
//   - verifiedByUserId comes from Dev 1's logged-in user (getUser().id).
// =============================================================================

export const readinessApi = {
  // Add your axios calls using httpClient here
};
