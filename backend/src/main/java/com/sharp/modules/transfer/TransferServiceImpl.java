package com.sharp.modules.transfer;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.common.security.CurrentUser;
import com.sharp.modules.admission.Admission;
import com.sharp.modules.admission.AdmissionRepository;
import com.sharp.modules.admission.AdmissionStatus;
import com.sharp.modules.bed.Bed;
import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedStatus;
import com.sharp.modules.bed.BedUnavailableException;
import com.sharp.modules.transfer.dto.TransferRequest;
import com.sharp.modules.transfer.dto.TransferResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transferRepository;
    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;
    private final TransferMapper mapper;

    @Override
    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        Admission admission = admissionRepository.findById(request.admissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Admission", "id", request.admissionId()));
        if (admission.getStatus() != AdmissionStatus.ADMITTED) {
            throw new BusinessRuleException("Only an active admission can be transferred");
        }

        Bed toBed = bedRepository.findById(request.toBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed", "id", request.toBedId()));
        if (toBed.getStatus() != BedStatus.VACANT) {
            throw new BedUnavailableException("Target bed is not vacant");
        }

        Bed fromBed = admission.getBed();
        var fromDepartment = admission.getDepartment();

        if (fromBed != null) {
            fromBed.setStatus(BedStatus.VACANT);
            bedRepository.save(fromBed);
        }
        toBed.setStatus(BedStatus.OCCUPIED);
        bedRepository.save(toBed);

        admission.setBed(toBed);
        admission.setDepartment(toBed.getDepartment());
        admissionRepository.save(admission);

        Transfer transfer = transferRepository.save(Transfer.builder()
                .admission(admission)
                .fromDepartment(fromDepartment)
                .toDepartment(toBed.getDepartment())
                .fromBed(fromBed)
                .toBed(toBed)
                .reason(request.reason())
                .initiatedBy(CurrentUser.id())
                .build());

        return mapper.toResponse(transfer);
    }

    @Override
    public List<TransferResponse> listByAdmission(Long admissionId) {
        return transferRepository.findByAdmissionIdOrderByTransferredAtDesc(admissionId).stream()
                .map(mapper::toResponse)
                .toList();
    }
}
