package com.sharp.modules.doctor;

import com.sharp.modules.doctor.dto.DoctorRequest;
import com.sharp.modules.doctor.dto.DoctorResponse;
import com.sharp.modules.doctor.dto.DoctorWorkload;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DoctorService {

    Page<DoctorResponse> list(String search, Long departmentId, DoctorAvailability availability, Pageable pageable);

    DoctorResponse get(Long id);

    DoctorWorkload workload(Long id);

    DoctorResponse create(DoctorRequest request);

    DoctorResponse update(Long id, DoctorRequest request);

    DoctorResponse updateAvailability(Long id, DoctorAvailability availability);

    void delete(Long id);
}
