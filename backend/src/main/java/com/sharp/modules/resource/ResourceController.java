package com.sharp.modules.resource;

import com.sharp.common.response.ApiResponse;
import com.sharp.common.response.PageResponse;
import com.sharp.modules.resource.dto.AdjustQuantityRequest;
import com.sharp.modules.resource.dto.ResourceRequest;
import com.sharp.modules.resource.dto.ResourceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
@Tag(name = "Resources", description = "Hospital equipment & supply inventory")
public class ResourceController {

    private final ResourceService resourceService;

    @GetMapping
    @Operation(summary = "List resources (search, filter by type/status, pagination)")
    public ApiResponse<PageResponse<ResourceResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ResourceType type,
            @RequestParam(required = false) ResourceStatus status,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ApiResponse.ok(PageResponse.from(resourceService.list(search, type, status, pageable)));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "List resources currently LOW or OUT_OF_STOCK")
    public ApiResponse<List<ResourceResponse>> lowStock() {
        return ApiResponse.ok(resourceService.lowStock());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a resource by id")
    public ApiResponse<ResourceResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(resourceService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PHARMACIST')")
    @Operation(summary = "Register a new resource (ADMIN, PHARMACIST)")
    public ResponseEntity<ApiResponse<ResourceResponse>> create(@Valid @RequestBody ResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Resource created", resourceService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PHARMACIST')")
    @Operation(summary = "Update a resource (ADMIN, PHARMACIST)")
    public ApiResponse<ResourceResponse> update(@PathVariable Long id, @Valid @RequestBody ResourceRequest request) {
        return ApiResponse.ok("Resource updated", resourceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a resource (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        resourceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/adjust")
    @PreAuthorize("hasAnyRole('ADMIN','PHARMACIST','NURSE')")
    @Operation(summary = "Consume (negative delta) or restock (positive delta) a resource")
    public ApiResponse<ResourceResponse> adjust(@PathVariable Long id, @Valid @RequestBody AdjustQuantityRequest request) {
        return ApiResponse.ok("Quantity adjusted", resourceService.adjust(id, request));
    }
}
