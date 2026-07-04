package com.sharp.modules.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.modules.appointment.dto.AppointmentRequest;
import com.sharp.modules.appointment.dto.AppointmentResponse;
import com.sharp.modules.appointment.dto.RescheduleRequest;
import com.sharp.modules.department.Department;
import com.sharp.modules.department.DepartmentRepository;
import com.sharp.modules.doctor.Doctor;
import com.sharp.modules.doctor.DoctorRepository;
import com.sharp.modules.patient.Patient;
import com.sharp.modules.patient.PatientRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Verifies the double-booking guard: a doctor cannot hold two active appointments
 * at the exact same instant, but rescheduling an appointment onto its own current
 * slot must not trip on itself (a real bug fixed and verified live in Slice 6).
 *
 * <p>Lenient strictness: the shared fixtures in {@code setUp()} are valid across
 * tests, but not every test path reaches every stub (e.g. a rejected booking never
 * reaches the mapper) — that's a property of the branches under test, not a sign
 * the stubs are wrong.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AppointmentServiceImplTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private AppointmentMapper mapper;

    @InjectMocks
    private AppointmentServiceImpl service;

    private Patient patient;
    private Doctor doctor;
    private Department department;
    private LocalDateTime slot;

    @BeforeEach
    void setUp() {
        patient = Patient.builder().fullName("Test Patient").build();
        patient.setId(1L);
        doctor = Doctor.builder().fullName("Dr. Test").build();
        doctor.setId(2L);
        department = Department.builder().name("Cardiology").build();
        department.setId(3L);
        slot = LocalDateTime.now().plusDays(1);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(department));
        when(mapper.toResponse(any(Appointment.class))).thenReturn(
                new AppointmentResponse(1L, 1L, "Test Patient", 2L, "Dr. Test", 3L, "Cardiology",
                        slot, AppointmentStatus.BOOKED, null, LocalDateTime.now()));
    }

    @Test
    void book_throwsBusinessRuleException_whenDoctorAlreadyBookedAtThatInstant() {
        when(appointmentRepository.existsByDoctorIdAndScheduledAtAndStatusIn(
                2L, slot, List.of(AppointmentStatus.BOOKED, AppointmentStatus.RESCHEDULED)))
                .thenReturn(true);

        AppointmentRequest request = new AppointmentRequest(1L, 2L, 3L, slot, "checkup");

        assertThatThrownBy(() -> service.book(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already has an appointment");
    }

    @Test
    void book_succeeds_whenNoClash() {
        when(appointmentRepository.existsByDoctorIdAndScheduledAtAndStatusIn(
                2L, slot, List.of(AppointmentStatus.BOOKED, AppointmentStatus.RESCHEDULED)))
                .thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        AppointmentResponse response = service.book(new AppointmentRequest(1L, 2L, 3L, slot, "checkup"));

        assertThat(response).isNotNull();
    }

    @Test
    void reschedule_throwsBusinessRuleException_whenClashesWithADifferentAppointment() {
        Appointment existing = Appointment.builder()
                .patient(patient).doctor(doctor).department(department)
                .scheduledAt(slot.minusDays(1)).status(AppointmentStatus.BOOKED).build();
        existing.setId(99L);
        when(appointmentRepository.findById(99L)).thenReturn(Optional.of(existing));
        when(appointmentRepository.existsByDoctorIdAndScheduledAtAndStatusInAndIdNot(
                2L, slot, List.of(AppointmentStatus.BOOKED, AppointmentStatus.RESCHEDULED), 99L))
                .thenReturn(true);

        assertThatThrownBy(() -> service.reschedule(99L, new RescheduleRequest(slot)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void reschedule_succeeds_whenOnlyClashIsTheAppointmentsOwnSlot() {
        Appointment existing = Appointment.builder()
                .patient(patient).doctor(doctor).department(department)
                .scheduledAt(slot).status(AppointmentStatus.BOOKED).build();
        existing.setId(99L);
        when(appointmentRepository.findById(99L)).thenReturn(Optional.of(existing));
        // Excluding its own id, there is no other clash at this slot.
        when(appointmentRepository.existsByDoctorIdAndScheduledAtAndStatusInAndIdNot(
                2L, slot, List.of(AppointmentStatus.BOOKED, AppointmentStatus.RESCHEDULED), 99L))
                .thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        AppointmentResponse response = service.reschedule(99L, new RescheduleRequest(slot));

        assertThat(response).isNotNull();
        assertThat(existing.getStatus()).isEqualTo(AppointmentStatus.RESCHEDULED);
    }

    @Test
    void cancel_throwsBusinessRuleException_whenAlreadyCancelled() {
        Appointment cancelled = Appointment.builder()
                .patient(patient).doctor(doctor).department(department)
                .scheduledAt(slot).status(AppointmentStatus.CANCELLED).build();
        cancelled.setId(5L);
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> service.cancel(5L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("CANCELLED");
    }

    @Test
    void reschedule_throwsBusinessRuleException_onACompletedAppointment() {
        Appointment completed = Appointment.builder()
                .patient(patient).doctor(doctor).department(department)
                .scheduledAt(slot).status(AppointmentStatus.COMPLETED).build();
        completed.setId(6L);
        when(appointmentRepository.findById(6L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> service.reschedule(6L, new RescheduleRequest(slot.plusHours(1))))
                .isInstanceOf(BusinessRuleException.class);
    }
}
