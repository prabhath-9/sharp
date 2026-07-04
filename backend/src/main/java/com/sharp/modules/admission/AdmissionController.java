package com.sharp.modules.admission;

import com.sharp.common.response.ApiResponse;
import com.sharp.common.response.PageResponse;
import com.sharp.modules.admission.dto.AdmissionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admissions")
@RequiredArgsConstructor
@Tag(name = "Admissions", description = "Inpatient admissions and discharge")
public class AdmissionController {

    private final AdmissionService admissionService;

    @GetMapping
    @Operation(summary = "List admissions (filter by status/patient, pagination)")
    public ApiResponse<PageResponse<AdmissionResponse>> list(
            @RequestParam(required = false) AdmissionStatus status,
            @RequestParam(required = false) Long patientId,
            @PageableDefault(size = 20, sort = "admittedAt") Pageable pageable) {
        return ApiResponse.ok(PageResponse.from(admissionService.list(status, patientId, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an admission by id")
    public ApiResponse<AdmissionResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(admissionService.get(id));
    }

    @PatchMapping("/{id}/discharge")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    @Operation(summary = "Discharge a patient and free their bed")
    public ApiResponse<AdmissionResponse> discharge(@PathVariable Long id) {
        return ApiResponse.ok("Patient discharged", admissionService.discharge(id));
    }
}
