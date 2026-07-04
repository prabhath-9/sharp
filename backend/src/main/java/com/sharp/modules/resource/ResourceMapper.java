package com.sharp.modules.resource;

import com.sharp.modules.resource.dto.ResourceResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ResourceMapper {

    ResourceResponse toResponse(Resource resource);
}
