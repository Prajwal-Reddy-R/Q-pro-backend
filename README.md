# QueueWise Pro — React + Spring Boot (No Security)

Cleanly integrated 4-developer project:
- **`backend/`** — All 4 developers' Spring Boot backend code merged and conflict-free (Java 21, Spring Boot 3.4.5, MySQL 8.0, Swagger UI). **No Spring Security, JWT, or BCrypt** added.
- **`frontend/`** — Simple, beginner-friendly **React + Vite + plain CSS** project.
  - **Developer 1:** Full working React code (`Landing`, `Login`, `Register Org`, `Reset Password`, `Admin Dashboard`, `Lobby QR Kiosk`).
  - **Developers 2, 3, and 4:** Isolated empty starter folders/files with cross-developer linking notes inside every file.

---

## Step 1: Test the Backend First (Port 8082)

1. Load the MySQL 8.0 database schema and seed data:
   ```bash
   mysql -u root -p < backend/src/main/resources/schema.sql
   ```
2. Update `spring.datasource.password` inside `backend/src/main/resources/application.properties` to match your local MySQL password.
3. Start Spring Boot:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
4. Open Swagger UI to test all 4 developers' endpoints:
   `http://localhost:8082/swagger-ui.html`
5. See **`BACKEND_TESTING_GUIDE.md`** for ready-to-paste JSON test bodies for every module!

---

## Step 2: Run the React Frontend (Port 5173)

Keep the backend running on port `8082`, then open a second terminal:
```bash
cd frontend
npm install
npm run dev
```
Open: `http://localhost:5173`

### Seeded Test Accounts (from `schema.sql`)
- **Admin (Tenant 1 `CITY-HOSP`):** `admin@citycare.org` / `Pass@123`
- **Staff (Tenant 1 `CITY-HOSP`):** `priya@citycare.org` / `Pass@123`
- **Admin (Tenant 2 `APEX-CLINIC`):** `admin@apexclinic.org` / `Pass@123`

---

## Team Collaboration Guides
- **`BACKEND_TESTING_GUIDE.md`** — Test all 4 developers' backend APIs in Swagger UI before building frontend.
- **`TEAM_LINKING_GUIDE.md`** — Folder ownership map, cross-developer linking notes, and Git branch rules.
