package com.sharp.modules.emergency;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.modules.doctor.Doctor;
import com.sharp.modules.doctor.DoctorRepository;
import com.sharp.modules.emergency.dto.EmergencyRegisterRequest;
import com.sharp.modules.emergency.dto.EmergencyResponse;
import com.sharp.modules.emergency.engine.PriorityCalculator;
import com.sharp.modules.emergency.event.EmergencyAssignedEvent;
import com.sharp.modules.emergency.event.EmergencyRegisteredEvent;
import com.sharp.modules.patient.Patient;
import com.sharp.modules.patient.PatientRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmergencyServiceImpl implements EmergencyService {

    private final EmergencyCaseRepository emergencyCaseRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PriorityCalculator priorityCalculator;
    private final EmergencyMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public EmergencyResponse register(EmergencyRegisterRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.patientId()));

        Integer age = ageOf(patient);
        double score = priorityCalculator.calculate(request.severity(), age, request.emergencyType(), 0);

        EmergencyCase saved = emergencyCaseRepository.save(EmergencyCase.builder()
                .patient(patient)
                .severity(request.severity())
                .emergencyType(request.emergencyType())
                .ageSnapshot(age)
                .priorityScore(score)
                .status(EmergencyStatus.WAITING)
                .arrivalTime(LocalDateTime.now())
                .build());

        eventPublisher.publishEvent(new EmergencyRegisteredEvent(
                saved.getId(), patient.getFullName(), saved.getSeverity(), saved.getEmergencyType()));

        return mapper.toResponse(saved);
    }

    /**
     * Assembles the live triage board using a {@link PriorityQueue}: cases are
     * offered in with a Comparator over their freshly-computed score (so waiting
     * time counts even between scheduled recomputes), then drained in order.
     */
    @Override
    public List<EmergencyResponse> queue() {
        List<EmergencyCase> waiting = emergencyCaseRepository.findByStatus(EmergencyStatus.WAITING);

        Comparator<EmergencyCase> byLiveScoreThenArrival = Comparator
                .comparingDouble(this::liveScore).reversed()
                .thenComparing(EmergencyCase::getArrivalTime);

        PriorityQueue<EmergencyCase> queue = new PriorityQueue<>(
                Math.max(waiting.size(), 1), byLiveScoreThenArrival);
        for (EmergencyCase c : waiting) {
            c.setPriorityScore(liveScore(c)); // reflect live waiting time in the response, not persisted here
            queue.offer(c);
        }

        List<EmergencyResponse> ordered = new ArrayList<>(queue.size());
        while (!queue.isEmpty()) {
            ordered.add(mapper.toResponse(queue.poll()));
        }
        return ordered;
    }

    @Override
    public EmergencyResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "ASSIGN_DOCTOR", entityType = "EMERGENCY_CASE")
    public EmergencyResponse assignDoctor(Long id, Long doctorId) {
        EmergencyCase emergencyCase = find(id);
        if (emergencyCase.getStatus() == EmergencyStatus.RESOLVED) {
            throw new BusinessRuleException("Cannot assign a doctor to a resolved case");
        }
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctorId));

        emergencyCase.setAssignedDoctor(doctor);
        emergencyCase.setStatus(EmergencyStatus.IN_TREATMENT);
        emergencyCaseRepository.save(emergencyCase);

        eventPublisher.publishEvent(new EmergencyAssignedEvent(
                emergencyCase.getId(), emergencyCase.getPatient().getFullName(),
                doctor.getId(), doctor.getUserId()));

        return mapper.toResponse(emergencyCase);
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "RESOLVE", entityType = "EMERGENCY_CASE")
    public EmergencyResponse resolve(Long id) {
        EmergencyCase emergencyCase = find(id);
        emergencyCase.setStatus(EmergencyStatus.RESOLVED);
        emergencyCase.setResolvedAt(LocalDateTime.now());
        return mapper.toResponse(emergencyCaseRepository.save(emergencyCase));
    }

    /**
     * Re-scores every WAITING case against its current wait time. Synchronized so
     * the periodic scheduler and a manual admin trigger never race each other.
     */
    @Override
    @Transactional
    public synchronized int recomputeWaiting() {
        List<EmergencyCase> waiting = emergencyCaseRepository.findByStatus(EmergencyStatus.WAITING);
        for (EmergencyCase c : waiting) {
            c.setPriorityScore(liveScore(c));
        }
        emergencyCaseRepository.saveAll(waiting);
        log.info("Recomputed priority for {} waiting emergency case(s)", waiting.size());
        return waiting.size();
    }

    private double liveScore(EmergencyCase c) {
        long waitingMinutes = Duration.between(c.getArrivalTime(), LocalDateTime.now()).toMinutes();
        return priorityCalculator.calculate(c.getSeverity(), c.getAgeSnapshot(), c.getEmergencyType(),
                Math.max(waitingMinutes, 0));
    }

    private Integer ageOf(Patient patient) {
        if (patient.getDateOfBirth() == null) {
            return null;
        }
        return Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears();
    }

    private EmergencyCase find(Long id) {
        return emergencyCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmergencyCase", "id", id));
    }
}
