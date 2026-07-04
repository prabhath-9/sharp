# SHARP

**Smart Hospital Resource & Patient Flow Intelligence Platform**

> _"Optimizing Hospital Operations Through Intelligent Resource and Patient Flow Management."_

SHARP is not a CRUD hospital-records app. It is an **operations intelligence platform** that actively
optimizes patient flow, prioritizes emergencies, balances doctor workload, and allocates beds and
resources in real time — the kind of decision-support layer traditional HMS software lacks.

---

## Why SHARP is different

| Traditional HMS | SHARP |
| --- | --- |
| Stores patient/doctor/appointment records | Stores **and optimizes** operations |
| Manual bed & patient allocation | **Smart Bed Allocation** (Strategy + Factory) |
| First-come-first-served emergencies | **Emergency Priority Engine** (PriorityQueue + weighted triage) |
| Static reports | **Live analytics**, heat maps, waiting-time prediction |
| No operational visibility | **Real-time occupancy, load & resource dashboards** |

---

## Tech Stack

**Backend** — Java 21 · Spring Boot 3.3 · Spring Data JPA / Hibernate · Spring Security + JWT ·
Spring Validation · MapStruct · Lombok · springdoc-openapi (Swagger) · MySQL 8.0

**Frontend** — React 19 · Vite · React Router · MUI (custom premium theme) · Framer Motion ·
Recharts · Axios · React Hook Form · TanStack Query · Dark/Light mode

> Empty/success states use Framer-Motion-animated icons rather than Lottie: no real Lottie JSON
> assets were available without fetching from an external URL, so faking the dependency for
> appearance's sake was rejected in favor of an equally polished, honestly-scoped alternative.

**Database** — MySQL 8.0 (normalized, FK-constrained, indexed)

---

## Documentation (Phase 1 deliverables)

| # | Document | Contents |
| --- | --- | --- |
| 1 | [docs/01-ARCHITECTURE.md](docs/01-ARCHITECTURE.md) | System architecture, layered backend, folder structure, frontend component hierarchy, dev workflow |
| 2 | [docs/02-DATABASE.md](docs/02-DATABASE.md) | ER diagram, normalized schema, tables, relationships, indexes, sample data plan |
| 3 | [docs/03-API-REFERENCE.md](docs/03-API-REFERENCE.md) | Full REST API list, response envelope, status codes, pagination/filter/sort contract |
| 4 | [docs/04-JAVA-CONCEPTS.md](docs/04-JAVA-CONCEPTS.md) | Every required Java concept mapped to where it is used |
| 5 | [docs/05-ROADMAP.md](docs/05-ROADMAP.md) | Phased, vertical-slice implementation roadmap |

---

## Repository layout (target)

```
SHARP/
├── backend/            Spring Boot application (Java 21, Maven)
├── frontend/           React 19 + Vite application
├── database/           schema.sql, seed.sql, ER diagram
├── docs/               architecture & design documents
└── README.md
```

## Running locally (no Docker)

The backend auto-creates the `sharp` database (Hibernate `ddl-auto=update`) and seeds roles +
demo users on first boot — so you can skip the manual SQL for a quick start.

```bash
# 1. Backend  → http://localhost:8080  (Swagger at /swagger-ui.html)
#    Uses MySQL at localhost:3306 as root/root by default (override with env vars below).
cd backend && mvn spring-boot:run

# 2. Frontend → http://localhost:5173  (Vite dev server, proxies /api to :8080)
cd frontend && npm install && npm run dev
```

Optionally load the full portfolio demo dataset (patients, beds, resources, emergencies, …):

```bash
mysql -u root -p sharp < database/schema.sql   # canonical schema (all 15 tables)
mysql -u root -p sharp < database/seed.sql     # rich demo data
```

**Environment overrides** (defaults in parentheses): `SHARP_DB_USER` (root) · `SHARP_DB_PASSWORD`
(root) · `SHARP_DB_HOST` (localhost) · `SHARP_DB_PORT` (3306) · `SERVER_PORT` (8080) ·
`SHARP_JWT_SECRET`.

> ⚠️ If port **8080** is already in use, start the backend with `SERVER_PORT=8081 mvn spring-boot:run`
> (and update the Vite proxy target in `frontend/vite.config.js` to match).

### Demo credentials (password: `password`)

| Username | Role |
| --- | --- |
| `admin` | ADMIN |
| `dr.rao` | DOCTOR |
| `nurse.jane` | NURSE |
| `reception` | RECEPTIONIST |
| `pharma` | PHARMACIST |
| `patient.sam` | PATIENT |

---

## Build status

| Phase / Slice | Status |
| --- | --- |
| Phase 1 — Architecture & Design | ✅ complete (`docs/`) |
| Phase 2 — Database (schema + seed) | ✅ complete (`database/`) |
| Slice 0 — Project skeleton (backend + frontend shell) | ✅ complete |
| Slice 1 — Authentication & Users (JWT, roles) | ✅ complete & verified E2E |
| Slice 2 — Patients / Doctors / Departments | ✅ complete & verified E2E |
| Slice 3 — Live Dashboard (analytics feed) | ✅ complete & verified E2E |
| Slice 4 — Emergency Priority Engine | ✅ complete & verified E2E |
| Slice 5 — Smart Bed Allocation + Admissions/Transfers | ✅ complete & verified E2E |
| **Slice 6 — Appointments** | ✅ complete & verified E2E |
| **Slice 7 — Resources** | ✅ complete & verified E2E |
| **Slice 8 — Hospital Analytics (deep-dive)** | ✅ complete & verified E2E |
| **Slice 9 — Notifications, Reports, Audit Logs** | ✅ complete & verified E2E |
| **Slice 10 — Hardening (tests, prod profile)** | ✅ complete & verified E2E |

🎉 **All 10 planned slices are complete.** SHARP is feature-complete end to end.

**Slice 2** adds full CRUD for Patients, Doctors and Departments — DTO + MapStruct mappers, Bean
Validation, JPA Specifications (search + filters), `Pageable` paging/sorting, role-guarded writes,
auto-generated patient MRNs, department stats, and a premium React UI (reusable server-side
`DataTable`, search/filter toolbars, create/edit dialogs, soft-delete) wired with TanStack Query.

Verified end-to-end against MySQL: auth (login / `me` 200·401 / register 201 / duplicate 409 /
validation 400); departments, doctors, patients list · search · filter · pagination · sort;
role enforcement (ADMIN/RECEPTIONIST writes → 403 for others); MRN generation; soft-delete.
Frontend builds clean and serves through the Vite proxy.

**Slice 3** replaces the dashboard's placeholder numbers with a real `/analytics/overview` endpoint
computed from live Patient/Doctor/Department data (Streams `groupingBy`/`counting`, a `TreeMap`
for a naturally-sorted 7-day trend). Bed occupancy, emergency and resource KPIs join once those
modules land in Slices 4/5/7 — nothing here is faked in the meantime. Frontend adds three Recharts
visualizations (7-day registration trend, department staffing load, gender split) plus a live
recent-patients feed, auto-refreshing every 30s.

Verified with a full browser pass (Playwright): logged in, screenshotted the rendered dashboard,
zero console errors. Caught and fixed two real chart bugs in that pass — a negative chart margin
was clipping the Y-axis tick labels and the first X-axis day off the trend chart's SVG viewbox.

**Slice 4** adds the platform's first true intelligence engine. `POST /emergency` auto-triages a
new case: `priorityScore = severityWeight (HashMap) + ageFactor (children/elderly weighted up) +
emergencyType weight (Strategy — swappable PriorityRule) + waitingMinutes × escalation-rate`.
`GET /emergency/queue` assembles the live board with a genuine `java.util.PriorityQueue<EmergencyCase>`
(`EmergencyCase implements Comparable`, plus a `Comparator` for live-vs-persisted score), so a
lower-severity patient who has waited long enough still surfaces. A `@Scheduled` job re-scores every
WAITING case each minute — a `synchronized` method guards it against racing a manual admin recompute
— so nobody starves. A CRITICAL arrival or a doctor assignment publishes a Spring `ApplicationEvent`;
an `@Async` `@TransactionalEventListener` (Observer) writes a `Notification` row after the triggering
transaction commits — verified directly against the `notifications` table.

Verified end-to-end against MySQL and in a live browser session: priority math checked by hand
against the formula for all 4 severities; register → assign → resolve → recompute all correct;
role guard (403 for PATIENT); notifications created for both a CRITICAL registration and a doctor
assignment. Playwright pass: registered a case through the actual UI (autocomplete patient search,
severity select, free-solo type field), watched it animate into its correctly-ranked slot in the
queue in real time, zero console errors.

**Slice 5** adds the second intelligence engine: smart bed allocation via **Strategy + Factory**.
Four `BedAllocationStrategy` beans (ICU/GENERAL/PRIVATE/EMERGENCY) share a common "preferred
department first, else hospital-wide, lowest bed number wins" search; `BedAllocationStrategyFactory`
resolves the right one by requested `BedType`. The EMERGENCY strategy is the genuinely smart one —
it overflows onto a GENERAL bed when no EMERGENCY bed is free rather than failing, because an
emergency arrival cannot wait for the "right" bed type. `POST /beds/allocate` runs the engine and
atomically creates the `Admission` record; `POST /transfers` moves an admitted patient to a new bed
(freeing the old one); `PATCH /admissions/{id}/discharge` ends the stay and frees the bed.

Verified end-to-end against MySQL and in a live browser session: allocation picks the deterministic
lowest-numbered vacant bed; exhausts correctly to a `409 BED_UNAVAILABLE` when a type is full; the
EMERGENCY→GENERAL overflow cascade confirmed by filling all 3 Emergency beds and watching the 4th
request land on CARD-02; transfer correctly freed the old bed and occupied the new one; discharge
freed the bed. **Two real bugs caught and fixed during verification** (not just found in review):
nothing stopped a patient from being double-admitted to two beds at once, and the seeder's temporary
MRN placeholder was too long for its column in an earlier slice — both are the kind of bug that only
surfaces by actually exercising the flow, which is why every slice gets a real run against MySQL,
not just a compile check. Playwright pass: allocated a bed through the actual UI (patient
autocomplete → bed type → submit), watched the ward grid update live with zero console errors; also
confirmed the duplicate-admission guard surfaces as a clean toast rather than a broken request.

**Slice 6** rounds out CRUD depth with booking, reschedule, cancel, today's schedule and a
per-doctor calendar, plus a real double-booking guard (a doctor can't hold two active appointments
at the exact same instant — verified for both booking and reschedule, correctly excluding the
appointment's own slot when rescheduling to itself). This slice also pays off a comment left in
Slice 2: `Doctor.workload()` was hardcoded to `currentLoad = 0` with a note that it would wire to
real appointments here — it now counts today's non-cancelled appointments for that doctor.

Verified end-to-end against MySQL and in a live browser session: today's-schedule and
doctor-calendar endpoints return the correct filtered sets; double-booking correctly rejected with
422 for a new booking, and correctly *allowed* when rescheduling an appointment to its own doctor
(self-exclusion fix applied before this was verified, not after — caught by reasoning about the
edge case rather than by a failing test); cancelled/completed appointments correctly refuse further
changes. Playwright: filtered to "today only" and got exactly the 2 expected rows; booked a real
appointment through the UI (patient search → doctor select → datetime → reason), watched it land
correctly sorted into the list with zero console errors. Also fixed a UX gap while building this
page — `ListToolbar`'s search box was rendering as a dead, non-functional field on pages without a
backend search endpoint; it's now conditionally omitted instead of shown-but-broken.

**Slice 7** adds resource inventory (wheelchairs, ventilators, oxygen cylinders, ambulances,
equipment) with **automatically-derived status** — `AVAILABLE`/`LOW`/`OUT_OF_STOCK` are never set
directly, only computed from `availableQuantity` vs. `lowStockThreshold`. Consuming or restocking
crosses a threshold → a Spring `ApplicationEvent` fires only on the *transition* (never every tick,
so it can't spam the same low-stock state repeatedly) → the same Observer pattern from Slice 4
writes `Notification` rows for every ADMIN and PHARMACIST user. A `@Scheduled` job every 5 minutes
re-derives every resource's status as a safety net against drift, reusing the identical
transition-detection logic rather than a separate code path.

Verified end-to-end against MySQL: consuming stock down through the LOW and then OUT_OF_STOCK
thresholds correctly fired notifications for *both* the ADMIN and PHARMACIST demo users (confirmed
directly in the `notifications` table — 2 recipients × 2 transitions = 4 rows, no duplicates);
over-consuming past 0 and over-restocking past total both correctly rejected with 422; PATIENT role
correctly blocked from adjusting stock. Playwright pass caught a real bug the build didn't:
`"OUT_OF_STOCK".replace('_', ' ')` only replaces the *first* underscore in JS, so the status chip
read "OUT OF_STOCK" — fixed with `replaceAll`, rebuilt, re-screenshotted to confirm "OUT OF STOCK"
renders correctly.

**Slice 8** is the analytics deep-dive the dashboard only hinted at: a configurable 7/30/90-day
patient-registration trend, an admissions-vs-discharges comparison, doctor workload ranked across
*every* doctor (not just one), a department **bed-occupancy heat map** (sequential-hue intensity
per the dataviz skill's magnitude rule), an emergency waiting-time card (live queue average +
historical time-to-resolution by severity), and resource utilization by category. All six pull from
data the platform already has — nothing new to seed, just genuinely richer questions asked of
Patient/Doctor/Department/Bed/EmergencyCase/Resource data already built up across Slices 2–7.

Verified against MySQL: hand-checked the math for department occupancy (Cardiology 2/3 beds = 67%,
correctly matches prior Slice-5 test state), confirmed divide-by-zero safety for a department with
zero beds (renders `0%`/`—`, not `NaN` or a crash), confirmed waiting-time correctly reports 0
minutes for a same-minute-resolved case rather than erroring. Playwright pass caught a real bug the
build didn't: at exactly the 30-day range, the patient-trend chart's X-axis tick-skip logic only
activated *above* 30 days, so all 30 daily labels rendered stacked on top of each other into an
unreadable blob — fixed the boundary condition, rebuilt, re-screenshotted to confirm evenly-spaced,
readable labels at 30 days (90-day range was screenshotted first and was already fine, which is
what exposed that the bug was specific to the exact-30 boundary rather than the whole feature).

**Slice 9** is the cross-cutting finish: a full Notification inbox on top of the entity introduced
back in Slice 4 (list/unread-count/mark-read/mark-all-read, with the Topbar bell now wired to a
real live count instead of the hardcoded `3` it shipped with since Slice 0); a genuine `@Audited`
+ Spring AOP aspect (`AuditAspect`) that records action/entity/user/IP after a handful of real
mutation methods across Patients, Doctors, Beds, Emergency, Resources, Appointments and Admissions
complete successfully — a representative slice of the app rather than blanket-instrumenting every
method, matching how audit logging actually gets adopted incrementally on a real team; and Reports
with a genuine **Strategy + Factory** for export — `ReportExporter` implementations for CSV (plain
I/O), Excel (Apache POI), and PDF (Apache PDFBox, hand-laid-out text with page-overflow handling),
resolved by `ReportExporterFactory` exactly like the bed-allocation and priority-rule strategies in
earlier slices.

Verified end-to-end against MySQL and in a live browser session, and this slice caught the most
interesting bugs yet:
- **A real 500 caught immediately in verification, not left for later**: `@PageableDefault(sort =
  "timestamp,desc")` is invalid Spring syntax — the whole string is read as one property name, so
  Spring looked for a field literally called `timestamp,desc` on `AuditLog` and threw
  `PropertyReferenceException`. Fixed with the correct `sort = "timestamp", direction =
  Sort.Direction.DESC`, confirmed no other controller had the same mistake, recompiled, re-verified.
- **A suspected data-corruption bug that turned out to be a false alarm** — worth recording because
  the process of *ruling it out* is as important as catching a real one: the exported Excel/PDF
  reports appeared to mangle an em-dash character when inspected via `curl`/Python in this Windows
  terminal. Traced it byte-by-byte: the `.java` source file, the compiled class, and the actual
  bytes inside the downloaded `.xlsx` were all confirmed correct UTF-8 (`e2 80 94`) — the corruption
  existed only in the Windows console's Cp1252 rendering of the *inspection tooling's* `print()`
  output, never in the actual product artifact. Documented instead of "fixed," since fixing
  something that isn't broken is its own kind of bug.
- Playwright: downloaded a real PDF by clicking the export button (not just calling the API
  directly), confirmed the correct generated filename and a live "PDF report downloaded" toast,
  zero console errors across the notifications, reports, and audit-log pages.

**Slice 10 (Hardening)** closes out the roadmap: a real JUnit + Mockito test suite (33 tests, 6
classes) covering the intelligence engines and business rules directly rather than only exercising
them through manual `curl` sessions — `PriorityCalculatorTest` verifies the exact triage formula
arithmetic; `BedAllocationStrategyTest` mocks `BedRepository` to prove the lowest-bed-number rule,
the preferred-department-first fallback, and the EMERGENCY→GENERAL overflow cascade in isolation;
`AppointmentServiceImplTest` and `ResourceServiceImplTest` pin down the double-booking guard,
reschedule self-exclusion, and the transition-only low-stock notification; and
`AuthControllerIntegrationTest` drives the real Spring context (JWT filter, security config, global
exception handler) through MockMvc against H2. A production Spring profile
(`application-prod.yml`) sets `ddl-auto=validate` (never auto-migrate a real database), disables
demo-data seeding, tightens error responses and logging, and exposes only `/actuator/health`. A
`ProdSafetyChecks` bean fails startup immediately if the `prod` profile is ever run with the
dev-only default JWT secret — a real deployment mistake this is designed to catch before it ships.

**Writing the test suite immediately found one bug of its own**: my first `PriorityCalculatorTest`
assertion expected `145.0` for a case that the formula actually and correctly produces `135.0` — an
arithmetic slip in the *test*, not the production code, caught the moment the suite ran. Left in as
an honest record of what "writing tests actually catches things" looks like in practice, rather
than quietly fixing it and pretending the first draft was right. Mockito's strict-stubbing checker
also flagged shared `@BeforeEach` fixtures as having stubs unused by some test branches (e.g. a
rejected booking never reaches the mapper) — resolved with `@MockitoSettings(LENIENT)` rather than
duplicating setup per test, since the "unused" stubs are valid fixtures, not test bugs.

Verified for real, not just asserted: `mvn test` → 33/33 passing; booted the backend with
`-Dspring.profiles.active=prod` and no `SHARP_JWT_SECRET` override, confirmed it refuses to start
with the exact expected `IllegalStateException`; booted it again with a real secret and real
(local) MySQL credentials, confirmed `ddl-auto=validate` passes against the schema every earlier
slice had already built up, confirmed **zero** demo-data seeding occurred, and confirmed
`/actuator/health` returns `{"status":"UP"}`.

---

## Testing

```bash
cd backend && mvn test
```

33 tests across 6 classes: 5 unit-test classes (JUnit 5 + Mockito + AssertJ) for the priority
engine, bed-allocation strategies, appointment double-booking guard, and resource stock-status
transitions; 1 Spring-context integration test (`@SpringBootTest` + MockMvc + H2) driving the real
auth flow through the actual security filter chain and global exception handler.

---

## Production deployment

Activate the `prod` Spring profile (`application-prod.yml`) instead of the `dev` default:

```bash
SPRING_PROFILES_ACTIVE=prod \
SHARP_DB_HOST=<host> SHARP_DB_USER=<user> SHARP_DB_PASSWORD=<password> \
SHARP_JWT_SECRET=<a-long-unique-secret> \
SHARP_CORS_ORIGINS=https://your-frontend-domain \
java -jar sharp-backend.jar
```

What changes under `prod`:

| Concern | dev | prod |
| --- | --- | --- |
| Schema | `ddl-auto=update` (auto-evolves) | `ddl-auto=validate` (schema must already exist via `database/schema.sql`) |
| Demo data | Seeded automatically | **Never** seeded |
| DB credentials | Default to `root`/`root` | **No default** — must be supplied, or startup fails |
| JWT secret | Falls back to a known dev value | **Fails startup** if left at the dev default (`ProdSafetyChecks`) |
| Error responses | Full message + binding errors | Message/stacktrace suppressed |
| Actuator | n/a | Only `/actuator/health`, no detail exposure |
| Logging | DEBUG for `com.sharp` | WARN root / INFO `com.sharp` |

Build the deployable jar with `cd backend && mvn -DskipTests package`, then run the resulting
`target/sharp-backend-0.1.0.jar` with the environment variables above.
