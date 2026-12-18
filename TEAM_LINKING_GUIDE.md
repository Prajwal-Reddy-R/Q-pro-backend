# Team Ownership & Cross-Developer Linking Guide

## 1. Frontend Folder Ownership (No Merge Conflicts!)

Each developer edits **only their own folder** under `frontend/src/features/`:

| Developer | Owned Folder | Frontend Routes | Status |
| :--- | :--- | :--- | :--- |
| **Dev 1** | `src/features/dev1-auth-admin/` | `/`, `/login`, `/register-org`, `/reset-password`, `/admin`, `/kiosk` | **Complete (working code)** |
| **Dev 2** | `src/features/dev2-services-counters/` | `/services`, `/counters`, `/service-routing`, `/readiness` | Empty starter structure |
| **Dev 3** | `src/features/dev3-queue-tokens/` | `/booking`, `/recover`, `/staff`, `/queue` | Empty starter structure |
| **Dev 4** | `src/features/dev4-analytics-feedback/` | `/customers`, `/notifications`, `/feedback`, `/analytics` | Empty starter structure |

Shared files (coordinate in team chat before editing):
- `frontend/vite.config.js` (keep trailing slashes on proxy prefixes!)
- `frontend/src/App.jsx` (already imports all 4 `routes.jsx` files)
- `frontend/src/shared/api/httpClient.js`
- `frontend/src/shared/components/Navbar.jsx`
- `frontend/src/styles/main.css`

---

## 2. How the 4 Modules Link Together

| From | To | How They Connect |
| :--- | :--- | :--- |
| **Dev 1 (`session.js`)** | Dev 2, 3, 4 | Import `getUser()` from `dev1-auth-admin/utils/session.js` to read `id`, `tenantId`, `branchId`, `role`. |
| **Dev 1 (`tenantBranchApi.js`)** | Dev 2, 3, 4 | Call `tenantBranchApi.getBranchesByTenant(tenantId)` to fill branch dropdowns. |
| **Dev 1 (`authApi.js`)** | Dev 2 (`CountersPage`) | Call `authApi.getUsersByTenant(tenantId)` to fill `assignedStaffId` dropdown. |
| **Dev 1 (`LandingPage` & `KioskQrPage`)** | Dev 3 (`BookingPage`) | Sends URL params: `/booking?org=<CODE>&tenantId=<ID>&branchId=<ID>&qr=<TOKEN>`. Read them using `useSearchParams()`. |
| **Dev 1 (`LoginPage`)** | Dev 3 (`StaffConsolePage`) | Currently redirects `STAFF` users to `/kiosk`. Once Dev 3 finishes `/staff`, change `navigate("/kiosk")` to `navigate("/staff")` in `LoginPage.jsx`. |
| **Dev 2 (`serviceApi.js` & `counterApi.js`)** | Dev 3 (`BookingPage` & `StaffConsolePage`) | Dev 3 fetches `/service/fetchall` (`id`, `serviceCode`, `serviceName`) and `/counter/fetchall` (`id`, `counterLabel`, `status`). |
| **Dev 3 (`tokens`)** | Dev 2 (`ReadinessPage`) | Readiness checks link to `tokenId` from `/tokens/fetch`. |
| **Dev 4 (`customerApi.js`)** | Dev 3 (`BookingPage`) | Booking requires a valid `customerId` (seed `id = 6` is free for fresh bookings). |
| **Dev 3 (`BookingPage` / `StaffConsolePage`)** | Dev 4 (`FeedbackPage`) | Optionally link completed tokens to `/feedback?tokenId=<ID>`. |
| **Dev 1 (`Navbar` & `PolicySummaryCard`)** | Dev 4 (`AnalyticsPage`) | Already linked to `/analytics`. |

---

## 3. Git Branch Rule (Zero Conflicts)

1. Push the base repo to `main` and create `develop`.
2. Each developer creates their own branch from `develop`:
   - `feature/dev2-services-ui`
   - `feature/dev3-queue-ui`
   - `feature/dev4-analytics-ui`
3. Only commit changes inside your own `src/features/devX-.../` folder (and matching backend classes if needed).
4. Merge order into `develop`: **Dev 2 -> Dev 4 -> Dev 3** (so services, counters, and customers exist first).
