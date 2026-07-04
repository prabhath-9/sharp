package com.sharp.modules.transfer;

import com.sharp.modules.transfer.dto.TransferRequest;
import com.sharp.modules.transfer.dto.TransferResponse;
import java.util.List;

public interface TransferService {

    TransferResponse transfer(TransferRequest request);

    List<TransferResponse> listByAdmission(Long admissionId);
}
