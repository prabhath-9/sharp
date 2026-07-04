package com.sharp.modules.admission;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.modules.admission.dto.AdmissionResponse;
import com.sharp.modules.bed.Bed;
import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedStatus;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdmissionServiceImpl implements AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;
    private final AdmissionMapper mapper;

    @Override
    public Page<AdmissionResponse> list(AdmissionStatus status, Long patientId, Pageable pageable) {
        Specification<Admission> spec = Specification.allOf(
                AdmissionSpecifications.hasStatus(status),
                AdmissionSpecifications.forPatient(patientId));
        return admissionRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    public AdmissionResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "DISCHARGE", entityType = "ADMISSION")
    public AdmissionResponse discharge(Long id) {
        Admission admission = find(id);
        if (admission.getStatus() == AdmissionStatus.DISCHARGED) {
            throw new BusinessRuleException("Admission is already discharged");
        }
        admission.setStatus(AdmissionStatus.DISCHARGED);
        admission.setDischargedAt(LocalDateTime.now());
        admissionRepository.save(admission);

        if (admission.getBed() != null) {
            Bed bed = admission.getBed();
            bed.setStatus(BedStatus.VACANT);
            bedRepository.save(bed);
        }
        return mapper.toResponse(admission);
    }

    private Admission find(Long id) {
        return admissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission", "id", id));
    }
}
