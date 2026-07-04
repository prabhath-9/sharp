package com.sharp.modules.doctor;

import com.sharp.common.response.ApiResponse;
import com.sharp.common.response.PageResponse;
import com.sharp.modules.doctor.dto.AvailabilityRequest;
import com.sharp.modules.doctor.dto.DoctorRequest;
import com.sharp.modules.doctor.dto.DoctorResponse;
import com.sharp.modules.doctor.dto.DoctorWorkload;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Doctor profiles, availability and workload")
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    @Operation(summary = "List doctors (search, filter by department/availability, pagination)")
    public ApiResponse<PageResponse<DoctorResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) DoctorAvailability availability,
            @PageableDefault(size = 10, sort = "fullName") Pageable pageable) {
        return ApiResponse.ok(PageResponse.from(
                doctorService.list(search, departmentId, availability, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a doctor by id")
    public ApiResponse<DoctorResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(doctorService.get(id));
    }

    @GetMapping("/{id}/workload")
    @Operation(summary = "Get a doctor's workload snapshot")
    public ApiResponse<DoctorWorkload> workload(@PathVariable Long id) {
        return ApiResponse.ok(doctorService.workload(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a doctor (ADMIN)")
    public ResponseEntity<ApiResponse<DoctorResponse>> create(@Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Doctor created", doctorService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a doctor (ADMIN)")
    public ApiResponse<DoctorResponse> update(@PathVariable Long id, @Valid @RequestBody DoctorRequest request) {
        return ApiResponse.ok("Doctor updated", doctorService.update(id, request));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    @Operation(summary = "Update a doctor's availability (ADMIN, DOCTOR)")
    public ApiResponse<DoctorResponse> updateAvailability(
            @PathVariable Long id, @Valid @RequestBody AvailabilityRequest request) {
        return ApiResponse.ok("Availability updated", doctorService.updateAvailability(id, request.availability()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a doctor (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
