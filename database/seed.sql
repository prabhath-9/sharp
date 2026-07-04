-- ============================================================================
--  SHARP · Demo / sample dataset  (run AFTER schema.sql)
--  Usage:  mysql -u root -p sharp < database/seed.sql
--
--  Demo password for EVERY seeded user is:  password
--  (BCrypt hash below is the canonical Spring hash for the string "password".)
--
--  NOTE: When you run the backend, DatabaseSeeder also seeds roles + demo users
--        on first startup, so this file is only needed for the full demo graph
--        or a fresh manual load.
-- ============================================================================
USE sharp;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE audit_logs; TRUNCATE TABLE notifications; TRUNCATE TABLE emergency_cases;
TRUNCATE TABLE medical_records; TRUNCATE TABLE transfers; TRUNCATE TABLE admissions;
TRUNCATE TABLE appointments; TRUNCATE TABLE resources; TRUNCATE TABLE beds;
TRUNCATE TABLE doctors; TRUNCATE TABLE patients; TRUNCATE TABLE departments;
TRUNCATE TABLE user_roles; TRUNCATE TABLE users; TRUNCATE TABLE roles;
SET FOREIGN_KEY_CHECKS = 1;

-- Roles ----------------------------------------------------------------------
INSERT INTO roles (id, name, description) VALUES
 (1,'ADMIN','Full platform administration'),
 (2,'DOCTOR','Clinical staff'),
 (3,'NURSE','Ward & bedside care'),
 (4,'RECEPTIONIST','Front desk, registration, appointments'),
 (5,'PHARMACIST','Resource & pharmacy management'),
 (6,'PATIENT','Patient self-service');

-- Users (password = "password") ----------------------------------------------
SET @pw = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi';
INSERT INTO users (id, username, email, password_hash, full_name, phone, enabled) VALUES
 (1,'admin','admin@sharp.io',@pw,'Aarav System Admin','9000000001',TRUE),
 (2,'dr.rao','rao@sharp.io',@pw,'Dr. Meera Rao','9000000002',TRUE),
 (3,'dr.khan','khan@sharp.io',@pw,'Dr. Imran Khan','9000000003',TRUE),
 (4,'dr.nair','nair@sharp.io',@pw,'Dr. Lakshmi Nair','9000000004',TRUE),
 (5,'dr.sharma','sharma@sharp.io',@pw,'Dr. Vikram Sharma','9000000005',TRUE),
 (6,'dr.iyer','iyer@sharp.io',@pw,'Dr. Anjali Iyer','9000000006',TRUE),
 (7,'dr.bose','bose@sharp.io',@pw,'Dr. Sourav Bose','9000000007',TRUE),
 (8,'nurse.jane','jane@sharp.io',@pw,'Jane Dsouza','9000000008',TRUE),
 (9,'nurse.raj','raj@sharp.io',@pw,'Raj Patel','9000000009',TRUE),
 (10,'reception','front@sharp.io',@pw,'Priya Menon','9000000010',TRUE),
 (11,'pharma','pharma@sharp.io',@pw,'Karan Gupta','9000000011',TRUE),
 (12,'patient.sam','sam@sharp.io',@pw,'Sam Verma','9000000012',TRUE);

INSERT INTO user_roles (user_id, role_id) VALUES
 (1,1),(2,2),(3,2),(4,2),(5,2),(6,2),(7,2),(8,3),(9,3),(10,4),(11,5),(12,6);

-- Departments ----------------------------------------------------------------
INSERT INTO departments (id, name, code, description, floor, capacity) VALUES
 (1,'Cardiology','CARD','Heart & vascular care',3,20),
 (2,'Neurology','NEURO','Brain & nervous system',4,16),
 (3,'Orthopedics','ORTH','Bones, joints & spine',2,18),
 (4,'ICU','ICU','Intensive care unit',5,12),
 (5,'Emergency','EMER','Emergency & trauma',1,24),
 (6,'Pediatrics','PEDI','Child healthcare',2,20),
 (7,'General Medicine','GMED','General inpatient care',3,30);

-- Doctors --------------------------------------------------------------------
INSERT INTO doctors (id, full_name, email, user_id, department_id, specialization, license_no, availability, max_daily_patients) VALUES
 (1,'Dr. Meera Rao','rao@sharp.io',2,1,'Interventional Cardiologist','LIC-CARD-001','AVAILABLE',22),
 (2,'Dr. Imran Khan','khan@sharp.io',3,2,'Neurologist','LIC-NEURO-001','AVAILABLE',18),
 (3,'Dr. Lakshmi Nair','nair@sharp.io',4,3,'Orthopedic Surgeon','LIC-ORTH-001','BUSY',20),
 (4,'Dr. Vikram Sharma','sharma@sharp.io',5,4,'Critical Care Specialist','LIC-ICU-001','AVAILABLE',10),
 (5,'Dr. Anjali Iyer','iyer@sharp.io',6,5,'Emergency Physician','LIC-EMER-001','AVAILABLE',30),
 (6,'Dr. Sourav Bose','bose@sharp.io',7,6,'Pediatrician','LIC-PEDI-001','ON_LEAVE',20);

UPDATE departments SET head_doctor_id = 1 WHERE id = 1;
UPDATE departments SET head_doctor_id = 2 WHERE id = 2;
UPDATE departments SET head_doctor_id = 3 WHERE id = 3;
UPDATE departments SET head_doctor_id = 4 WHERE id = 4;
UPDATE departments SET head_doctor_id = 5 WHERE id = 5;
UPDATE departments SET head_doctor_id = 6 WHERE id = 6;

-- Patients -------------------------------------------------------------------
INSERT INTO patients (id, mrn, full_name, date_of_birth, gender, blood_group, phone, email, address, emergency_contact, active) VALUES
 (1,'MRN-000001','Rohit Malhotra','1978-04-12','MALE','O+','9810000001','rohit@ex.com','Sector 12, Delhi','Neha 9810000101',TRUE),
 (2,'MRN-000002','Sunita Devi','1965-11-02','FEMALE','B+','9810000002','sunita@ex.com','MG Road, Pune','Amit 9810000102',TRUE),
 (3,'MRN-000003','Baby Aryan','2021-06-20','MALE','A+','9810000003',NULL,'Baner, Pune','Pooja 9810000103',TRUE),
 (4,'MRN-000004','Fatima Sheikh','1990-01-15','FEMALE','AB+','9810000004','fatima@ex.com','Andheri, Mumbai','Sara 9810000104',TRUE),
 (5,'MRN-000005','George Thomas','1955-09-30','MALE','O-','9810000005','george@ex.com','Kochi','Mary 9810000105',TRUE),
 (6,'MRN-000006','Ananya Reddy','2002-03-08','FEMALE','A-','9810000006','ananya@ex.com','Hyderabad','Ravi 9810000106',TRUE),
 (7,'MRN-000007','Mohan Kumar','1948-12-25','MALE','B-','9810000007',NULL,'Chennai','Latha 9810000107',TRUE),
 (8,'MRN-000008','Isha Kapoor','1998-07-19','FEMALE','O+','9810000008','isha@ex.com','Jaipur','Dev 9810000108',TRUE);

-- Beds (mix of types & statuses) ---------------------------------------------
INSERT INTO beds (department_id, bed_number, bed_type, status) VALUES
 (4,'ICU-01','ICU','OCCUPIED'),(4,'ICU-02','ICU','VACANT'),(4,'ICU-03','ICU','VACANT'),
 (4,'ICU-04','ICU','MAINTENANCE'),
 (5,'EMR-01','EMERGENCY','OCCUPIED'),(5,'EMR-02','EMERGENCY','VACANT'),(5,'EMR-03','EMERGENCY','VACANT'),
 (1,'CARD-01','GENERAL','OCCUPIED'),(1,'CARD-02','GENERAL','VACANT'),(1,'CARD-03','PRIVATE','VACANT'),
 (7,'GEN-01','GENERAL','VACANT'),(7,'GEN-02','GENERAL','OCCUPIED'),(7,'GEN-03','GENERAL','VACANT'),
 (6,'PED-01','GENERAL','VACANT'),(6,'PED-02','GENERAL','OCCUPIED'),
 (3,'ORT-01','PRIVATE','VACANT'),(3,'ORT-02','GENERAL','VACANT');

-- Resources (a couple deliberately low / out to demo alerts) ------------------
INSERT INTO resources (name, type, total_quantity, available_quantity, low_stock_threshold, status) VALUES
 ('Standard Wheelchair','WHEELCHAIR',30,22,8,'AVAILABLE'),
 ('Ventilator Unit','VENTILATOR',12,3,4,'LOW'),
 ('Oxygen Cylinder D-Type','OXYGEN_CYLINDER',60,45,15,'AVAILABLE'),
 ('Oxygen Cylinder Portable','OXYGEN_CYLINDER',20,2,6,'LOW'),
 ('Ambulance','AMBULANCE',6,4,2,'AVAILABLE'),
 ('Defibrillator','EQUIPMENT',10,0,2,'OUT_OF_STOCK'),
 ('Infusion Pump','EQUIPMENT',25,18,5,'AVAILABLE');

-- Appointments (past, today, future) -----------------------------------------
INSERT INTO appointments (patient_id, doctor_id, department_id, scheduled_at, status, reason) VALUES
 (1,1,1, NOW() - INTERVAL 2 DAY,'COMPLETED','Chest pain follow-up'),
 (2,3,3, NOW() + INTERVAL 2 HOUR,'BOOKED','Knee replacement consult'),
 (4,2,2, NOW() + INTERVAL 1 DAY,'BOOKED','Migraine assessment'),
 (6,5,5, NOW(),'BOOKED','Fever & weakness'),
 (8,1,1, NOW() + INTERVAL 3 DAY,'BOOKED','Palpitations');

-- Admissions -----------------------------------------------------------------
INSERT INTO admissions (id, patient_id, department_id, bed_id, attending_doctor_id, admitted_by, status) VALUES
 (1,5,4,1,4,1,'ADMITTED'),
 (2,1,1,8,1,10,'ADMITTED'),
 (3,7,7,12,NULL,10,'ADMITTED');

-- Emergency cases (varied severity → priority queue demo) --------------------
INSERT INTO emergency_cases (patient_id, severity, emergency_type, age_snapshot, priority_score, status, assigned_doctor_id, arrival_time) VALUES
 (7,'CRITICAL','Cardiac arrest',77,98.0,'IN_TREATMENT',5, NOW() - INTERVAL 20 MINUTE),
 (3,'SEVERE','High fever seizure',4,84.0,'WAITING',NULL, NOW() - INTERVAL 15 MINUTE),
 (2,'MODERATE','Fracture - fall',60,55.0,'WAITING',NULL, NOW() - INTERVAL 40 MINUTE),
 (8,'MINOR','Sprained ankle',27,25.0,'WAITING',NULL, NOW() - INTERVAL 5 MINUTE);

-- Notifications --------------------------------------------------------------
INSERT INTO notifications (recipient_user_id, type, title, message, severity, read_flag, related_entity_type, related_entity_id) VALUES
 (1,'EMERGENCY','Critical case arrived','Cardiac arrest patient in Emergency','CRITICAL',FALSE,'EMERGENCY_CASE',1),
 (1,'RESOURCE','Defibrillator out of stock','Defibrillator availability is 0','WARNING',FALSE,'RESOURCE',6),
 (5,'DOCTOR','New emergency assigned','You are attending a CRITICAL case','CRITICAL',TRUE,'EMERGENCY_CASE',1);

-- Audit logs -----------------------------------------------------------------
INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address) VALUES
 (10,'CREATE','PATIENT',8,'Registered patient Isha Kapoor','127.0.0.1'),
 (1,'ALLOCATE','BED',1,'Bed ICU-01 allocated to admission #1','127.0.0.1');
