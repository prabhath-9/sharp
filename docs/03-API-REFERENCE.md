# 03 · REST API Reference

Base path: `/api/v1` · JSON · JWT Bearer auth (except `/auth/**`) · springdoc Swagger UI at
`/swagger-ui.html`.

## 1. Response envelope

Every response uses one consistent shape.

```jsonc
// success
{
  "success": true,
  "message": "Patient created",
  "data": { /* DTO or PageResponse */ },
  "timestamp": "2026-07-03T10:15:30Z"
}

// error (from GlobalExceptionHandler)
{
  "success": false,
  "message": "Validation failed",
  "errorCode": "VALIDATION_ERROR",
  "errors": [ { "field": "email", "message": "must be a valid email" } ],
  "timestamp": "2026-07-03T10:15:30Z"
}
```

Paginated `data` (`PageResponse<T>`):
```jsonc
{ "content": [ /* … */ ], "page": 0, "size": 20, "totalElements": 137, "totalPages": 7,
  "first": true, "last": false, "sort": "createdAt,desc" }
```

## 2. Conventions

- **List query params** (all list endpoints): `?page=0&size=20&sort=field,asc&search=<q>&<filters…>`.
- **Status codes**: `200` OK · `201` Created · `204` No Content · `400` validation ·
  `401` unauthenticated · `403` forbidden (role) · `404` not found · `409` conflict (e.g. bed taken) ·
  `422` business rule · `500` unexpected.
- **Auth header**: `Authorization: Bearer <accessToken>`.

## 3. Endpoints

### Auth  `/auth`  _(public)_
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/auth/register` | Register user (role assigned by admin flow) |
| POST | `/auth/login` | Returns access + refresh token |
| POST | `/auth/refresh` | Exchange refresh token |
| POST | `/auth/forgot-password` | Send reset token |
| POST | `/auth/reset-password` | Reset with token |
| GET  | `/auth/me` | Current user profile + roles |

### Patients  `/patients`
| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/patients` | Paged/searched/filtered list |
| POST | `/patients` | Register patient |
| GET | `/patients/{id}` | Profile |
| PUT | `/patients/{id}` | Update |
| DELETE | `/patients/{id}` | Soft-deactivate |
| GET | `/patients/{id}/timeline` | Appointments + admissions + records timeline |
| GET | `/patients/{id}/medical-records` | Medical history |
| POST | `/patients/{id}/transfer` | Transfer between departments/beds |
| POST | `/patients/{id}/discharge` | Discharge active admission |

### Doctors  `/doctors`
| GET `/doctors` · POST `/doctors` · GET/PUT/DELETE `/doctors/{id}` |
| GET `/doctors/{id}/queue` — today's patient queue · GET `/doctors/{id}/workload` — load metrics · PATCH `/doctors/{id}/availability` |

### Departments  `/departments`
| GET/POST `/departments` · GET/PUT/DELETE `/departments/{id}` · GET `/departments/{id}/stats` (patients, doctors, occupancy) |

### Appointments  `/appointments`
| GET `/appointments` (filter by doctor/patient/date/status) · POST `/appointments` (book) · GET `/appointments/{id}` · PUT `/appointments/{id}/reschedule` · PATCH `/appointments/{id}/cancel` · GET `/appointments/today` · GET `/appointments/doctor/{doctorId}/calendar` |

### Beds  `/beds`
| GET `/beds` (filter type/status/department) · POST `/beds` · GET/PUT/DELETE `/beds/{id}` · GET `/beds/available` · POST `/beds/allocate` (smart allocation → best bed for a patient) · POST `/beds/{id}/release` |

### Resources  `/resources`
| GET `/resources` · POST `/resources` · GET/PUT/DELETE `/resources/{id}` · PATCH `/resources/{id}/adjust` (consume/restock) · GET `/resources/low-stock` |

### Emergency  `/emergency`
| POST `/emergency` (register + auto-triage) · GET `/emergency/queue` (ordered by priority) · GET `/emergency/{id}` · PATCH `/emergency/{id}/assign` (assign doctor) · PATCH `/emergency/{id}/resolve` · POST `/emergency/recompute` (admin: recompute priorities) |

### Admissions & Transfers
| POST `/admissions` · GET `/admissions` · GET `/admissions/{id}` · PATCH `/admissions/{id}/discharge` · POST `/transfers` · GET `/transfers` |

### Analytics  `/analytics`
| GET `/analytics/overview` (dashboard KPIs) · `/analytics/patient-trends?range=` · `/analytics/doctor-workload` · `/analytics/department-load` · `/analytics/waiting-time` · `/analytics/resource-utilization` · `/analytics/admission-discharge-trends` |

### Notifications  `/notifications`
| GET `/notifications` (mine) · GET `/notifications/unread-count` · PATCH `/notifications/{id}/read` · PATCH `/notifications/read-all` |

### Reports  `/reports`
| GET `/reports/daily` · `/reports/weekly` · `/reports/monthly` · `GET /reports/export?type=pdf|excel|csv&report=<name>` (streamed file) |

### Audit  `/audit`  _(ADMIN)_
| GET `/audit-logs` (filter by user/entity/action/date, paged) |

## 4. Role → endpoint access (summary)

| Area | ADMIN | DOCTOR | NURSE | RECEPTIONIST | PHARMACIST | PATIENT |
| --- | :-: | :-: | :-: | :-: | :-: | :-: |
| Dashboard/Analytics | ✅ | ✅ | ✅ | ✅ | ✅ | own |
| Patients CRUD | ✅ | view | view | ✅ | — | own |
| Doctors mgmt | ✅ | own | view | view | — | — |
| Appointments | ✅ | own | view | ✅ | — | own |
| Emergency queue | ✅ | ✅ | ✅ | ✅ | — | — |
| Beds/Admissions | ✅ | view | ✅ | ✅ | — | — |
| Resources | ✅ | view | ✅ | — | ✅ | — |
| Reports/Audit | ✅ | — | — | — | — | — |

Enforced via Spring Security `@PreAuthorize` at the method level; the frontend mirrors it with
`<RoleGuard>` for UX (never as the security boundary).
