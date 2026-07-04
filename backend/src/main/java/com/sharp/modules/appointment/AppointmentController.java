package com.sharp.modules.appointment;

import com.sharp.common.response.ApiResponse;
import com.sharp.common.response.PageResponse;
import com.sharp.modules.appointment.dto.AppointmentRequest;
import com.sharp.modules.appointment.dto.AppointmentResponse;
import com.sharp.modules.appointment.dto.RescheduleRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Booking, rescheduling and doctor calendars")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    @Operation(summary = "List appointments (filter by doctor/patient/date/status, pagination)")
    public ApiResponse<PageResponse<AppointmentResponse>> list(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) AppointmentStatus status,
            @PageableDefault(size = 20, sort = "scheduledAt") Pageable pageable) {
        return ApiResponse.ok(PageResponse.from(
                appointmentService.list(doctorId, patientId, date, status, pageable)));
    }

    @GetMapping("/today")
    @Operation(summary = "Today's schedule, chronological, excluding cancelled")
    public ApiResponse<List<AppointmentResponse>> today() {
        return ApiResponse.ok(appointmentService.today());
    }

    @GetMapping("/doctor/{doctorId}/calendar")
    @Operation(summary = "A doctor's full upcoming/past calendar, excluding cancelled")
    public ApiResponse<List<AppointmentResponse>> doctorCalendar(@PathVariable Long doctorId) {
        return ApiResponse.ok(appointmentService.doctorCalendar(doctorId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an appointment by id")
    public ApiResponse<AppointmentResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(appointmentService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR')")
    @Operation(summary = "Book an appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(@Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Appointment booked", appointmentService.book(request)));
    }

    @PutMapping("/{id}/reschedule")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR')")
    @Operation(summary = "Reschedule an appointment")
    public ApiResponse<AppointmentResponse> reschedule(@PathVariable Long id, @Valid @RequestBody RescheduleRequest request) {
        return ApiResponse.ok("Appointment rescheduled", appointmentService.reschedule(id, request));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR')")
    @Operation(summary = "Cancel an appointment")
    public ApiResponse<AppointmentResponse> cancel(@PathVariable Long id) {
        return ApiResponse.ok("Appointment cancelled", appointmentService.cancel(id));
    }
}
