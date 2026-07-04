# 04 · Java Concepts → Where They Live

Every concept from the master spec is mapped to a **real, non-contrived** place in SHARP. Nothing is
added just to tick a box — each earns its place in the design.

## Core language

| Concept | Where it is used |
| --- | --- |
| Variables, data types, operators, loops, conditionals | Throughout services; priority-score arithmetic, occupancy math |
| Functions / methods | All service methods |
| Arrays | Severity-weight lookup tables in the priority calculator; report column headers |
| Strings | MRN generation, formatting, search normalization |
| Exception handling | try/catch around external I/O (report file writing), transactional rollback |
| Custom exceptions | `ResourceNotFoundException`, `BusinessRuleException`, `BedUnavailableException`, `DuplicateResourceException` + `ErrorCode` enum |
| File handling | `report/export/` writing PDF/Excel/CSV to `OutputStream`; NIO for temp files |
| Generics | `ApiResponse<T>`, `PageResponse<T>`, generic `BaseMapper<E,D>`, generic Specification builders |

## Object-Oriented Programming

| Concept | Where |
| --- | --- |
| Classes / objects / constructors | Entities, DTOs, services (Lombok `@Builder`, `@AllArgsConstructor`) |
| Encapsulation | Private fields + accessors on entities; no field is public |
| Inheritance | `BaseEntity` (id, createdAt, updatedAt) extended by all entities; `BaseException` |
| Polymorphism | `BedAllocationStrategy`, `ReportExporter`, `NotificationChannel` used via interface types |
| Abstraction | Service interfaces (`PatientService`) with `…Impl`; abstract `BaseExporter` |
| Interfaces | Every service + strategy + mapper is interface-first |
| Method overloading | `findBeds(status)` / `findBeds(status, type)`; overloaded builders in analytics |
| Method overriding | `compareTo`, `toString`, strategy `allocate(...)` implementations |

## Collections & ordering

| Concept | Where |
| --- | --- |
| `ArrayList` | DTO list assembly, analytics result rows |
| `LinkedList` | Patient-flow / activity feed buffer (FIFO append/iterate) |
| `HashMap` | Severity→weight map, department→count aggregation in analytics |
| `TreeMap` | Time-bucketed trends (sorted-by-date admission/discharge series) |
| `HashSet` | Role-name set on a user; de-duplicating notification recipients |
| `Queue` | Doctor "today's queue" processing |
| `PriorityQueue` | **Emergency Priority Engine** — orders cases by computed priority |
| `Stack` | Patient timeline reconstruction / undo of a transfer (LIFO) |
| `Comparable` | `EmergencyCase implements Comparable` (natural priority order) |
| `Comparator` | Alternate orderings: doctor workload asc, waiting-time desc, tie-breakers |

## Functional & Streams

| Concept | Where |
| --- | --- |
| Lambdas | Stream pipelines, `Comparator` definitions, event callbacks |
| Stream API | Analytics aggregation (`groupingBy`, `counting`, `averagingInt`), filtering vacant beds, mapping entities→DTOs in bulk |
| `Optional` | `repository.findById(...)` handling → throw custom not-found; nullable lookups |
| Functional interfaces | Strategy interfaces are `@FunctionalInterface` where single-method; custom `PriorityRule` |

## Concurrency (used only where it is meaningful)

| Concept | Where |
| --- | --- |
| Multithreading | Non-blocking notification dispatch & audit writes |
| `@Async` + `ExecutorService` | `AsyncConfig` thread pool for notifications, audit logging, report generation |
| `@Scheduled` | Periodic **emergency priority recompute** (waiting time escalates priority), low-stock scans, waiting-time recalculation |
| Thread-safety | Priority recompute guarded so reads/writes on the queue don't race |

## Design patterns

| Pattern | Where |
| --- | --- |
| **MVC** | Controller / Service / (React) View separation |
| **DTO** | Request/Response DTOs at every boundary; entities never serialized |
| **Builder** | Lombok `@Builder` on entities & DTOs; fluent analytics result builder |
| **Factory** | `BedAllocationStrategyFactory` (chooses strategy by bed type/patient need), `ReportExporterFactory` (pdf/excel/csv) |
| **Singleton** | Spring-managed singleton beans (services, config, engines) |
| **Strategy** | Bed allocation algorithms; report exporters; priority rules |
| **Observer** | Spring `ApplicationEventPublisher` → async listeners create notifications & audit logs when emergencies/admissions/low-stock occur |

## SOLID & clean code
- **S** — each service owns one domain; intelligence engines isolated from CRUD services.
- **O** — new bed-allocation or export strategy = new class, no edits to callers (Factory + Strategy).
- **L** — every `BedAllocationStrategy` impl is substitutable behind the interface.
- **I** — narrow, role-specific interfaces (no god-service).
- **D** — controllers depend on service *interfaces*; strategies injected, not `new`-ed.

## Spotlight: Emergency Priority Engine (concept density)

```
priorityScore = severityWeight(severity)            // HashMap<Severity,Integer>
              + ageFactor(age)                       // arrays / conditionals (extremes weighted)
              + typeWeight(emergencyType)            // Strategy: PriorityRule
              + waitingEscalation(now - arrivalTime) // time-based, recomputed by @Scheduled

PriorityQueue<EmergencyCase> ordered by Comparator (score desc, arrivalTime asc tie-break)
→ EmergencyCase implements Comparable (natural order)
→ @Scheduled task re-scores WAITING cases so nobody starves (waiting time raises priority)
→ ApplicationEvent on CRITICAL arrival → Observer creates notifications for on-duty staff
```

One module legitimately exercises: PriorityQueue, Comparator, Comparable, HashMap, arrays,
Strategy, Observer, Factory, streams, lambdas, `@Scheduled`, `@Async`, custom exceptions, generics.
