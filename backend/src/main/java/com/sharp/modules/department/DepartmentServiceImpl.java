package com.sharp.modules.department;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.DuplicateResourceException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.modules.department.dto.DepartmentRequest;
import com.sharp.modules.department.dto.DepartmentResponse;
import com.sharp.modules.department.dto.DepartmentStats;
import com.sharp.modules.doctor.DoctorAvailability;
import com.sharp.modules.doctor.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentMapper mapper;

    @Override
    public Page<DepartmentResponse> list(String search, Pageable pageable) {
        return departmentRepository.findAll(DepartmentSpecifications.search(search), pageable)
                .map(this::toResponse);
    }

    @Override
    public DepartmentResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    public DepartmentStats stats(Long id) {
        Department dept = find(id);
        long doctorCount = doctorRepository.countByDepartmentId(id);
        long available = doctorRepository.countByDepartmentIdAndAvailability(id, DoctorAvailability.AVAILABLE);
        return new DepartmentStats(dept.getId(), dept.getName(), dept.getCode(),
                dept.getCapacity(), doctorCount, available);
    }

    @Override
    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Department", "name", request.name());
        }
        if (departmentRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("Department", "code", request.code());
        }
        Department saved = departmentRepository.save(mapper.toEntity(request));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department dept = find(id);
        if (!dept.getName().equalsIgnoreCase(request.name())
                && departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Department", "name", request.name());
        }
        if (!dept.getCode().equalsIgnoreCase(request.code())
                && departmentRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("Department", "code", request.code());
        }
        mapper.update(request, dept);
        return toResponse(departmentRepository.save(dept));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Department dept = find(id);
        if (doctorRepository.countByDepartmentId(id) > 0) {
            throw new BusinessRuleException("Cannot delete a department that still has doctors assigned");
        }
        departmentRepository.delete(dept);
    }

    private Department find(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }

    private DepartmentResponse toResponse(Department dept) {
        long doctorCount = doctorRepository.countByDepartmentId(dept.getId());
        return mapper.toResponse(dept, doctorCount);
    }
}
