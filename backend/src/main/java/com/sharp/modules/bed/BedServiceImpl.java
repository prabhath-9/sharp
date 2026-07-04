package com.sharp.modules.bed;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.DuplicateResourceException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.common.security.CurrentUser;
import com.sharp.modules.admission.Admission;
import com.sharp.modules.admission.AdmissionMapper;
import com.sharp.modules.admission.AdmissionRepository;
import com.sharp.modules.admission.AdmissionStatus;
import com.sharp.modules.bed.allocation.BedAllocationStrategy;
import com.sharp.modules.bed.allocation.BedAllocationStrategyFactory;
import com.sharp.modules.bed.dto.AllocateBedRequest;
import com.sharp.modules.bed.dto.AllocationResponse;
import com.sharp.modules.bed.dto.BedRequest;
import com.sharp.modules.bed.dto.BedResponse;
import com.sharp.modules.department.Department;
import com.sharp.modules.department.DepartmentRepository;
import com.sharp.modules.doctor.Doctor;
import com.sharp.modules.doctor.DoctorRepository;
import com.sharp.modules.patient.Patient;
import com.sharp.modules.patient.PatientRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BedServiceImpl implements BedService {

    private final BedRepository bedRepository;
    private final BedMapper bedMapper;
    private final DepartmentRepository departmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AdmissionRepository admissionRepository;
    private final AdmissionMapper admissionMapper;
    private final BedAllocationStrategyFactory strategyFactory;

    @Override
    public Page<BedResponse> list(Long departmentId, BedType type, BedStatus status, Pageable pageable) {
        Specification<Bed> spec = Specification.allOf(
                BedSpecifications.inDepartment(departmentId),
                BedSpecifications.hasType(type),
                BedSpecifications.hasStatus(status));
        return bedRepository.findAll(spec, pageable).map(bedMapper::toResponse);
    }

    @Override
    public BedResponse get(Long id) {
        return bedMapper.toResponse(find(id));
    }

    @Override
    @Transactional
    public BedResponse create(BedRequest request) {
        Department department = loadDepartment(request.departmentId());
        if (bedRepository.existsByDepartmentIdAndBedNumberIgnoreCase(request.departmentId(), request.bedNumber())) {
            throw new DuplicateResourceException("Bed", "bedNumber", request.bedNumber());
        }
        Bed bed = Bed.builder()
                .department(department)
                .bedNumber(request.bedNumber())
                .bedType(request.bedType())
                .status(request.status() != null ? request.status() : BedStatus.VACANT)
                .build();
        return bedMapper.toResponse(bedRepository.save(bed));
    }

    @Override
    @Transactional
    public BedResponse update(Long id, BedRequest request) {
        Bed bed = find(id);
        if (!bed.getBedNumber().equalsIgnoreCase(request.bedNumber())
                && bedRepository.existsByDepartmentIdAndBedNumberIgnoreCase(request.departmentId(), request.bedNumber())) {
            throw new DuplicateResourceException("Bed", "bedNumber", request.bedNumber());
        }
        bed.setDepartment(loadDepartment(request.departmentId()));
        bed.setBedNumber(request.bedNumber());
        bed.setBedType(request.bedType());
        if (request.status() != null) {
            bed.setStatus(request.status());
        }
        return bedMapper.toResponse(bedRepository.save(bed));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Bed bed = find(id);
        if (bed.getStatus() == BedStatus.OCCUPIED) {
            throw new BusinessRuleException("Cannot delete an occupied bed — release it first");
        }
        bedRepository.delete(bed);
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "ALLOCATE", entityType = "BED")
    public AllocationResponse allocate(AllocateBedRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.patientId()));
        if (admissionRepository.findByPatientIdAndStatus(patient.getId(), AdmissionStatus.ADMITTED).isPresent()) {
            throw new BusinessRuleException("Patient already has an active admission");
        }
        Doctor doctor = request.attendingDoctorId() != null
                ? doctorRepository.findById(request.attendingDoctorId())
                        .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.attendingDoctorId()))
                : null;

        BedType type = request.bedType() != null ? request.bedType() : BedType.GENERAL;
        BedAllocationStrategy strategy = strategyFactory.get(type);
        Bed bed = strategy.allocate(request.preferredDepartmentId())
                .orElseThrow(() -> new BedUnavailableException(
                        "No vacant %s bed available right now".formatted(type)));

        bed.setStatus(BedStatus.OCCUPIED);
        bedRepository.save(bed);

        Admission admission = admissionRepository.save(Admission.builder()
                .patient(patient)
                .department(bed.getDepartment())
                .bed(bed)
                .attendingDoctor(doctor)
                .admittedBy(CurrentUser.id())
                .status(AdmissionStatus.ADMITTED)
                .build());

        return new AllocationResponse(bedMapper.toResponse(bed), admissionMapper.toResponse(admission));
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "RELEASE", entityType = "BED")
    public BedResponse release(Long id) {
        Bed bed = find(id);
        Optional<Admission> active = admissionRepository.findByBedIdAndStatus(id, AdmissionStatus.ADMITTED);
        active.ifPresent(admission -> {
            admission.setStatus(AdmissionStatus.DISCHARGED);
            admission.setDischargedAt(LocalDateTime.now());
            admissionRepository.save(admission);
        });
        bed.setStatus(BedStatus.VACANT);
        return bedMapper.toResponse(bedRepository.save(bed));
    }

    private Bed find(Long id) {
        return bedRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bed", "id", id));
    }

    private Department loadDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }
}
