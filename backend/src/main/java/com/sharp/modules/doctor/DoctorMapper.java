package com.sharp.modules.doctor;

import com.sharp.modules.doctor.dto.DoctorRequest;
import com.sharp.modules.doctor.dto.DoctorResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DoctorMapper {

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    DoctorResponse toResponse(Doctor doctor);

    // department is resolved and set in the service from departmentId.
    @Mapping(target = "department", ignore = true)
    Doctor toEntity(DoctorRequest request);

    @Mapping(target = "department", ignore = true)
    void update(DoctorRequest request, @MappingTarget Doctor doctor);
}
