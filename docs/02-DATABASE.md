# 02 · Database Design

MySQL 8.0 · InnoDB · UTF8MB4 · normalized to 3NF · every FK indexed and constrained.

## 1. ER Diagram

```mermaid
erDiagram
    ROLES ||--o{ USER_ROLES : grants
    USERS ||--o{ USER_ROLES : has
    USERS ||--o| DOCTORS : "is (if doctor)"
    DEPARTMENTS ||--o{ DOCTORS : employs
    DEPARTMENTS ||--o{ BEDS : contains
    DEPARTMENTS ||--o{ APPOINTMENTS : hosts
    DEPARTMENTS ||--o{ ADMISSIONS : houses

    PATIENTS ||--o{ APPOINTMENTS : books
    PATIENTS ||--o{ ADMISSIONS : has
    PATIENTS ||--o{ MEDICAL_RECORDS : owns
    PATIENTS ||--o{ EMERGENCY_CASES : triaged_in

    DOCTORS ||--o{ APPOINTMENTS : attends
    DOCTORS ||--o{ MEDICAL_RECORDS : writes
    DOCTORS ||--o{ ADMISSIONS : attending
    DOCTORS ||--o{ EMERGENCY_CASES : assigned

    BEDS ||--o{ ADMISSIONS : occupied_by
    ADMISSIONS ||--o{ TRANSFERS : moved_by
    ADMISSIONS ||--o{ MEDICAL_RECORDS : during

    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ AUDIT_LOGS : performs

    ROLES {
        bigint id PK
        varchar name UK
        varchar description
    }
    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar full_name
        varchar phone
        boolean enabled
        datetime created_at
        datetime updated_at
    }
    USER_ROLES {
        bigint user_id FK
        bigint role_id FK
    }
    DEPARTMENTS {
        bigint id PK
        varchar name UK
        varchar code UK
        varchar description
        int floor
        int capacity
        bigint head_doctor_id FK
        datetime created_at
    }
    DOCTORS {
        bigint id PK
        bigint user_id FK
        bigint department_id FK
        varchar specialization
        varchar license_no UK
        enum availability
        int max_daily_patients
        datetime created_at
    }
    PATIENTS {
        bigint id PK
        varchar mrn UK
        varchar full_name
        date date_of_birth
        enum gender
        varchar blood_group
        varchar phone
        varchar email
        varchar address
        varchar emergency_contact
        boolean active
        datetime created_at
        datetime updated_at
    }
    BEDS {
        bigint id PK
        bigint department_id FK
        varchar bed_number
        enum bed_type
        enum status
        datetime updated_at
    }
    RESOURCES {
        bigint id PK
        varchar name
        enum type
        int total_quantity
        int available_quantity
        int low_stock_threshold
        enum status
        datetime updated_at
    }
    APPOINTMENTS {
        bigint id PK
        bigint patient_id FK
        bigint doctor_id FK
        bigint department_id FK
        datetime scheduled_at
        enum status
        varchar reason
        datetime created_at
    }
    ADMISSIONS {
        bigint id PK
        bigint patient_id FK
        bigint department_id FK
        bigint bed_id FK
        bigint attending_doctor_id FK
        bigint admitted_by FK
        datetime admitted_at
        datetime discharged_at
        enum status
    }
    TRANSFERS {
        bigint id PK
        bigint admission_id FK
        bigint from_department_id FK
        bigint to_department_id FK
        bigint from_bed_id FK
        bigint to_bed_id FK
        varchar reason
        bigint initiated_by FK
        datetime transferred_at
    }
    MEDICAL_RECORDS {
        bigint id PK
        bigint patient_id FK
        bigint doctor_id FK
        bigint admission_id FK
        date visit_date
        varchar diagnosis
        text treatment
        text notes
        datetime created_at
    }
    EMERGENCY_CASES {
        bigint id PK
        bigint patient_id FK
        enum severity
        varchar emergency_type
        int age_snapshot
        double priority_score
        enum status
        bigint assigned_doctor_id FK
        datetime arrival_time
        datetime resolved_at
    }
    NOTIFICATIONS {
        bigint id PK
        bigint recipient_user_id FK
        enum type
        varchar title
        varchar message
        enum severity
        boolean read_flag
        varchar related_entity_type
        bigint related_entity_id
        datetime created_at
    }
    AUDIT_LOGS {
        bigint id PK
        bigint user_id FK
        varchar action
        varchar entity_type
        bigint entity_id
        text details
        varchar ip_address
        datetime timestamp
    }
```

## 2. Tables & key relationships

| Table | Purpose | Notable relationships |
| --- | --- | --- |
| `roles` | ADMIN, DOCTOR, NURSE, RECEPTIONIST, PHARMACIST, PATIENT | ↔ `users` (M:N via `user_roles`) |
| `users` | Auth identities | 1:1 optional → `doctors`; 1:N → notifications, audit_logs |
| `user_roles` | Join table | composite PK (user_id, role_id) |
| `departments` | Cardiology, Neurology, ICU, Emergency, … | 1:N → doctors, beds, appointments, admissions |
| `doctors` | Clinical staff profile | N:1 → department, 1:1 → user |
| `patients` | Patient master (MRN) | 1:N → appointments, admissions, records, emergencies |
| `beds` | Physical beds per ward | N:1 → department; referenced by admissions |
| `resources` | Wheelchairs, ventilators, oxygen, ambulances | standalone, quantity-tracked |
| `appointments` | Bookings | N:1 → patient, doctor, department |
| `admissions` | Inpatient stays | N:1 → patient, department, bed, doctor |
| `transfers` | Inter-dept/bed moves | N:1 → admission, from/to dept & bed |
| `medical_records` | Diagnoses/treatment history | N:1 → patient, doctor, admission |
| `emergency_cases` | Triage queue entries | N:1 → patient, assigned doctor |
| `notifications` | Per-user alerts | N:1 → user |
| `audit_logs` | Immutable action trail | N:1 → user |

## 3. Enumerations

```
Role.name            : ADMIN | DOCTOR | NURSE | RECEPTIONIST | PHARMACIST | PATIENT
Doctor.availability  : AVAILABLE | BUSY | OFF_DUTY | ON_LEAVE
Patient.gender       : MALE | FEMALE | OTHER
Bed.bed_type         : ICU | GENERAL | PRIVATE | EMERGENCY
Bed.status           : VACANT | OCCUPIED | RESERVED | MAINTENANCE
Resource.type        : WHEELCHAIR | VENTILATOR | OXYGEN_CYLINDER | AMBULANCE | EQUIPMENT
Resource.status      : AVAILABLE | LOW | OUT_OF_STOCK
Appointment.status   : BOOKED | RESCHEDULED | CANCELLED | COMPLETED | NO_SHOW
Admission.status     : ADMITTED | TRANSFERRED | DISCHARGED
EmergencyCase.severity : CRITICAL | SEVERE | MODERATE | MINOR   (triage 1–4)
EmergencyCase.status : WAITING | IN_TREATMENT | RESOLVED
Notification.type    : EMERGENCY | PATIENT | DOCTOR | RESOURCE | SYSTEM
Notification.severity: INFO | WARNING | CRITICAL
```

## 4. Indexing strategy

- **Unique**: `users(username)`, `users(email)`, `patients(mrn)`, `doctors(license_no)`,
  `departments(code)`, `roles(name)`.
- **Foreign-key indexes** on every FK column (InnoDB auto-indexes FKs).
- **Composite / query indexes**:
  - `appointments(doctor_id, scheduled_at)` — doctor calendar & today's queue.
  - `emergency_cases(status, priority_score DESC)` — priority queue reads.
  - `beds(department_id, status)` — vacant-bed lookups for allocation.
  - `admissions(patient_id, status)` and `admissions(department_id, status)` — occupancy.
  - `notifications(recipient_user_id, read_flag)` — unread counts.
  - `audit_logs(entity_type, entity_id)` and `audit_logs(user_id, timestamp)`.

## 5. Sample / seed data plan

`database/seed.sql` will provide a realistic, demoable dataset:
- 6 roles, ~12 users (1 admin, 6 doctors, 2 nurses, 1 receptionist, 1 pharmacist, 1 patient login).
- 7 departments (Cardiology, Neurology, Orthopedics, ICU, Emergency, Pediatrics, General Medicine).
- ~6 doctors mapped to departments with workload caps.
- ~40 beds spread across wards (mix of ICU/GENERAL/PRIVATE/EMERGENCY, some occupied).
- ~20 resources across all types, a couple deliberately below threshold (to demo low-stock alerts).
- ~30 patients, ~20 appointments (past + today + future), ~8 active admissions, ~5 emergency cases
  across severities (to demo the priority queue), a few transfers, medical records, and notifications.

> Passwords in seed data are BCrypt-hashed; a `README` note lists demo credentials per role.

## 6. Physical artifacts (to be generated in Phase 2)

- `database/schema.sql` — DDL: tables, PKs, FKs, unique keys, indexes, enum-as-VARCHAR + CHECK.
- `database/seed.sql` — the sample dataset above.
- JPA/Hibernate `ddl-auto: validate` against this schema in dev (schema is the source of truth).
