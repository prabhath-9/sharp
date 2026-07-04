package com.sharp.modules.emergency;

import com.sharp.common.response.ApiResponse;
import com.sharp.modules.emergency.dto.AssignDoctorRequest;
import com.sharp.modules.emergency.dto.EmergencyRegisterRequest;
import com.sharp.modules.emergency.dto.EmergencyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/emergency")
@RequiredArgsConstructor
@Tag(name = "Emergency", description = "Emergency triage and the live priority queue")
@PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','RECEPTIONIST')")
public class EmergencyController {

    private final EmergencyService emergencyService;

    @PostMapping
    @Operation(summary = "Register and auto-triage a new emergency case")
    public ResponseEntity<ApiResponse<EmergencyResponse>> register(
            @Valid @RequestBody EmergencyRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Emergency case registered", emergencyService.register(request)));
    }

    @GetMapping("/queue")
    @Operation(summary = "Live priority queue: WAITING cases ordered highest-priority first")
    public ApiResponse<List<EmergencyResponse>> queue() {
        return ApiResponse.ok(emergencyService.queue());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an emergency case by id")
    public ApiResponse<EmergencyResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(emergencyService.get(id));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign a doctor to an emergency case")
    public ApiResponse<EmergencyResponse> assign(@PathVariable Long id, @Valid @RequestBody AssignDoctorRequest request) {
        return ApiResponse.ok("Doctor assigned", emergencyService.assignDoctor(id, request.doctorId()));
    }

    @PatchMapping("/{id}/resolve")
    @Operation(summary = "Mark an emergency case as resolved")
    public ApiResponse<EmergencyResponse> resolve(@PathVariable Long id) {
        return ApiResponse.ok("Case resolved", emergencyService.resolve(id));
    }

    @PostMapping("/recompute")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Manually trigger a priority recompute (ADMIN) — normally runs every minute")
    public ApiResponse<Integer> recompute() {
        return ApiResponse.ok("Priorities recomputed", emergencyService.recomputeWaiting());
    }
}
