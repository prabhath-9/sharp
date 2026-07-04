package com.sharp.modules.doctor;

import com.sharp.common.exception.DuplicateResourceException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.modules.appointment.AppointmentRepository;
import com.sharp.modules.appointment.AppointmentStatus;
import com.sharp.modules.department.Department;
import com.sharp.modules.department.DepartmentRepository;
import com.sharp.modules.doctor.dto.DoctorRequest;
import com.sharp.modules.doctor.dto.DoctorResponse;
import com.sharp.modules.doctor.dto.DoctorWorkload;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorMapper mapper;

    @Override
    public Page<DoctorResponse> list(String search, Long departmentId, DoctorAvailability availability, Pageable pageable) {
        Specification<Doctor> spec = Specification.allOf(
                DoctorSpecifications.search(search),
                DoctorSpecifications.inDepartment(departmentId),
                DoctorSpecifications.hasAvailability(availability));
        return doctorRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    public DoctorResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    public DoctorWorkload workload(Long id) {
        Doctor doctor = find(id);
        LocalDate today = LocalDate.now();
        long currentLoad = appointmentRepository.countByDoctorIdAndScheduledAtBetweenAndStatusNot(
                doctor.getId(), today.atStartOfDay(), today.plusDays(1).atStartOfDay(), AppointmentStatus.CANCELLED);
        double loadPercent = doctor.getMaxDailyPatients() == 0
                ? 0 : (currentLoad * 100.0) / doctor.getMaxDailyPatients();
        return new DoctorWorkload(doctor.getId(), doctor.getFullName(), doctor.getAvailability(),
                doctor.getMaxDailyPatients(), (int) currentLoad, loadPercent);
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "CREATE", entityType = "DOCTOR")
    public DoctorResponse create(DoctorRequest request) {
        if (doctorRepository.existsByLicenseNoIgnoreCase(request.licenseNo())) {
            throw new DuplicateResourceException("Doctor", "licenseNo", request.licenseNo());
        }
        Doctor doctor = mapper.toEntity(request);
        doctor.setDepartment(loadDepartment(request.departmentId()));
        return mapper.toResponse(doctorRepository.save(doctor));
    }

    @Override
    @Transactional
    public DoctorResponse update(Long id, DoctorRequest request) {
        Doctor doctor = find(id);
        if (!doctor.getLicenseNo().equalsIgnoreCase(request.licenseNo())
                && doctorRepository.existsByLicenseNoIgnoreCase(request.licenseNo())) {
            throw new DuplicateResourceException("Doctor", "licenseNo", request.licenseNo());
        }
        if (request.departmentId() != null
                && !request.departmentId().equals(doctor.getDepartment().getId())) {
            doctor.setDepartment(loadDepartment(request.departmentId()));
        }
        mapper.update(request, doctor);
        return mapper.toResponse(doctorRepository.save(doctor));
    }

    @Override
    @Transactional
    public DoctorResponse updateAvailability(Long id, DoctorAvailability availability) {
        Doctor doctor = find(id);
        doctor.setAvailability(availability);
        return mapper.toResponse(doctorRepository.save(doctor));
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "DELETE", entityType = "DOCTOR")
    public void delete(Long id) {
        doctorRepository.delete(find(id));
    }

    private Doctor find(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));
    }

    private Department loadDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId));
    }
}
