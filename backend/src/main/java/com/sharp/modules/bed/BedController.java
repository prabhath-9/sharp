package com.sharp.modules.bed;

import com.sharp.common.response.ApiResponse;
import com.sharp.common.response.PageResponse;
import com.sharp.modules.bed.dto.AllocateBedRequest;
import com.sharp.modules.bed.dto.AllocationResponse;
import com.sharp.modules.bed.dto.BedRequest;
import com.sharp.modules.bed.dto.BedResponse;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/beds")
@RequiredArgsConstructor
@Tag(name = "Beds", description = "Bed inventory and smart allocation")
public class BedController {

    private final BedService bedService;

    @GetMapping
    @Operation(summary = "List beds (filter by department/type/status, pagination)")
    public ApiResponse<PageResponse<BedResponse>> list(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) BedType type,
            @RequestParam(required = false) BedStatus status,
            @PageableDefault(size = 20, sort = "bedNumber") Pageable pageable) {
        return ApiResponse.ok(PageResponse.from(bedService.list(departmentId, type, status, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a bed by id")
    public ApiResponse<BedResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(bedService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register a new bed (ADMIN)")
    public ResponseEntity<ApiResponse<BedResponse>> create(@Valid @RequestBody BedRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Bed created", bedService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a bed (ADMIN)")
    public ApiResponse<BedResponse> update(@PathVariable Long id, @Valid @RequestBody BedRequest request) {
        return ApiResponse.ok("Bed updated", bedService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a vacant bed (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bedService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/allocate")
    @PreAuthorize("hasAnyRole('ADMIN','NURSE','RECEPTIONIST','DOCTOR')")
    @Operation(summary = "Smart-allocate the best vacant bed for a patient and admit them")
    public ResponseEntity<ApiResponse<AllocationResponse>> allocate(@Valid @RequestBody AllocateBedRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Bed allocated", bedService.allocate(request)));
    }

    @PostMapping("/{id}/release")
    @PreAuthorize("hasAnyRole('ADMIN','NURSE','RECEPTIONIST')")
    @Operation(summary = "Release a bed (discharges its active admission, if any)")
    public ApiResponse<BedResponse> release(@PathVariable Long id) {
        return ApiResponse.ok("Bed released", bedService.release(id));
    }
}
