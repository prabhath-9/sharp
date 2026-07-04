package com.sharp.modules.bed;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BedRepository extends JpaRepository<Bed, Long>, JpaSpecificationExecutor<Bed> {

    List<Bed> findByStatusAndBedTypeAndDepartmentId(BedStatus status, BedType bedType, Long departmentId);

    List<Bed> findByStatusAndBedType(BedStatus status, BedType bedType);

    long countByDepartmentIdAndStatus(Long departmentId, BedStatus status);

    long countByDepartmentId(Long departmentId);

    boolean existsByDepartmentIdAndBedNumberIgnoreCase(Long departmentId, String bedNumber);
}
