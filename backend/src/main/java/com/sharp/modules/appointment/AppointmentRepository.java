package com.sharp.modules.appointment;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {

    boolean existsByDoctorIdAndScheduledAtAndStatusIn(
            Long doctorId, LocalDateTime scheduledAt, List<AppointmentStatus> statuses);

    boolean existsByDoctorIdAndScheduledAtAndStatusInAndIdNot(
            Long doctorId, LocalDateTime scheduledAt, List<AppointmentStatus> statuses, Long excludedId);

    List<Appointment> findByScheduledAtBetweenAndStatusNotOrderByScheduledAt(
            LocalDateTime start, LocalDateTime end, AppointmentStatus excludedStatus);

    List<Appointment> findByDoctorIdAndStatusNotOrderByScheduledAt(
            Long doctorId, AppointmentStatus excludedStatus);

    long countByDoctorIdAndScheduledAtBetweenAndStatusNot(
            Long doctorId, LocalDateTime start, LocalDateTime end, AppointmentStatus excludedStatus);
}
