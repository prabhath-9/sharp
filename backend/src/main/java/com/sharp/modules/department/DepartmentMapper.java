package com.sharp.modules.department;

import com.sharp.modules.department.dto.DepartmentRequest;
import com.sharp.modules.department.dto.DepartmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DepartmentMapper {

    @Mapping(target = "doctorCount", source = "doctorCount")
    DepartmentResponse toResponse(Department department, long doctorCount);

    Department toEntity(DepartmentRequest request);

    void update(DepartmentRequest request, @MappingTarget Department department);
}
