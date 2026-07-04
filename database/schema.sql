-- ============================================================================
--  SHARP · Smart Hospital Resource & Patient Flow Intelligence Platform
--  Canonical MySQL 8.0 schema (InnoDB, utf8mb4, 3NF)
--
--  Usage:  mysql -u root -p < database/schema.sql
--  Note :  In dev the backend runs with Hibernate ddl-auto=update, so this file
--          is the source-of-truth design and can also be applied manually.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS sharp
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE sharp;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS audit_logs, notifications, emergency_cases, medical_records,
  transfers, admissions, appointments, resources, beds, doctors, patients,
  departments, user_roles, users, roles;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- Security / identity
-- ----------------------------------------------------------------------------
CREATE TABLE roles (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(30)  NOT NULL,
    description VARCHAR(150),
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_name (name)
) ENGINE=InnoDB;

CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL,
    email         VARCHAR(120) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(120) NOT NULL,
    phone         VARCHAR(20),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    KEY idx_user_roles_role (role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Organisation
-- ----------------------------------------------------------------------------
CREATE TABLE departments (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    name           VARCHAR(80)  NOT NULL,
    code           VARCHAR(15)  NOT NULL,
    description    VARCHAR(255),
    floor          INT,
    capacity       INT          NOT NULL DEFAULT 0,
    head_doctor_id BIGINT,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_departments_name (name),
    UNIQUE KEY uk_departments_code (code)
) ENGINE=InnoDB;

CREATE TABLE doctors (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    full_name          VARCHAR(120) NOT NULL,
    email              VARCHAR(120),
    phone              VARCHAR(20),
    user_id            BIGINT,                 -- optional link to a login account
    department_id      BIGINT       NOT NULL,
    specialization     VARCHAR(100) NOT NULL,
    license_no         VARCHAR(50)  NOT NULL,
    availability       VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    max_daily_patients INT          NOT NULL DEFAULT 20,
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_doctors_user (user_id),
    UNIQUE KEY uk_doctors_license (license_no),
    KEY idx_doctors_department (department_id),
    CONSTRAINT fk_doctors_user       FOREIGN KEY (user_id)       REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT fk_doctors_department  FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT chk_doctor_availability CHECK (availability IN ('AVAILABLE','BUSY','OFF_DUTY','ON_LEAVE'))
) ENGINE=InnoDB;

-- head_doctor_id FK added after doctors exists (circular dependency)
ALTER TABLE departments
    ADD CONSTRAINT fk_departments_head_doctor
    FOREIGN KEY (head_doctor_id) REFERENCES doctors (id) ON DELETE SET NULL;

-- ----------------------------------------------------------------------------
-- Patients
-- ----------------------------------------------------------------------------
CREATE TABLE patients (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    mrn               VARCHAR(20)  NOT NULL,
    full_name         VARCHAR(120) NOT NULL,
    date_of_birth     DATE         NOT NULL,
    gender            VARCHAR(10)  NOT NULL,
    blood_group       VARCHAR(5),
    phone             VARCHAR(20),
    email             VARCHAR(120),
    address           VARCHAR(255),
    emergency_contact VARCHAR(120),
    active            BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_patients_mrn (mrn),
    KEY idx_patients_name (full_name),
    CONSTRAINT chk_patient_gender CHECK (gender IN ('MALE','FEMALE','OTHER'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Beds & resources
-- ----------------------------------------------------------------------------
CREATE TABLE beds (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    department_id BIGINT      NOT NULL,
    bed_number    VARCHAR(15) NOT NULL,
    bed_type      VARCHAR(15) NOT NULL,
    status        VARCHAR(15) NOT NULL DEFAULT 'VACANT',
    updated_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_beds_dept_number (department_id, bed_number),
    KEY idx_beds_status_type (department_id, status, bed_type),
    CONSTRAINT fk_beds_department FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT chk_bed_type   CHECK (bed_type IN ('ICU','GENERAL','PRIVATE','EMERGENCY')),
    CONSTRAINT chk_bed_status CHECK (status IN ('VACANT','OCCUPIED','RESERVED','MAINTENANCE'))
) ENGINE=InnoDB;

CREATE TABLE resources (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    name                VARCHAR(100) NOT NULL,
    type                VARCHAR(20)  NOT NULL,
    total_quantity      INT          NOT NULL DEFAULT 0,
    available_quantity  INT          NOT NULL DEFAULT 0,
    low_stock_threshold INT          NOT NULL DEFAULT 5,
    status              VARCHAR(15)  NOT NULL DEFAULT 'AVAILABLE',
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_resources_type (type),
    CONSTRAINT chk_resource_type   CHECK (type IN ('WHEELCHAIR','VENTILATOR','OXYGEN_CYLINDER','AMBULANCE','EQUIPMENT')),
    CONSTRAINT chk_resource_status CHECK (status IN ('AVAILABLE','LOW','OUT_OF_STOCK')),
    CONSTRAINT chk_resource_qty    CHECK (available_quantity >= 0 AND available_quantity <= total_quantity)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Clinical flow
-- ----------------------------------------------------------------------------
CREATE TABLE appointments (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    patient_id    BIGINT      NOT NULL,
    doctor_id     BIGINT      NOT NULL,
    department_id BIGINT      NOT NULL,
    scheduled_at  DATETIME    NOT NULL,
    status        VARCHAR(15) NOT NULL DEFAULT 'BOOKED',
    reason        VARCHAR(255),
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_appointments_doctor_time (doctor_id, scheduled_at),
    KEY idx_appointments_patient (patient_id),
    KEY idx_appointments_status (status),
    CONSTRAINT fk_appointments_patient    FOREIGN KEY (patient_id)    REFERENCES patients (id),
    CONSTRAINT fk_appointments_doctor     FOREIGN KEY (doctor_id)     REFERENCES doctors (id),
    CONSTRAINT fk_appointments_department FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT chk_appointment_status CHECK (status IN ('BOOKED','RESCHEDULED','CANCELLED','COMPLETED','NO_SHOW'))
) ENGINE=InnoDB;

CREATE TABLE admissions (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    patient_id          BIGINT      NOT NULL,
    department_id       BIGINT      NOT NULL,
    bed_id              BIGINT,
    attending_doctor_id BIGINT,
    admitted_by         BIGINT,
    admitted_at         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    discharged_at       DATETIME,
    status              VARCHAR(15) NOT NULL DEFAULT 'ADMITTED',
    PRIMARY KEY (id),
    KEY idx_admissions_patient_status (patient_id, status),
    KEY idx_admissions_dept_status (department_id, status),
    KEY idx_admissions_bed (bed_id),
    CONSTRAINT fk_admissions_patient    FOREIGN KEY (patient_id)          REFERENCES patients (id),
    CONSTRAINT fk_admissions_department FOREIGN KEY (department_id)       REFERENCES departments (id),
    CONSTRAINT fk_admissions_bed        FOREIGN KEY (bed_id)              REFERENCES beds (id),
    CONSTRAINT fk_admissions_doctor     FOREIGN KEY (attending_doctor_id) REFERENCES doctors (id),
    CONSTRAINT fk_admissions_admitter   FOREIGN KEY (admitted_by)         REFERENCES users (id),
    CONSTRAINT chk_admission_status CHECK (status IN ('ADMITTED','TRANSFERRED','DISCHARGED'))
) ENGINE=InnoDB;

CREATE TABLE transfers (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    admission_id       BIGINT      NOT NULL,
    from_department_id BIGINT,
    to_department_id   BIGINT      NOT NULL,
    from_bed_id        BIGINT,
    to_bed_id          BIGINT,
    reason             VARCHAR(255),
    initiated_by       BIGINT,
    transferred_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_transfers_admission (admission_id),
    CONSTRAINT fk_transfers_admission FOREIGN KEY (admission_id)       REFERENCES admissions (id),
    CONSTRAINT fk_transfers_from_dept FOREIGN KEY (from_department_id) REFERENCES departments (id),
    CONSTRAINT fk_transfers_to_dept   FOREIGN KEY (to_department_id)   REFERENCES departments (id),
    CONSTRAINT fk_transfers_from_bed  FOREIGN KEY (from_bed_id)        REFERENCES beds (id),
    CONSTRAINT fk_transfers_to_bed    FOREIGN KEY (to_bed_id)          REFERENCES beds (id),
    CONSTRAINT fk_transfers_initiator FOREIGN KEY (initiated_by)       REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE medical_records (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    patient_id   BIGINT      NOT NULL,
    doctor_id    BIGINT,
    admission_id BIGINT,
    visit_date   DATE        NOT NULL,
    diagnosis    VARCHAR(255) NOT NULL,
    treatment    TEXT,
    notes        TEXT,
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_records_patient (patient_id),
    CONSTRAINT fk_records_patient   FOREIGN KEY (patient_id)   REFERENCES patients (id),
    CONSTRAINT fk_records_doctor    FOREIGN KEY (doctor_id)    REFERENCES doctors (id),
    CONSTRAINT fk_records_admission FOREIGN KEY (admission_id) REFERENCES admissions (id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Intelligence: emergency triage
-- ----------------------------------------------------------------------------
CREATE TABLE emergency_cases (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    patient_id         BIGINT      NOT NULL,
    severity           VARCHAR(15) NOT NULL,
    emergency_type     VARCHAR(80) NOT NULL,
    age_snapshot       INT,
    priority_score     DOUBLE      NOT NULL DEFAULT 0,
    status             VARCHAR(15) NOT NULL DEFAULT 'WAITING',
    assigned_doctor_id BIGINT,
    arrival_time       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at        DATETIME,
    PRIMARY KEY (id),
    KEY idx_emergency_queue (status, priority_score),
    KEY idx_emergency_patient (patient_id),
    CONSTRAINT fk_emergency_patient FOREIGN KEY (patient_id)         REFERENCES patients (id),
    CONSTRAINT fk_emergency_doctor  FOREIGN KEY (assigned_doctor_id) REFERENCES doctors (id),
    CONSTRAINT chk_emergency_severity CHECK (severity IN ('CRITICAL','SEVERE','MODERATE','MINOR')),
    CONSTRAINT chk_emergency_status   CHECK (status IN ('WAITING','IN_TREATMENT','RESOLVED'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Cross-cutting: notifications & audit
-- ----------------------------------------------------------------------------
CREATE TABLE notifications (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    recipient_user_id   BIGINT      NOT NULL,
    type                VARCHAR(20) NOT NULL,
    title               VARCHAR(120) NOT NULL,
    message             VARCHAR(500),
    severity            VARCHAR(15) NOT NULL DEFAULT 'INFO',
    read_flag           BOOLEAN     NOT NULL DEFAULT FALSE,
    related_entity_type VARCHAR(40),
    related_entity_id   BIGINT,
    created_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notifications_recipient_read (recipient_user_id, read_flag),
    CONSTRAINT fk_notifications_user FOREIGN KEY (recipient_user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_notification_type     CHECK (type IN ('EMERGENCY','PATIENT','DOCTOR','RESOURCE','SYSTEM')),
    CONSTRAINT chk_notification_severity CHECK (severity IN ('INFO','WARNING','CRITICAL'))
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT,
    action      VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id   BIGINT,
    details     TEXT,
    ip_address  VARCHAR(45),
    timestamp   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_audit_entity (entity_type, entity_id),
    KEY idx_audit_user_time (user_id, timestamp),
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB;
