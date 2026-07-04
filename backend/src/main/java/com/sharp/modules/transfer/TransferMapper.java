package com.sharp.modules.transfer;

import com.sharp.modules.transfer.dto.TransferResponse;
import org.springframework.stereotype.Component;

@Component
public class TransferMapper {

    public TransferResponse toResponse(Transfer t) {
        return new TransferResponse(
                t.getId(),
                t.getAdmission().getId(),
                t.getAdmission().getPatient().getFullName(),
                t.getFromDepartment() != null ? t.getFromDepartment().getName() : null,
                t.getToDepartment().getName(),
                t.getFromBed() != null ? t.getFromBed().getBedNumber() : null,
                t.getToBed() != null ? t.getToBed().getBedNumber() : null,
                t.getReason(),
                t.getTransferredAt());
    }
}
