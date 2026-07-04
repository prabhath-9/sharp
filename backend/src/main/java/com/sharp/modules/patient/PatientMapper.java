package com.sharp.modules.patient;

import com.sharp.modules.patient.dto.PatientRequest;
import com.sharp.modules.patient.dto.PatientResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PatientMapper {

    @Mapping(target = "age", expression = "java(patient.getDateOfBirth() != null "
            + "? java.time.Period.between(patient.getDateOfBirth(), java.time.LocalDate.now()).getYears() : 0)")
    PatientResponse toResponse(Patient patient);

    // mrn is generated, active is managed by the service.
    @Mapping(target = "mrn", ignore = true)
    @Mapping(target = "active", ignore = true)
    Patient toEntity(PatientRequest request);

    @Mapping(target = "mrn", ignore = true)
    @Mapping(target = "active", ignore = true)
    void update(PatientRequest request, @MappingTarget Patient patient);
}
