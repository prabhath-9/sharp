package com.sharp.modules.transfer;

import com.sharp.common.response.ApiResponse;
import com.sharp.modules.transfer.dto.TransferRequest;
import com.sharp.modules.transfer.dto.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "Inter-bed / inter-department patient transfers")
@PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @Operation(summary = "Transfer an admitted patient to a different bed")
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Patient transferred", transferService.transfer(request)));
    }

    @GetMapping
    @Operation(summary = "List transfer history for an admission")
    public ApiResponse<List<TransferResponse>> listByAdmission(@RequestParam Long admissionId) {
        return ApiResponse.ok(transferService.listByAdmission(admissionId));
    }
}
