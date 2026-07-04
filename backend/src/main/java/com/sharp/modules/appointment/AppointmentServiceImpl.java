package com.sharp.modules.appointment;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.modules.appointment.dto.AppointmentRequest;
import com.sharp.modules.appointment.dto.AppointmentResponse;
import com.sharp.modules.appointment.dto.RescheduleRequest;
import com.sharp.modules.department.Department;
import com.sharp.modules.department.DepartmentRepository;
import com.sharp.modules.doctor.Doctor;
import com.sharp.modules.doctor.DoctorRepository;
import com.sharp.modules.patient.Patient;
import com.sharp.modules.patient.PatientRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppointmentServiceImpl implements AppointmentService {

    private static final List<AppointmentStatus> ACTIVE_STATUSES =
            List.of(AppointmentStatus.BOOKED, AppointmentStatus.RESCHEDULED);

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentMapper mapper;

    @Override
    public Page<AppointmentResponse> list(Long doctorId, Long patientId, LocalDate date,
                                           AppointmentStatus status, Pageable pageable) {
        Specification<Appointment> spec = Specification.allOf(
                AppointmentSpecifications.forDoctor(doctorId),
                AppointmentSpecifications.forPatient(patientId),
                AppointmentSpecifications.onDate(date),
                AppointmentSpecifications.hasStatus(status));
        return appointmentRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    public AppointmentResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    @Transactional
    public AppointmentResponse book(AppointmentRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.patientId()));
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.doctorId()));
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.departmentId()));

        assertDoctorFree(request.doctorId(), request.scheduledAt(), null);

        Appointment saved = appointmentRepository.save(Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .department(department)
                .scheduledAt(request.scheduledAt())
                .reason(request.reason())
                .status(AppointmentStatus.BOOKED)
                .build());
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AppointmentResponse reschedule(Long id, RescheduleRequest request) {
        Appointment appointment = find(id);
        assertNotFinal(appointment);
        assertDoctorFree(appointment.getDoctor().getId(), request.newScheduledAt(), id);

        appointment.setScheduledAt(request.newScheduledAt());
        appointment.setStatus(AppointmentStatus.RESCHEDULED);
        return mapper.toResponse(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "CANCEL", entityType = "APPOINTMENT")
    public AppointmentResponse cancel(Long id) {
        Appointment appointment = find(id);
        assertNotFinal(appointment);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return mapper.toResponse(appointmentRepository.save(appointment));
    }

    @Override
    public List<AppointmentResponse> today() {
        LocalDate today = LocalDate.now();
        return appointmentRepository
                .findByScheduledAtBetweenAndStatusNotOrderByScheduledAt(
                        today.atStartOfDay(), today.plusDays(1).atStartOfDay(), AppointmentStatus.CANCELLED)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<AppointmentResponse> doctorCalendar(Long doctorId) {
        return appointmentRepository
                .findByDoctorIdAndStatusNotOrderByScheduledAt(doctorId, AppointmentStatus.CANCELLED)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    private void assertDoctorFree(Long doctorId, java.time.LocalDateTime scheduledAt, Long excludingAppointmentId) {
        boolean clash = excludingAppointmentId == null
                ? appointmentRepository.existsByDoctorIdAndScheduledAtAndStatusIn(
                        doctorId, scheduledAt, ACTIVE_STATUSES)
                : appointmentRepository.existsByDoctorIdAndScheduledAtAndStatusInAndIdNot(
                        doctorId, scheduledAt, ACTIVE_STATUSES, excludingAppointmentId);
        if (clash) {
            throw new BusinessRuleException("Doctor already has an appointment at this time");
        }
    }

    private void assertNotFinal(Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot modify a " + appointment.getStatus() + " appointment");
        }
    }

    private Appointment find(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
    }
}
