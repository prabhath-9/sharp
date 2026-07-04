package com.sharp.modules.department;

import com.sharp.modules.department.dto.DepartmentRequest;
import com.sharp.modules.department.dto.DepartmentResponse;
import com.sharp.modules.department.dto.DepartmentStats;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DepartmentService {

    Page<DepartmentResponse> list(String search, Pageable pageable);

    DepartmentResponse get(Long id);

    DepartmentStats stats(Long id);

    DepartmentResponse create(DepartmentRequest request);

    DepartmentResponse update(Long id, DepartmentRequest request);

    void delete(Long id);
}
