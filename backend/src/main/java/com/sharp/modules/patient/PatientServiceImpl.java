package com.sharp.modules.patient;

import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.modules.audit.Audited;
import com.sharp.modules.patient.dto.PatientRequest;
import com.sharp.modules.patient.dto.PatientResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper mapper;

    @Override
    public Page<PatientResponse> list(String search, Gender gender, Boolean active, Pageable pageable) {
        Specification<Patient> spec = Specification.allOf(
                PatientSpecifications.search(search),
                PatientSpecifications.hasGender(gender),
                PatientSpecifications.isActive(active));
        return patientRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    public PatientResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    @Transactional
    @Audited(action = "CREATE", entityType = "PATIENT")
    public PatientResponse create(PatientRequest request) {
        Patient patient = mapper.toEntity(request);
        patient.setActive(true);
        // Short temporary unique value (<= 20 chars) so the NOT NULL / UNIQUE mrn
        // column is satisfied on the first save; replaced with the id-based MRN below.
        patient.setMrn("TMP" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        patient = patientRepository.save(patient);
        patient.setMrn("MRN-%06d".formatted(patient.getId()));
        return mapper.toResponse(patientRepository.save(patient));
    }

    @Override
    @Transactional
    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = find(id);
        mapper.update(request, patient);
        return mapper.toResponse(patientRepository.save(patient));
    }

    @Override
    @Transactional
    @Audited(action = "DEACTIVATE", entityType = "PATIENT")
    public void deactivate(Long id) {
        Patient patient = find(id);
        patient.setActive(false);
        patientRepository.save(patient);
    }

    private Patient find(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));
    }
}
