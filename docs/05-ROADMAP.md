# 05 · Implementation Roadmap

Strategy (confirmed): **Foundation first, then intelligence.** Each slice is a *vertical* cut —
backend + API + a working UI page + seed data — so the app is demoable at every step.

## Phase map

| Phase | Name | Output |
| --- | --- | --- |
| 1 | Architecture & Design | ✅ these docs (this deliverable) |
| 2 | Database | `schema.sql` + `seed.sql` + validated ER |
| 3 | Backend | Spring Boot API, module by module |
| 4 | Frontend | React SPA, page by page |
| 5 | Integration | Wire UI ↔ API per module (done within each slice) |
| 6 | Testing | Unit (services/engines) + integration (controllers) + manual E2E |
| 7 | Deployment | Local run guide, prod profile, packaging |

## Vertical slices (build order)

### Slice 0 — Project skeleton
- `backend/` Maven project (Java 21, Spring Boot 3.3, deps), `application-dev.yml` → local MySQL.
- `frontend/` Vite + React 19 + MUI theme (light/dark tokens) + Router + Axios + Query providers.
- `common/` scaffolding: `ApiResponse`, `PageResponse`, `GlobalExceptionHandler`, `BaseEntity`.
- **Done when:** backend boots, Swagger loads, frontend shows themed shell (Sidebar + Topbar).

### Slice 1 — Authentication & Users  _(Foundation)_
- `roles`, `users`, `user_roles`; JWT (access+refresh), BCrypt, `SecurityConfig`, `JwtAuthFilter`.
- Endpoints: register, login, refresh, forgot/reset, `/auth/me`.
- Frontend: Login / Register / Forgot-Password pages, `AuthContext`, `<ProtectedRoute>`, `<RoleGuard>`.
- **Done when:** you can log in with a seeded role and reach a guarded dashboard route.

### Slice 2 — Core master data  _(Foundation)_
- **Patients**, **Doctors**, **Departments** — full CRUD, DTO+mapper, validation, JPA Specifications
  for search/filter, `Pageable` paging/sorting.
- Frontend: three list pages using `<DataTable>` (search/sort/filter/paginate) + create/edit `<FormModal>`
  + profile drawers; department stats.
- **Done when:** all three modules are CRUD-complete end-to-end with role checks.

### Slice 3 — Live Dashboard  _(Foundation)_
- `/analytics/overview` KPIs (occupancy, today's patients, emergencies, available doctors, ICU free,
  resource usage) + recent activity.
- Frontend: `<DashboardPage>` — animated `<StatCard>` counters, Recharts, activity feed, skeletons.
- **Done when:** dashboard shows real seeded numbers with live charts.

### Slice 4 — Emergency Priority Engine  _(Intelligence)_
- `emergency_cases`, priority calculator, `PriorityQueue` + `Comparator`, `@Scheduled` recompute,
  Observer→notifications on CRITICAL.
- Frontend: `<EmergencyQueuePage>` — animated priority board, register+triage modal, assign/resolve.
- **Done when:** cases auto-order by computed priority and escalate with waiting time.

### Slice 5 — Smart Bed Allocation + Admissions/Transfers  _(Intelligence)_
- `beds`, `admissions`, `transfers`; `BedAllocationStrategy` (Strategy) + `Factory`;
  `POST /beds/allocate` returns the best bed; discharge/transfer flows update bed status.
- Frontend: `<BedsPage>` ward grid, allocate flow, admissions & transfer views.
- **Done when:** allocating a patient picks an appropriate vacant bed automatically.

### Slice 6 — Appointments
- Booking, reschedule, cancel, today's schedule, doctor calendar, doctor workload/queue.
- Frontend: `<AppointmentsPage>` calendar + booking modal; doctor queue on doctor profile.

### Slice 7 — Resources
- CRUD + consume/restock, low-stock threshold, `@Scheduled` low-stock scan → notifications.
- Frontend: `<ResourcesPage>` stock cards, low-stock alerts.

### Slice 8 — Analytics & Heat Maps
- Trends (TreeMap time series), department load heat map, waiting-time estimator, resource utilization.
- Frontend: `<AnalyticsPage>` charts + heat maps + range filters.

### Slice 9 — Notifications, Reports, Audit  _(cross-cutting finish)_
- Notifications inbox/unread; Reports (daily/weekly/monthly) + export **PDF/Excel/CSV** via
  `ReportExporter` Strategy+Factory; Audit log query UI (ADMIN).
- Frontend: `<NotificationsPage>`, `<ReportsPage>`, `<AuditLogsPage>`.

### Slice 10 — Hardening
- Testing pass (JUnit + Mockito for services/engines, `@SpringBootTest` slices for controllers),
  polish (Framer Motion transitions, Lottie empty/success states, skeletons), README + demo creds,
  prod profile.

## Testing approach (Phase 6, applied continuously)
- **Unit** — priority calculator, bed-allocation strategies, mappers, validators (pure logic).
- **Integration** — controller + security + repository against a test DB (H2 or MySQL test schema).
- **Manual E2E** — Swagger for API, the running SPA for flows, per slice's Definition of Done.

## Deployment (Phase 7 — local, no Docker)
- MySQL 8.0 local; `mvn -pl backend spring-boot:run` (or built jar `java -jar`).
- `npm run build` → served by `npm run preview` or any static host; dev via `npm run dev`.
- Externalized config via `application-dev.yml` / env vars; secrets not committed.

---

## Suggested first action after approval
Build **Slice 0 + Slice 1** together: bootable backend + themed frontend shell + working JWT auth
and a guarded dashboard route. That gives the first runnable, demoable milestone.
