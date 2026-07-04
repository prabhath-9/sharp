package com.sharp.modules.resource;

import com.sharp.modules.resource.dto.AdjustQuantityRequest;
import com.sharp.modules.resource.dto.ResourceRequest;
import com.sharp.modules.resource.dto.ResourceResponse;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ResourceService {

    Page<ResourceResponse> list(String search, ResourceType type, ResourceStatus status, Pageable pageable);

    ResourceResponse get(Long id);

    ResourceResponse create(ResourceRequest request);

    ResourceResponse update(Long id, ResourceRequest request);

    void delete(Long id);

    /** Consumes (negative delta) or restocks (positive delta) a resource. */
    ResourceResponse adjust(Long id, AdjustQuantityRequest request);

    List<ResourceResponse> lowStock();

    /** Re-derives status for every resource; a safety net against any drift. */
    void recomputeAllStatuses();
}
