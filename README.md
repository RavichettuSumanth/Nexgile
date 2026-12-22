# Nexgile FactoryIQ – Manufacturing Excellence Portal

A web portal where a manufacturing company (internal staff) and its customers see programs, production, quality, supply chain, after-sales and documents in one place. Customers log in and only ever see **their own** data.

```
nexgile-factoryiq/
├── frontend/   React app (what you see in the browser)           → http://localhost:5173
├── backend/    Java Spring Boot REST API (the business rules)    → http://localhost:8080/api
├── database/   MySQL scripts: create DB, tables, demo data
└── docs/       API documentation, database design, Postman collection
```

## How the three parts fit together (read this first)

```
Browser (React)  --HTTP + JSON, JWT token-->  Spring Boot API  --JDBC-->  MySQL
   frontend/                                      backend/                 database/
```

1. **Database (MySQL)** stores everything in 49 tables. Only the backend talks to it. The password lives in an environment variable on the backend machine; it is never in the frontend.
2. **Backend (Spring Boot)** exposes URLs like `GET /api/ncr`. For every request it checks the login token, looks up the user's role and customer, and decides what to return. Rules like "a customer cannot see another customer's projects" live **here**, not in the browser.
3. **Frontend (React)** draws the pages and calls the API with `axios` (`frontend/src/services/api.js`). Hiding a menu item in the browser is only cosmetic; the backend enforces the real security.

**Backend code map** (`backend/src/main/java/com/nexgile/factoryiq`)
* `entity/` – one class per table. `repository/` – database access. `controller/` – the URLs. `service/` – logic (dashboards, SPC, notifications, reports). `security/` – JWT login and the role/module matrix (`RoleAccess.java`).
* Most tables share one generic CRUD engine (`CrudController`, `CrudService`) that gives paging, sorting, search, filters, validation, change history and customer scoping. Special workflows (RMA, approvals, documents, reports) have their own controllers.

**Frontend code map** (`frontend/src`)
* `pages/` – screens. `components/` – reusable pieces; `ResourcePage.jsx` is a config-driven table + form + filters used by most tabs. `config/resources.jsx` – the column/field definition of each table. `context/` – login and toast state. `layouts/MainLayout.jsx` – sidebar and top bar.

## Prerequisites

Java 21 or newer (JDK), Maven 3.9+, Node 20+, MySQL 8+. Check with `java -version`, `mvn -v`, `node -v`, `mysql --version`.

## Run it (Windows PowerShell)

> Tip: keep the project **outside OneDrive** (for example `C:\dev\nexgile-factoryiq`). OneDrive syncs thousands of `node_modules` / `target` files and makes everything slow.

**1. Create the database** (you will be asked for your MySQL root password)

```powershell
cd nexgile-factoryiq\database
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source create_database.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p factoryiq_db -e "source factoryiq_schema.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p factoryiq_db -e "source sample_data.sql"
```

(`factoryiq_schema.sql` drops and recreates the tables, so only run it on a database you are happy to reset.)
Alternatively let the backend load the SQL for you: set `$env:DB_INIT = "always"` in step 2 for the first start only.

**2. Start the backend**

```powershell
cd nexgile-factoryiq\backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
# optional: $env:DB_URL = "jdbc:mysql://localhost:3306/factoryiq_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
# optional (use a long random value in real use): $env:JWT_SECRET = "..."
mvn spring-boot:run
```

Check `http://localhost:8080/actuator/health` shows `UP`.

**3. Start the frontend** (new PowerShell window)

```powershell
cd nexgile-factoryiq\frontend
npm install
npm run dev
```

Open **http://localhost:5173**. The API address is in `frontend/.env` (`VITE_API_URL=http://localhost:8080/api`).

## Demo logins

Password for every demo user: `Password@123`

| Username | Who | What they see |
|---|---|---|
| `admin` | Administrator (internal) | everything, user management |
| `priya.account`, `rahul.planning`, `neha.mfg`, `arjun.qe`, `kiran.logistics`, `sana.service` | internal roles | all customers, per-role modules |
| `aero.customer`, `aero.engineer` | Aerotech customer | only Aerotech data |
| `medv.customer`, `medv.quality` | MedVita | only MedVita data |
| `auto.pm`, `auto.supply` | AutoDrive | only AutoDrive data |
| `volt.customer`, `nova.aftersales`, `orio.customer` | Voltria / NovaCom / Orion | only their own data |

Try this: log in as `aero.customer`, note the projects; log out and log in as `medv.customer` – a completely different set. Self-registration (`/register`) needs a customer code: `AERO`, `MEDV`, `AUTO`, `VOLT`, `NOVA`, `ORIO`.

## What is in the portal

| Module | Highlights |
|---|---|
| Dashboard | KPI cards and charts from live data, recent activity, quick actions |
| Programs & Projects | programs, projects, milestones with Gantt, work orders, stage gates, BOMs, ECO/ECR, test evidence, status history |
| Production | per-site output vs plan, yield, rework, Pareto, shift and line performance, inspections, capacity (line detail internal only), transfers |
| Quality & Compliance | NCR / CAPA / 8D, certifications with expiry, audits and findings, calibration, SPC control chart with Cp/Cpk |
| Supply Chain | suppliers & scorecards, POs, inventory, shipments with events, obsolescence, forecast accuracy |
| After-Sales | RMA workflow, repair status and quotes, warranty, spare parts, EOL / last-time-buy |
| Collaboration | documents (versions, approvals, baselines, ZIP bundles), project threads with attachments, approvals, knowledge base |
| Analytics & Reports | executive dashboard with configurable widgets, rule-based risk insights, report builder, CSV export, saved/scheduled/shared reports |
| Also | global search, notifications bell with auto-refresh, user management, saved table views, role-based menus |

## Tests

```powershell
cd nexgile-factoryiq\backend ; mvn test        # 30 API tests (auth, roles, customer isolation, workflows, CSV, ...)
cd nexgile-factoryiq\frontend ; npm test       # 8 UI tests (login validation, route protection, table states)
cd nexgile-factoryiq\frontend ; npm run build  # production build
```

The backend tests run the **real schema and seed SQL** on an in-memory H2 database in MySQL-compatibility mode, so no MySQL is needed to run them.

## What has and has not been verified (honest status)

Verified: backend 30/30 tests pass; frontend 8/8 tests pass; the production build succeeds; the backend was started on an in-memory database and the main endpoints answered correctly for a customer login (including 403 on admin-only URLs and CORS for `localhost:5173`).

**Not verified:**
* **MySQL itself.** The SQL scripts are tested only on H2 in MySQL mode. Standard MySQL 8 should accept them, but I could not run them against your MySQL (no password available). If a script errors, tell me the message.
* **The UI in a real browser.** No one has clicked through every screen; screens are covered only by the build and the small test suite. Expect some visual or small usability issues to fix.

## Known limitations (by design for this version)

* **Integrations are demo adapters.** ERP, MES, PLM, QMS and WMS have Java interfaces (`backend/.../integration`) and local CSV adapters only. Nothing is connected to a real system and the Settings page says so.
* **PDF export** is the browser's *Print → Save as PDF*. **"Excel" export** is a UTF-8 CSV that Excel opens.
* **CAD / Gerber / schematic viewers** are integration points (a placeholder panel with download); no 3D viewer is bundled.
* **"Predictive" insights** are transparent rules (overdue, below minimum stock, SPC out of control, trends), not machine learning.
* **Notifications** refresh by polling every 30 seconds; there is no email/SMS and no WebSocket yet.
* Uploaded files are stored on the backend's disk (`backend/uploads`), not in cloud storage. Scheduled exports go to `backend/exports`.
* The default JWT secret in `application.properties` is for demos; set `JWT_SECRET` for anything real.

## Troubleshooting

* **`Access denied for user`** – wrong `DB_USERNAME` / `DB_PASSWORD` environment variables (they only last for that PowerShell window).
* **`Communications link failure`** – MySQL service is not running (`Get-Service MySQL*`).
* **Login works but pages say "Network Error"** – backend not running, or `VITE_API_URL` is wrong; restart `npm run dev` after editing `.env`.
* **Port in use** – backend: `$env:SERVER_PORT = 8081` (and change `VITE_API_URL`); frontend: `npm run dev -- --port 5174` (then add that origin to `app.cors.origins`).
* **Lag while developing** – move the folder out of OneDrive.

More: `docs/API_DOCUMENTATION.md`, `docs/DATABASE_DESIGN.md`, `docs/FactoryIQ.postman_collection.json`.
