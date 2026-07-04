# 01 · Software Architecture

## 1. System overview

SHARP is a two-tier client/server system: a **React SPA** talking over HTTPS/JSON to a **Spring Boot
REST API**, backed by **MySQL**. The backend follows a strict **layered (Controller → Service →
Repository) architecture** with DTO boundaries, and hosts the *intelligence* engines (Emergency
Priority, Bed Allocation, Analytics) as domain services.

```mermaid
flowchart LR
    subgraph Client["React 19 SPA (Vite + MUI)"]
        UI[Pages & Components]
        RQ[TanStack Query cache]
        AX[Axios + JWT interceptor]
    end

    subgraph Server["Spring Boot 3.3 REST API"]
        SEC[JWT Security Filter]
        CTL[Controllers]
        SVC[Services + Intelligence Engines]
        REPO[Spring Data JPA Repositories]
        EV[Async Events / Scheduler]
    end

    DB[(MySQL 8.0)]

    UI --> RQ --> AX -->|/api/v1/**| SEC --> CTL --> SVC --> REPO --> DB
    SVC --> EV
    EV -->|notifications, priority recompute| SVC
```

### Cross-cutting concerns
- **Security** — stateless JWT auth, BCrypt password hashing, role-based method security, CORS config.
- **Validation** — Jakarta Bean Validation on every request DTO.
- **Error handling** — one `@RestControllerAdvice` global handler → consistent `ApiResponse` envelope.
- **Auditing** — `@CreatedDate`/`@LastModifiedDate` on entities + an AOP/event audit log of every mutation.
- **Async & scheduled** — `@Async` notifications/audit, `@Scheduled` priority recompute & low-stock scans.
- **API docs** — springdoc-openapi → live Swagger UI.

---

## 2. Backend architecture (layered + package-by-feature)

```
Request
  │
  ▼
┌──────────────┐   validation, HTTP mapping, no business logic
│  Controller  │   returns ApiResponse<DTO>
└──────┬───────┘
       ▼
┌──────────────┐   business rules, transactions, orchestration,
│   Service    │   intelligence engines, event publishing
└──────┬───────┘
       ▼
┌──────────────┐   Spring Data JPA, derived queries, @Query,
│  Repository  │   Specifications for dynamic filtering
└──────┬───────┘
       ▼
   ┌────────┐
   │ MySQL  │
   └────────┘

Mapper (MapStruct)  ↔  converts Entity ⇄ DTO at the service boundary
```

**Rules**
- Controllers never touch entities or repositories directly.
- Entities never leave the service layer — only DTOs cross the wire.
- Every write path is `@Transactional` in the service.
- Dynamic search/filter uses **JPA Specifications**; paging/sorting via `Pageable`.

### Backend package structure

```
backend/
├── pom.xml
├── src/main/resources/
│   ├── application.yml            # default profile
│   ├── application-dev.yml        # local MySQL datasource
│   └── db/                        # (optional) Flyway migrations later
└── src/main/java/com/sharp/
    ├── SharpApplication.java
    │
    ├── common/                    # cross-cutting, no business domain
    │   ├── response/              # ApiResponse<T>, PageResponse<T>, ApiError
    │   ├── exception/             # GlobalExceptionHandler, ResourceNotFoundException,
    │   │                          #   BusinessRuleException, ErrorCode enum
    │   ├── security/              # JwtService, JwtAuthFilter, SecurityConfig,
    │   │                          #   CustomUserDetailsService, @CurrentUser
    │   ├── audit/                 # AuditLog entity, AuditAspect, @Auditable
    │   ├── event/                 # domain events + async listeners (Observer)
    │   └── util/                  # PriorityCalculator, date/paging helpers
    │
    ├── config/                    # OpenApiConfig, CorsConfig, JpaAuditingConfig,
    │                              #   AsyncConfig (ExecutorService), SchedulingConfig
    │
    └── modules/                   # package-by-feature; each self-contained
        ├── auth/                  # controller, service, dto (login/register/reset)
        ├── user/                  # User, Role entities; UserRepository; UserService
        ├── patient/
        ├── doctor/
        ├── department/
        ├── bed/                   # + allocation/ (Strategy + Factory)
        ├── resource/
        ├── appointment/
        ├── admission/
        ├── transfer/
        ├── emergency/             # + engine/ (PriorityQueue, Comparator, scheduler)
        ├── medicalrecord/
        ├── notification/
        ├── analytics/
        ├── report/                # + export/ (PDF/Excel/CSV Strategy)
        └── audit/                 # read/query side of audit logs

    each module/ typically contains:
        Xxx.java                   (entity)          XxxRepository.java
        dto/XxxRequest.java        dto/XxxResponse.java
        XxxMapper.java (MapStruct) XxxService.java + XxxServiceImpl.java
        XxxController.java
```

---

## 3. Frontend architecture

State strategy:
- **Server state** → TanStack Query (caching, pagination, background refetch — ideal for live dashboards).
- **Auth/session** → `AuthContext` (JWT in memory + refresh; token attached by Axios interceptor).
- **UI/theme** → `ThemeContext` (dark/light) + local component state.
- **Forms** → React Hook Form + Yup/Zod resolvers.

### Component hierarchy

```
<App>
 └─ <AppProviders>                      ThemeProvider · QueryClientProvider · AuthProvider · Router
     ├─ Public routes
     │   ├─ <LoginPage>
     │   ├─ <RegisterPage>
     │   └─ <ForgotPasswordPage>
     │
     └─ <ProtectedRoute>  →  <RoleGuard>
         └─ <DashboardLayout>            Sidebar + Topbar + <Outlet/>
             ├─ <Sidebar>   (nav, role-aware, collapsible)
             ├─ <Topbar>    (search, notifications bell, theme toggle, profile menu)
             └─ Pages:
                 ├─ <DashboardPage>        StatCards · charts · live activity feed
                 ├─ <PatientsPage>         <DataTable> + <PatientDrawer> + <PatientTimeline>
                 ├─ <DoctorsPage>          profiles · workload · today's queue
                 ├─ <DepartmentsPage>      distribution charts · heat map
                 ├─ <EmergencyQueuePage>   animated priority queue board
                 ├─ <AppointmentsPage>     calendar · booking modal
                 ├─ <BedsPage>             ward grid · allocation view
                 ├─ <ResourcesPage>        stock cards · low-stock alerts
                 ├─ <AnalyticsPage>        trends · heat maps · charts
                 ├─ <NotificationsPage>
                 ├─ <ReportsPage>          export PDF/Excel/CSV
                 └─ <AuditLogsPage>
```

### Shared / reusable components
`<StatCard>` (animated counter) · `<DataTable>` (MUI DataGrid wrapper: search/sort/filter/paginate) ·
`<PageHeader>` · `<ChartCard>` · `<StatusChip>` · `<ConfirmDialog>` · `<FormModal>` ·
`<EmptyState>` (Lottie) · `<Loader>`/`<SkeletonTable>` · `<ThemeToggle>` · `<ProtectedRoute>` ·
`<RoleGuard>` · `<Toast>` (snackbar provider) · `<PageTransition>` (Framer Motion wrapper).

### Frontend folder structure

```
frontend/
├── index.html
├── vite.config.js                 # /api proxy → http://localhost:8080
├── package.json
└── src/
    ├── main.jsx
    ├── App.jsx
    ├── app/                        providers, router, theme (light/dark tokens)
    ├── api/                        axios instance + interceptors; per-module API fns
    ├── auth/                       AuthContext, useAuth, token storage
    ├── components/                 shared UI (StatCard, DataTable, ...)
    ├── layouts/                    DashboardLayout, Sidebar, Topbar
    ├── features/                   one folder per module (pages + hooks + components)
    │   ├── dashboard/  patients/  doctors/  departments/  emergency/
    │   ├── appointments/  beds/   resources/ analytics/
    │   └── notifications/ reports/ audit/
    ├── hooks/                      cross-cutting hooks (useDebounce, usePagination)
    ├── lib/                        formatters, constants, query keys
    └── assets/                     lottie json, icons, images
```

---

## 4. Development workflow

1. **Branching** — `main` (stable) ← feature branches `feat/<module>`; commit per vertical slice.
2. **Backend loop** — write entity → repo → DTO/mapper → service → controller → Swagger test → commit.
3. **Frontend loop** — API fn → query hook → page/component → wire to backend via Vite proxy.
4. **Contract-first** — DTOs and the `ApiResponse` envelope are agreed before UI work on a module.
5. **Local run** — MySQL 8.0 running; `mvn spring-boot:run`; `npm run dev`; verify against Swagger.
6. **Definition of done (per module)** — validation + error paths + pagination + role checks + seed
   data + Swagger documented + a working UI page.

See [05-ROADMAP.md](05-ROADMAP.md) for the slice-by-slice build order.
