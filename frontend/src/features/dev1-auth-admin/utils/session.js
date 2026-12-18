// =============================================================================
// DEVELOPER 1 - SIMPLE USER SESSION HELPER (localStorage)
// NOTE: No JWT / Spring Security in this project.
// SHARED WITH ALL DEVELOPERS:
//   import { getUser } from "../../dev1-auth-admin/utils/session.js";
//   const user = getUser(); // { id, tenantId, branchId, fullName, email, role, isActive }
// =============================================================================

const STORAGE_KEY = "qw_user";

export function saveUser(user) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
}

export function getUser() {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function logout() {
  localStorage.removeItem(STORAGE_KEY);
}
