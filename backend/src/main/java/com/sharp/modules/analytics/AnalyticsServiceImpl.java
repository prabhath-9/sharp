package com.sharp.modules.analytics;

import com.sharp.modules.analytics.dto.DashboardOverview;
import com.sharp.modules.analytics.dto.DepartmentLoad;
import com.sharp.modules.analytics.dto.GenderCount;
import com.sharp.modules.analytics.dto.PatientTrendPoint;
import com.sharp.modules.analytics.dto.RecentPatient;
import com.sharp.modules.department.DepartmentRepository;
import com.sharp.modules.doctor.DoctorAvailability;
import com.sharp.modules.doctor.DoctorRepository;
import com.sharp.modules.patient.Gender;
import com.sharp.modules.patient.Patient;
import com.sharp.modules.patient.PatientRepository;
import java.time.LocalDate;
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
                newPatientTrend(),
                recentPatients());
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

    /**
     * Last {@value #TREND_DAYS} days of new-patient registrations, bucketed by day.
     * TreeMap keeps the series naturally sorted for the chart without a separate sort step.
     */
    private List<PatientTrendPoint> newPatientTrend() {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(TREND_DAYS - 1);

        Map<LocalDate, Long> byDay = new TreeMap<>();
        for (int i = 0; i < TREND_DAYS; i++) {
            byDay.put(start.plusDays(i), 0L);
        }

        List<Patient> recent = patientRepository.findByCreatedAtAfter(start.atStartOfDay());
        Map<LocalDate, Long> counted = recent.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCreatedAt().toLocalDate(),
                        Collectors.counting()));
        byDay.putAll(counted);

        return byDay.entrySet().stream()
                .map(e -> new PatientTrendPoint(e.getKey(), e.getValue()))
                .toList();
    }

    private List<RecentPatient> recentPatients() {
        return patientRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(p -> new RecentPatient(p.getId(), p.getMrn(), p.getFullName(),
                        p.getGender().name(), p.getCreatedAt()))
                .toList();
    }
}
