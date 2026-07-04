package com.sharp.modules.analytics;

import com.sharp.modules.admission.AdmissionRepository;
import com.sharp.modules.analytics.dto.AdmissionTrendPoint;
import com.sharp.modules.analytics.dto.DashboardOverview;
import com.sharp.modules.analytics.dto.DepartmentLoad;
import com.sharp.modules.analytics.dto.DepartmentLoadDetail;
import com.sharp.modules.analytics.dto.DoctorWorkloadSummary;
import com.sharp.modules.analytics.dto.GenderCount;
import com.sharp.modules.analytics.dto.PatientTrendPoint;
import com.sharp.modules.analytics.dto.RecentPatient;
import com.sharp.modules.analytics.dto.ResourceUtilization;
import com.sharp.modules.analytics.dto.SeverityWaitingTime;
import com.sharp.modules.analytics.dto.WaitingTimeStats;
import com.sharp.modules.appointment.AppointmentRepository;
import com.sharp.modules.appointment.AppointmentStatus;
import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedStatus;
import com.sharp.modules.department.DepartmentRepository;
import com.sharp.modules.doctor.DoctorAvailability;
import com.sharp.modules.doctor.DoctorRepository;
import com.sharp.modules.emergency.EmergencyCase;
import com.sharp.modules.emergency.EmergencyCaseRepository;
import com.sharp.modules.emergency.EmergencyStatus;
import com.sharp.modules.emergency.Severity;
import com.sharp.modules.patient.Gender;
import com.sharp.modules.patient.Patient;
import com.sharp.modules.patient.PatientRepository;
import com.sharp.modules.resource.Resource;
import com.sharp.modules.resource.ResourceRepository;
import com.sharp.modules.resource.ResourceType;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final int TREND_DAYS = 7;

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final BedRepository bedRepository;
    private final AppointmentRepository appointmentRepository;
    private final EmergencyCaseRepository emergencyCaseRepository;
    private final ResourceRepository resourceRepository;
    private final AdmissionRepository admissionRepository;

    @Override
    public DashboardOverview overview() {
        return new DashboardOverview(
                patientRepository.count(),
                patientRepository.countByActiveTrue(),
                doctorRepository.count(),
                doctorRepository.countByAvailability(DoctorAvailability.AVAILABLE),
                doctorRepository.countByAvailability(DoctorAvailability.BUSY),
                doctorRepository.countByAvailability(DoctorAvailability.ON_LEAVE),
                doctorRepository.countByAvailability(DoctorAvailability.OFF_DUTY),
                departmentRepository.count(),
                doctorsByDepartment(),
                patientsByGender(),
                patientTrend(TREND_DAYS),
                recentPatients());
    }

    @Override
    public List<PatientTrendPoint> patientTrend(int days) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);

        Map<LocalDate, Long> byDay = new TreeMap<>();
        for (int i = 0; i < days; i++) {
            byDay.put(start.plusDays(i), 0L);
        }

        List<Patient> recent = patientRepository.findByCreatedAtAfter(start.atStartOfDay());
        Map<LocalDate, Long> counted = recent.stream()
                .collect(Collectors.groupingBy(p -> p.getCreatedAt().toLocalDate(), Collectors.counting()));
        byDay.putAll(counted);

        return byDay.entrySet().stream().map(e -> new PatientTrendPoint(e.getKey(), e.getValue())).toList();
    }

    @Override
    public List<DoctorWorkloadSummary> doctorWorkload() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        return doctorRepository.findAll().stream()
                .map(d -> {
                    long load = appointmentRepository.countByDoctorIdAndScheduledAtBetweenAndStatusNot(
                            d.getId(), start, end, AppointmentStatus.CANCELLED);
                    double percent = d.getMaxDailyPatients() == 0 ? 0 : (load * 100.0) / d.getMaxDailyPatients();
                    return new DoctorWorkloadSummary(d.getId(), d.getFullName(), d.getDepartment().getName(),
                            d.getAvailability(), (int) load, d.getMaxDailyPatients(), percent);
                })
                .sorted(Comparator.comparing(DoctorWorkloadSummary::fullName))
                .toList();
    }

    @Override
    public List<DepartmentLoadDetail> departmentLoad() {
        return departmentRepository.findAll().stream()
                .map(dept -> {
                    long doctorCount = doctorRepository.countByDepartmentId(dept.getId());
                    long bedTotal = bedRepository.countByDepartmentId(dept.getId());
                    long bedOccupied = bedRepository.countByDepartmentIdAndStatus(dept.getId(), BedStatus.OCCUPIED);
                    double occupancy = bedTotal == 0 ? 0 : (bedOccupied * 100.0) / bedTotal;
                    return new DepartmentLoadDetail(dept.getId(), dept.getName(), doctorCount, bedTotal, bedOccupied, occupancy);
                })
                .sorted(Comparator.comparing(DepartmentLoadDetail::name))
                .toList();
    }

    @Override
    public WaitingTimeStats waitingTime() {
        List<EmergencyCase> waiting = emergencyCaseRepository.findByStatus(EmergencyStatus.WAITING);
        double currentAverage = waiting.stream()
                .mapToLong(c -> Duration.between(c.getArrivalTime(), LocalDateTime.now()).toMinutes())
                .average().orElse(0);

        List<EmergencyCase> resolved = emergencyCaseRepository.findByStatus(EmergencyStatus.RESOLVED);
        Map<Severity, List<EmergencyCase>> bySeverity = resolved.stream()
                .collect(Collectors.groupingBy(EmergencyCase::getSeverity));

        List<SeverityWaitingTime> breakdown = Arrays.stream(Severity.values())
                .map(sev -> {
                    List<EmergencyCase> cases = bySeverity.getOrDefault(sev, List.of());
                    double avg = cases.stream()
                            .mapToLong(c -> Duration.between(c.getArrivalTime(), c.getResolvedAt()).toMinutes())
                            .average().orElse(0);
                    return new SeverityWaitingTime(sev, avg, cases.size());
                })
                .toList();

        return new WaitingTimeStats(currentAverage, waiting.size(), breakdown);
    }

    @Override
    public List<ResourceUtilization> resourceUtilization() {
        List<Resource> all = resourceRepository.findAll();
        Map<ResourceType, List<Resource>> byType = all.stream().collect(Collectors.groupingBy(Resource::getType));

        return Arrays.stream(ResourceType.values())
                .map(type -> {
                    List<Resource> resources = byType.getOrDefault(type, List.of());
                    int total = resources.stream().mapToInt(Resource::getTotalQuantity).sum();
                    int available = resources.stream().mapToInt(Resource::getAvailableQuantity).sum();
                    double utilization = total == 0 ? 0 : ((total - available) * 100.0) / total;
                    return new ResourceUtilization(type, total, available, utilization);
                })
                .toList();
    }

    @Override
    public List<AdmissionTrendPoint> admissionDischargeTrend(int days) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);

        Map<LocalDate, Long> admissionsByDay = admissionRepository.findByAdmittedAtAfter(start.atStartOfDay()).stream()
                .collect(Collectors.groupingBy(a -> a.getAdmittedAt().toLocalDate(), Collectors.counting()));
        Map<LocalDate, Long> dischargesByDay = admissionRepository.findByDischargedAtAfter(start.atStartOfDay()).stream()
                .collect(Collectors.groupingBy(a -> a.getDischargedAt().toLocalDate(), Collectors.counting()));

        Map<LocalDate, AdmissionTrendPoint> merged = new TreeMap<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = start.plusDays(i);
            merged.put(date, new AdmissionTrendPoint(date,
                    admissionsByDay.getOrDefault(date, 0L), dischargesByDay.getOrDefault(date, 0L)));
        }
        return List.copyOf(merged.values());
    }

    /** Streams + groupingBy/counting over the in-memory doctor list (small, demo-scale). */
    private List<DepartmentLoad> doctorsByDepartment() {
        Map<String, Long> counts = doctorRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        d -> d.getDepartment().getName(),
                        Collectors.counting()));
        return counts.entrySet().stream()
                .map(e -> new DepartmentLoad(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(DepartmentLoad::departmentName))
                .toList();
    }

    private List<GenderCount> patientsByGender() {
        return Arrays.stream(Gender.values())
                .map(g -> new GenderCount(g.name(), patientRepository.countByGender(g)))
                .toList();
    }

    private List<RecentPatient> recentPatients() {
        return patientRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(p -> new RecentPatient(p.getId(), p.getMrn(), p.getFullName(),
                        p.getGender().name(), p.getCreatedAt()))
                .toList();
    }
}
