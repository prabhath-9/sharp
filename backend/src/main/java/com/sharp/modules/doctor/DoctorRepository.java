package com.sharp.modules.doctor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DoctorRepository
        extends JpaRepository<Doctor, Long>, JpaSpecificationExecutor<Doctor> {

    boolean existsByLicenseNoIgnoreCase(String licenseNo);

    long countByDepartmentId(Long departmentId);

    long countByDepartmentIdAndAvailability(Long departmentId, DoctorAvailability availability);

    long countByAvailability(DoctorAvailability availability);
}
