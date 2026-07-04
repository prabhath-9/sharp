package com.sharp.config;

import com.sharp.modules.admission.AdmissionRepository;
import com.sharp.modules.appointment.Appointment;
import com.sharp.modules.appointment.AppointmentRepository;
import com.sharp.modules.appointment.AppointmentStatus;
import com.sharp.modules.bed.Bed;
import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedService;
import com.sharp.modules.bed.BedStatus;
import com.sharp.modules.bed.BedType;
import com.sharp.modules.bed.dto.AllocateBedRequest;
import com.sharp.modules.department.Department;
import com.sharp.modules.department.DepartmentRepository;
import com.sharp.modules.doctor.Doctor;
import com.sharp.modules.doctor.DoctorAvailability;
import com.sharp.modules.doctor.DoctorRepository;
import com.sharp.modules.emergency.EmergencyCase;
import com.sharp.modules.emergency.EmergencyCaseRepository;
import com.sharp.modules.emergency.Severity;
import com.sharp.modules.emergency.dto.EmergencyRegisterRequest;
import com.sharp.modules.emergency.EmergencyService;
import com.sharp.modules.patient.Gender;
import com.sharp.modules.patient.Patient;
import com.sharp.modules.patient.PatientRepository;
import com.sharp.modules.resource.Resource;
import com.sharp.modules.resource.ResourceRepository;
import com.sharp.modules.resource.ResourceType;
import com.sharp.modules.user.Role;
import com.sharp.modules.user.RoleName;
import com.sharp.modules.user.RoleRepository;
import com.sharp.modules.user.User;
import com.sharp.modules.user.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Idempotent startup seeder. Ensures roles + demo accounts, then a demo graph of
 * departments, doctors and patients. Demo password for all seeded users: {@code password}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "password";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final EmergencyCaseRepository emergencyCaseRepository;
    private final EmergencyService emergencyService;
    private final BedRepository bedRepository;
    private final BedService bedService;
    private final AdmissionRepository admissionRepository;
    private final AppointmentRepository appointmentRepository;
    private final ResourceRepository resourceRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${sharp.seed.enabled:true}")
    private boolean seedEnabled;

    private record DemoUser(String username, String email, String fullName, RoleName role) {}

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        seedRoles();
        seedUsers();
        seedDepartments();
        seedDoctors();
        seedPatients();
        seedEmergencyCases();
        seedBeds();
        seedAdmissions();
        seedAppointments();
        seedResources();
    }

    private void seedRoles() {
        for (RoleName name : RoleName.values()) {
            roleRepository.findByName(name).orElseGet(() -> {
                log.info("Seeding role {}", name);
                return roleRepository.save(Role.builder().name(name).description(describe(name)).build());
            });
        }
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }
        List<DemoUser> demoUsers = List.of(
                new DemoUser("admin", "admin@sharp.io", "Aarav System Admin", RoleName.ADMIN),
                new DemoUser("dr.rao", "rao@sharp.io", "Dr. Meera Rao", RoleName.DOCTOR),
                new DemoUser("nurse.jane", "jane@sharp.io", "Jane Dsouza", RoleName.NURSE),
                new DemoUser("reception", "front@sharp.io", "Priya Menon", RoleName.RECEPTIONIST),
                new DemoUser("pharma", "pharma@sharp.io", "Karan Gupta", RoleName.PHARMACIST),
                new DemoUser("patient.sam", "sam@sharp.io", "Sam Verma", RoleName.PATIENT));

        for (DemoUser demo : demoUsers) {
            Role role = roleRepository.findByName(demo.role()).orElseThrow();
            User user = User.builder()
                    .username(demo.username())
                    .email(demo.email())
                    .passwordHash(passwordEncoder.encode(DEMO_PASSWORD))
                    .fullName(demo.fullName())
                    .enabled(true)
                    .build();
            user.addRole(role);
            userRepository.save(user);
        }
        log.info("Seeded {} demo users (password '{}')", demoUsers.size(), DEMO_PASSWORD);
    }

    private void seedDepartments() {
        if (departmentRepository.count() > 0) {
            return;
        }
        List<Department> departments = List.of(
                dept("Cardiology", "CARD", "Heart & vascular care", 3, 20),
                dept("Neurology", "NEURO", "Brain & nervous system", 4, 16),
                dept("Orthopedics", "ORTH", "Bones, joints & spine", 2, 18),
                dept("ICU", "ICU", "Intensive care unit", 5, 12),
                dept("Emergency", "EMER", "Emergency & trauma", 1, 24),
                dept("Pediatrics", "PEDI", "Child healthcare", 2, 20),
                dept("General Medicine", "GMED", "General inpatient care", 3, 30));
        departmentRepository.saveAll(departments);
        log.info("Seeded {} departments", departments.size());
    }

    private void seedDoctors() {
        if (doctorRepository.count() > 0 || departmentRepository.count() == 0) {
            return;
        }
        Long raoUserId = userRepository.findByUsername("dr.rao").map(User::getId).orElse(null);

        doctorRepository.saveAll(List.of(
                doctor("Dr. Meera Rao", "rao@sharp.io", raoUserId, "CARD", "Interventional Cardiologist", "LIC-CARD-001", DoctorAvailability.AVAILABLE, 22),
                doctor("Dr. Imran Khan", "khan@sharp.io", null, "NEURO", "Neurologist", "LIC-NEURO-001", DoctorAvailability.AVAILABLE, 18),
                doctor("Dr. Lakshmi Nair", "nair@sharp.io", null, "ORTH", "Orthopedic Surgeon", "LIC-ORTH-001", DoctorAvailability.BUSY, 20),
                doctor("Dr. Vikram Sharma", "sharma@sharp.io", null, "ICU", "Critical Care Specialist", "LIC-ICU-001", DoctorAvailability.AVAILABLE, 10),
                doctor("Dr. Anjali Iyer", "iyer@sharp.io", null, "EMER", "Emergency Physician", "LIC-EMER-001", DoctorAvailability.AVAILABLE, 30),
                doctor("Dr. Sourav Bose", "bose@sharp.io", null, "PEDI", "Pediatrician", "LIC-PEDI-001", DoctorAvailability.ON_LEAVE, 20)));
        log.info("Seeded 6 doctors");
    }

    private void seedPatients() {
        if (patientRepository.count() > 0) {
            return;
        }
        patientRepository.saveAll(List.of(
                patient("MRN-000001", "Rohit Malhotra", LocalDate.of(1978, 4, 12), Gender.MALE, "O+", "9810000001"),
                patient("MRN-000002", "Sunita Devi", LocalDate.of(1965, 11, 2), Gender.FEMALE, "B+", "9810000002"),
                patient("MRN-000003", "Baby Aryan", LocalDate.of(2021, 6, 20), Gender.MALE, "A+", "9810000003"),
                patient("MRN-000004", "Fatima Sheikh", LocalDate.of(1990, 1, 15), Gender.FEMALE, "AB+", "9810000004"),
                patient("MRN-000005", "George Thomas", LocalDate.of(1955, 9, 30), Gender.MALE, "O-", "9810000005"),
                patient("MRN-000006", "Ananya Reddy", LocalDate.of(2002, 3, 8), Gender.FEMALE, "A-", "9810000006"),
                patient("MRN-000007", "Mohan Kumar", LocalDate.of(1948, 12, 25), Gender.MALE, "B-", "9810000007"),
                patient("MRN-000008", "Isha Kapoor", LocalDate.of(1998, 7, 19), Gender.FEMALE, "O+", "9810000008")));
        log.info("Seeded 8 patients");
    }

    private void seedEmergencyCases() {
        if (emergencyCaseRepository.count() > 0 || patientRepository.count() == 0) {
            return;
        }
        // MRNs match seedPatients() above: 5=George Thomas(77), 3=Baby Aryan(4/5), 2=Sunita Devi(60), 8=Isha Kapoor(27)
        Map<String, Severity> cases = Map.of(
                "MRN-000005", Severity.CRITICAL,
                "MRN-000003", Severity.SEVERE,
                "MRN-000002", Severity.MODERATE,
                "MRN-000008", Severity.MINOR);
        Map<String, String> types = Map.of(
                "MRN-000005", "Cardiac arrest",
                "MRN-000003", "High fever seizure",
                "MRN-000002", "Fracture - fall",
                "MRN-000008", "Sprained ankle");
        Map<String, Integer> minutesAgo = Map.of(
                "MRN-000005", 20, "MRN-000003", 15, "MRN-000002", 40, "MRN-000008", 5);

        int seeded = 0;
        for (var entry : cases.entrySet()) {
            String mrn = entry.getKey();
            Patient patient = patientRepository.findAll().stream()
                    .filter(p -> p.getMrn().equals(mrn)).findFirst().orElse(null);
            if (patient == null) {
                continue;
            }
            var response = emergencyService.register(
                    new EmergencyRegisterRequest(patient.getId(), entry.getValue(), types.get(mrn)));
            // Backdate arrival so the seeded queue already shows waiting-time escalation.
            EmergencyCase saved = emergencyCaseRepository.findById(response.id()).orElseThrow();
            saved.setArrivalTime(LocalDateTime.now().minusMinutes(minutesAgo.get(mrn)));
            emergencyCaseRepository.save(saved);
            seeded++;
        }
        emergencyService.recomputeWaiting();
        log.info("Seeded {} emergency cases", seeded);
    }

    private void seedBeds() {
        if (bedRepository.count() > 0 || departmentRepository.count() == 0) {
            return;
        }
        bedRepository.saveAll(List.of(
                bed("ICU", "ICU-01", BedType.ICU, BedStatus.MAINTENANCE),
                bed("ICU", "ICU-02", BedType.ICU, BedStatus.VACANT),
                bed("ICU", "ICU-03", BedType.ICU, BedStatus.VACANT),
                bed("ICU", "ICU-04", BedType.ICU, BedStatus.VACANT),
                bed("EMER", "EMR-01", BedType.EMERGENCY, BedStatus.VACANT),
                bed("EMER", "EMR-02", BedType.EMERGENCY, BedStatus.VACANT),
                bed("EMER", "EMR-03", BedType.EMERGENCY, BedStatus.VACANT),
                bed("CARD", "CARD-01", BedType.GENERAL, BedStatus.VACANT),
                bed("CARD", "CARD-02", BedType.GENERAL, BedStatus.VACANT),
                bed("CARD", "CARD-03", BedType.PRIVATE, BedStatus.VACANT),
                bed("GMED", "GEN-01", BedType.GENERAL, BedStatus.VACANT),
                bed("GMED", "GEN-02", BedType.GENERAL, BedStatus.VACANT),
                bed("GMED", "GEN-03", BedType.GENERAL, BedStatus.VACANT),
                bed("PEDI", "PED-01", BedType.GENERAL, BedStatus.VACANT),
                bed("PEDI", "PED-02", BedType.GENERAL, BedStatus.VACANT),
                bed("ORTH", "ORT-01", BedType.PRIVATE, BedStatus.VACANT),
                bed("ORTH", "ORT-02", BedType.GENERAL, BedStatus.VACANT)));
        log.info("Seeded 17 beds");
    }

    /**
     * Demonstrates the real allocation engine at boot: each call runs the Strategy
     * (+ Factory) that picks the bed, occupies it, and creates the Admission row.
     */
    private void seedAdmissions() {
        if (admissionRepository.count() > 0 || bedRepository.count() == 0) {
            return;
        }
        Long icuId = departmentByCode("ICU").getId();
        Long cardId = departmentByCode("CARD").getId();
        Long gmedId = departmentByCode("GMED").getId();

        int allocated = 0;
        allocated += tryAllocate("MRN-000005", BedType.ICU, icuId);       // George Thomas -> ICU
        allocated += tryAllocate("MRN-000001", BedType.GENERAL, cardId);  // Rohit Malhotra -> Cardiology
        allocated += tryAllocate("MRN-000007", BedType.GENERAL, gmedId);  // Mohan Kumar -> General Medicine
        log.info("Seeded {} demo admission(s) via the bed allocation engine", allocated);
    }

    private int tryAllocate(String mrn, BedType type, Long departmentId) {
        Patient patient = patientRepository.findAll().stream()
                .filter(p -> p.getMrn().equals(mrn)).findFirst().orElse(null);
        if (patient == null) {
            return 0;
        }
        bedService.allocate(new AllocateBedRequest(patient.getId(), type, departmentId, null));
        return 1;
    }

    private void seedAppointments() {
        if (appointmentRepository.count() > 0 || patientRepository.count() == 0) {
            return;
        }
        appointmentRepository.saveAll(List.of(
                appointment("MRN-000001", "LIC-CARD-001", "CARD",
                        LocalDateTime.now().minusDays(2), AppointmentStatus.COMPLETED, "Chest pain follow-up"),
                appointment("MRN-000002", "LIC-ORTH-001", "ORTH",
                        LocalDateTime.now().plusHours(2), AppointmentStatus.BOOKED, "Knee replacement consult"),
                appointment("MRN-000004", "LIC-NEURO-001", "NEURO",
                        LocalDateTime.now().plusDays(1), AppointmentStatus.BOOKED, "Migraine assessment"),
                appointment("MRN-000006", "LIC-EMER-001", "EMER",
                        LocalDateTime.now().plusHours(4), AppointmentStatus.BOOKED, "Fever & weakness"),
                appointment("MRN-000008", "LIC-CARD-001", "CARD",
                        LocalDateTime.now().plusDays(3), AppointmentStatus.BOOKED, "Palpitations")));
        log.info("Seeded 5 appointments");
    }

    private Appointment appointment(String patientMrn, String doctorLicense, String deptCode,
                                     LocalDateTime scheduledAt, AppointmentStatus status, String reason) {
        Patient patient = patientRepository.findAll().stream()
                .filter(p -> p.getMrn().equals(patientMrn)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing patient " + patientMrn));
        Doctor doctor = doctorRepository.findAll().stream()
                .filter(d -> d.getLicenseNo().equals(doctorLicense)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing doctor " + doctorLicense));
        return Appointment.builder()
                .patient(patient).doctor(doctor).department(departmentByCode(deptCode))
                .scheduledAt(scheduledAt).status(status).reason(reason)
                .build();
    }

    private void seedResources() {
        if (resourceRepository.count() > 0) {
            return;
        }
        resourceRepository.saveAll(List.of(
                resource("Standard Wheelchair", ResourceType.WHEELCHAIR, 30, 22, 8),
                resource("Ventilator Unit", ResourceType.VENTILATOR, 12, 3, 4),
                resource("Oxygen Cylinder D-Type", ResourceType.OXYGEN_CYLINDER, 60, 45, 15),
                resource("Oxygen Cylinder Portable", ResourceType.OXYGEN_CYLINDER, 20, 2, 6),
                resource("Ambulance", ResourceType.AMBULANCE, 6, 4, 2),
                resource("Defibrillator", ResourceType.EQUIPMENT, 10, 0, 2),
                resource("Infusion Pump", ResourceType.EQUIPMENT, 25, 18, 5)));
        log.info("Seeded 7 resources");
    }

    private Resource resource(String name, ResourceType type, int total, int available, int threshold) {
        var status = available <= 0
                ? com.sharp.modules.resource.ResourceStatus.OUT_OF_STOCK
                : available <= threshold
                        ? com.sharp.modules.resource.ResourceStatus.LOW
                        : com.sharp.modules.resource.ResourceStatus.AVAILABLE;
        return Resource.builder()
                .name(name).type(type).totalQuantity(total).availableQuantity(available)
                .lowStockThreshold(threshold).status(status)
                .build();
    }

    private Bed bed(String deptCode, String bedNumber, BedType type, BedStatus status) {
        return Bed.builder()
                .department(departmentByCode(deptCode))
                .bedNumber(bedNumber)
                .bedType(type)
                .status(status)
                .build();
    }

    private Department departmentByCode(String code) {
        return departmentRepository.findAll().stream()
                .filter(d -> d.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing department " + code));
    }

    private Department dept(String name, String code, String desc, int floor, int capacity) {
        return Department.builder().name(name).code(code).description(desc).floor(floor).capacity(capacity).build();
    }

    private Doctor doctor(String fullName, String email, Long userId, String deptCode,
                          String specialization, String licenseNo, DoctorAvailability availability, int maxDaily) {
        Department department = departmentRepository.findAll().stream()
                .filter(d -> d.getCode().equals(deptCode))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing department " + deptCode));
        return Doctor.builder()
                .fullName(fullName).email(email).userId(userId).department(department)
                .specialization(specialization).licenseNo(licenseNo)
                .availability(availability).maxDailyPatients(maxDaily)
                .build();
    }

    private Patient patient(String mrn, String fullName, LocalDate dob, Gender gender, String bloodGroup, String phone) {
        return Patient.builder()
                .mrn(mrn).fullName(fullName).dateOfBirth(dob).gender(gender)
                .bloodGroup(bloodGroup).phone(phone).active(true)
                .build();
    }

    private String describe(RoleName name) {
        return switch (name) {
            case ADMIN -> "Full platform administration";
            case DOCTOR -> "Clinical staff";
            case NURSE -> "Ward & bedside care";
            case RECEPTIONIST -> "Front desk, registration, appointments";
            case PHARMACIST -> "Resource & pharmacy management";
            case PATIENT -> "Patient self-service";
        };
    }
}
