# Backend Testing Guide (Test Backend First!)

Open Swagger UI after starting Spring Boot (`cd backend && mvn spring-boot:run`):
**`http://localhost:8082/swagger-ui.html`**

---

## 0. Database Setup
Run once (re-running `schema.sql` resets all 16 tables back to the seed data):
```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

Quick ID reference from `schema.sql`:
- **Tenants:** `1` = `CITY-HOSP`, `2` = `APEX-CLINIC`
- **Branches:** `1` = `CITY-MAIN` (Tenant 1), `2` = `CITY-INDI` (Tenant 1), `3` = `APEX-KORA` (Tenant 2)
- **Users (password `Pass@123`):** `1` = `admin@citycare.org` (`ORG_ADMIN`), `2` = `priya@citycare.org` (`STAFF`)
- **Services (Branch 1):** `1` = `GEN`, `2` = `LAB`, `3` = `PHARM`, `4` = `CARD`, `5` = `DENT` (safe for DELETE test)
- **Counters (Branch 1):** `1` = `C-01` (busy with Token 1), `2` = `C-02` (free!), `3` = `C-03` (`DRAINING`), `4` = `C-04` (`PAUSED`)
- **Customers:** `1..5` have active tokens; **`6` = Arjun Das (free for fresh bookings!)**
- **Tokens:**
  - `1` (`GEN-001`, PIN `1001`): `IN_SERVICE` at Counter `1`
  - `2` (`GEN-002`, PIN `2002`): `READY` (`SENIOR_CITIZEN`)
  - `3` (`GEN-003`, PIN `3003`): `BOOKED` (`ONLINE`) -> ready to test `/arrive` and `/recover`
  - `4` (`GEN-004`, PIN `4004`): `HOLD_DOCS` -> linked to readiness check `id=1`
  - `7` (`PHARM-001`, PIN `7007`): `COMPLETED` -> **no feedback yet** (ready for `POST /feedback/insert`)
  - `8` (`OFF-001`, PIN `8008`): `COMPLETED` -> already has feedback (`token_id` is UNIQUE)

---

## 1. Developer 1 APIs (`AuthController` & `TenantBranchController`)

1. **`GET /api/tenants`** -> Should return `CITY-HOSP` and `APEX-CLINIC`.
2. **`POST /api/auth/login`** (query params):
   - `email`: `admin@citycare.org`
   - `password`: `Pass@123`
   - Expected: `200 OK` with User JSON (no `passwordHash` or `staffPin` exposed).
3. **`POST /api/tenants`** (JSON body):
   ```json
   {
     "orgCode": "TEST-ORG",
     "name": "Test Organization",
     "vipEnabled": false,
     "maxActiveTokens": 1,
     "noShowGraceSeconds": 90,
     "priorityGraceSeconds": 180,
     "autoDispatchSeconds": 15
   }
   ```
4. **`POST /api/branches`** (replace `tenantId` if using new tenant):
   ```json
   {
     "tenantId": 1,
     "code": "CITY-SOUTH",
     "name": "CityCare South Branch",
     "address": "Jayanagar, Bengaluru",
     "latitude": 12.925,
     "longitude": 77.5938,
     "geofenceRadiusMeters": 150,
     "openTime": "09:00:00",
     "closeTime": "18:00:00",
     "cutoffMinutes": 30,
     "isActive": true
   }
   ```
5. **`GET /api/branches/1/qr`** -> Returns `{ "qrToken": "CITY-MAIN-..." }`.
6. **`POST /api/auth/forgot-password?email=priya@citycare.org`** -> Copy `resetToken`, then test **`POST /api/auth/reset-password?token=...&newPassword=NewPass@123`**.

---

## 2. Developer 2 APIs (`Service`, `Counter`, `ServiceEdge`, `TokenReadinessCheck`)

1. **`GET /service/fetchall`** -> Returns 6 seeded services.
2. **`POST /service/insert`**:
   ```json
   {
     "tenantId": 1,
     "branchId": 1,
     "serviceCode": "XRAY",
     "serviceName": "X-Ray Imaging",
     "description": "Digital chest and limb X-ray",
     "avgServiceMins": 8,
     "requiredDocs": "Doctor Prescription",
     "optionalDocs": null,
     "isActive": true
   }
   ```
3. **`DELETE /service/delete/5`** -> Safe delete test (`DENT` has 0 tokens). Avoid deleting `id=1` (`GEN`).
4. **`GET /counter/fetchall`** -> Returns 4 seeded counters.
5. **`POST /counter/insert`**:
   ```json
   {
     "tenantId": 1,
     "branchId": 1,
     "serviceId": 1,
     "counterCode": "C-05",
     "counterLabel": "OPD Desk 5",
     "assignedStaffId": 3,
     "status": "OPEN",
     "isWheelchairAccessible": true
   }
   ```
6. **`GET /serviceedge/fetchall`** -> Returns 5 seeded routing edges.
7. **`GET /tokenreadiness/fetchall`** -> Returns 3 readiness checks (check `readinessStatus` & `guidanceText`).

---

## 3. Developer 3 APIs (`TokenPublic`, `StaffDispatch`, `Queue`, CRUD)

1. **`GET /api/queue/branch/1/live?tenantId=1`** -> Returns live counts + `tokens` array.
2. **`POST /api/public/tokens/book`** (use free customer `6`):
   ```json
   {
     "tenantId": 1,
     "branchId": 1,
     "serviceId": 1,
     "customerId": 6,
     "serviceCode": "GEN",
     "source": "ONLINE"
   }
   ```
   Save the returned `id` (likely `9`), `tokenNumber` (likely `GEN-006`), and `recoveryPin`!
3. **`POST /api/public/tokens/{newId}/eta?tenantId=1`** -> Should return `predictedWaitMinutes` (`customersAhead * 10`).
4. **`POST /api/public/tokens/{newId}/arrive?tenantId=1`** -> Moves `BOOKED` -> `READY`.
5. **`POST /api/public/tokens/recover`**:
   ```json
   {
     "tenantId": 1,
     "branchId": 1,
     "tokenNumber": "GEN-003",
     "recoveryPin": "3003"
   }
   ```
6. **`POST /api/staff/counters/2/call-next?tenantId=1&branchId=1&serviceId=1`** -> Counter `2` is free! Calls highest-priority `READY` token (`GEN-002`, `SENIOR_CITIZEN`).
7. **`POST /api/staff/tokens/2/start?tenantId=1`** -> Moves `CALLED` -> `IN_SERVICE`.
8. **`POST /api/staff/tokens/2/complete?tenantId=1`** -> Moves `IN_SERVICE` -> `COMPLETED`.

*(Note: Calling `call-next` on counter `1` returns `409 Conflict` because Token `1` is already `IN_SERVICE` there.)*

---

## 4. Developer 4 APIs (`Customer`, `Notification`, `Feedback`, `Analytics`)

1. **`GET /customer/fetch`** -> Returns 6 seeded customers.
2. **`POST /customer/insert`** (accepts either `fullName`/`phone` or `customerName`/`phoneNumber`):
   ```json
   {
     "tenantId": 1,
     "fullName": "Neha Verma",
     "phone": "+919900112233",
     "email": "neha@example.com",
     "defaultPriorityTier": "REGULAR"
   }
   ```
3. **`GET /notification/fetch`** -> Returns 3 seeded notifications.
4. **`POST /feedback/insert`** (use Token `7`, since Token `8` already has feedback):
   ```json
   {
     "tenantId": 1,
     "branchId": 1,
     "tokenId": 7,
     "serviceId": 3,
     "counterId": 4,
     "customerId": 2,
     "rating": 5,
     "waitSatisfaction": 5,
     "comment": "Fast pharmacy checkout"
   }
   ```
5. **`GET /analytics/fetch`** -> Returns 5 seeded hourly/daily analytics rows.
