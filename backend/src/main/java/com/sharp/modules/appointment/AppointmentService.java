package com.sharp.modules.appointment;

import com.sharp.modules.appointment.dto.AppointmentRequest;
import com.sharp.modules.appointment.dto.AppointmentResponse;
import com.sharp.modules.appointment.dto.RescheduleRequest;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AppointmentService {

    Page<AppointmentResponse> list(Long doctorId, Long patientId, LocalDate date,
                                    AppointmentStatus status, Pageable pageable);

    AppointmentResponse get(Long id);

    AppointmentResponse book(AppointmentRequest request);

    AppointmentResponse reschedule(Long id, RescheduleRequest request);

    AppointmentResponse cancel(Long id);

    List<AppointmentResponse> today();

    List<AppointmentResponse> doctorCalendar(Long doctorId);
}
