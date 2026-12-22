# API documentation

Base URL: `http://localhost:8080/api`. All endpoints need the header `Authorization: Bearer <token>` except login, register, `GET /reports/shared/{token}` and `/actuator/health`.
A ready-made Postman collection is in `FactoryIQ.postman_collection.json` (run **Login** first, it stores the token).

## Response format

```json
{ "success": true, "message": "OK", "data": { }, "timestamp": "2026-12-22T10:00:00" }
```

Lists return `data = { content: [...], page, size, totalElements, totalPages }`.
Errors use the same envelope with `success:false`. Status codes: **400** validation (field errors are in `data`), **401** not signed in, **403** role/customer not allowed, **404** not found (also used when a customer asks for another customer's row), **409** conflict (e.g. a foreign key still points at the row), **413** file too large.

## Authentication

| Method | Path | Notes |
|---|---|---|
| POST | `/auth/login` | `{username, password}` (username or email) → `{token, user, modules}` |
| POST | `/auth/register` | `{fullName, username, email, password, customerCode}`; creates a customer-side user for that customer |
| GET | `/auth/me` | current user + modules the role may open |

The token is a JWT (HS256, 12 h). The server re-reads the user from the database on every request, so disabling a user takes effect immediately.

## Generic CRUD resources

These all behave the same way: `GET /{resource}`, `GET /{resource}/{id}`, `POST /{resource}`, `PUT /{resource}/{id}` (partial update, send only changed fields), `DELETE /{resource}/{id}`.

**List parameters:** `page` (0-based), `size` (max 1000), `sort=field,asc|desc`, `q` (text search over the text columns), and **any field name** as an exact filter, e.g. `/ncr?status=OPEN,IN_PROGRESS&severity=CRITICAL` (comma = OR).

Resources by module:

| Module | Resources |
|---|---|
| Projects | `programs`, `projects`, `milestones`, `work-orders`, `operations`, `stage-gates`, `boms`, `bom-items`, `ecos`, `test-results`, `status-history` |
| Production | `production-records`, `production-lines` (internal only), `inspections`, `site-transfers`, `sites` |
| Quality | `ncr`, `capa`, `eight-d`, `certifications`, `audits`, `audit-findings`, `calibrations`, `spc-measurements` |
| Supply | `suppliers`, `purchase-orders`, `inventory`, `shipments`, `shipment-events`, `forecasts` |
| After-sales | `rma`, `repairs`, `warranty`, `spare-parts`, `spare-part-orders`, `eol-notices` |
| Collaboration | `documents`, `revisions`, `communications`, `comm-messages`, `approvals`, `knowledge`, `attachments` |
| Admin | `users`, `roles`, `customers` (internal only), `saved-views`, `notifications` |

Field names are the camelCase versions of the columns in `DATABASE_DESIGN.md` (e.g. column `customer_id` → `customerId`).

**Access rules**
* Which modules a role may open is fixed in `RoleAccess.java`. `GET /auth/me` returns the list.
* Customer-side (external) users only see rows with their own `customerId`, and may only write to a small set of resources (RMA requests, warranty claims, spare-part orders, threads/messages, document and attachment uploads, forecasts, approval decisions, saved views and notification read-state). Status fields are controlled by the server (e.g. an RMA created by a customer always starts as `REQUESTED`).
* Approving things is not allowed for customers except through `POST /approvals/{id}/decide` on approvals assigned to their role.

## Workflow and special endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/rma/{id}/advance` | move RMA forward: REQUESTED → APPROVED → IN_TRANSIT → RECEIVED → IN_REPAIR → TESTING → SHIPPED_BACK → CLOSED (a repair case is created at IN_REPAIR) |
| POST | `/repairs/{id}/request-quote` | creates a quote approval for the customer |
| POST | `/approvals/{id}/decide` | `{decision: APPROVED\|REJECTED, note}`; also updates the document / stage gate / ECO / repair quote it refers to |
| POST | `/documents/upload` | multipart: `file`, `title`, `category`, optional `projectId`, `customerId`, `viewerType` |
| POST | `/documents/{id}/new-version` | multipart: `file`, `changeSummary`; keeps history in `revisions` and notifies |
| POST | `/documents/{id}/request-approval`, `/documents/{id}/baseline` | approval / baseline workflow |
| GET | `/documents/{id}/download` | original file |
| GET | `/documents/bundle?scope=PROJECT_EVIDENCE\|AUDIT\|RELEASE&projectId=` | ZIP with files and `manifest.csv` |
| POST | `/attachments/upload` | multipart: `file`, `ownerType`, `ownerId` |
| GET | `/attachments/{id}/download` | |

## Dashboards and analytics (read-only)

| Path | Returns |
|---|---|
| `GET /dashboard` | KPI cards, health/status breakdowns, output vs plan, defect Pareto, recent activity |
| `GET /production/overview?siteId=` | per-site and per-line output, yield, rework, capacity, Pareto, inspections, transfers (line detail only for internal users) |
| `GET /quality/overview` | NCR / CAPA / audit KPIs, expiring certifications |
| `GET /quality/spc/characteristics`, `GET /quality/spc?characteristic=` | SPC points, mean, UCL/LCL, Cp/Cpk, out-of-control points |
| `GET /supply/overview` | PO and stock KPIs, supplier scorecards, lead-time trend, forecast accuracy |
| `GET /aftersales/overview` | RMA pipeline, turnaround, warranty failure modes |
| `GET /analytics/executive`, `GET /analytics/insights` | executive dashboard; rule-based risk flags (not machine learning) |
| `GET /search?q=` | projects, documents, issues, parts (min. 2 characters) |

## Reports and CSV

| Method | Path | Purpose |
|---|---|---|
| GET | `/reports/resources` | resources that can be reported/exported |
| GET | `/reports/data?resource=&q=&status=` | JSON rows (same access rules as the list) |
| GET | `/reports/export?resource=` | UTF-8 CSV download (opens in Excel) |
| POST | `/reports/import` | multipart CSV import (internal users) |
| GET/POST/DELETE | `/reports/saved`, `/reports/saved/{id}` | saved reports |
| POST | `/reports/saved/{id}/share` | creates a public read-only link token |
| PUT | `/reports/saved/{id}/schedule?type=NONE\|DAILY\|WEEKLY` | scheduled CSV export (written to `exports/` at 02:00) |
| GET | `/reports/saved/{id}/run` | run a saved report |
| GET | `/reports/shared/{token}` | **public**, no login |

## Notifications, integrations

| Method | Path | Purpose |
|---|---|---|
| GET | `/notifications?unread=true&kind=` | list (own / own customer) |
| GET | `/notifications/unread-count` | `{count}` |
| PUT | `/notifications/{id}/read?read=true` | mark read / unread |
| POST | `/notifications/read-all`, `/notifications/scan` | mark all read; run the risk scan (also runs every 6 h) |
| GET | `/integrations` | ERP / MES / PLM / QMS / WMS adapter status. **All are `LOCAL_CSV` demo adapters, `connected=false`.** |
| POST | `/integrations/import` | multipart: `system`, `resource`, `file` (CSV) |
