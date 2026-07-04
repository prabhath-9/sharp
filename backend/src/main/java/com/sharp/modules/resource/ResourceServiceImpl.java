package com.sharp.modules.resource;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.modules.resource.dto.AdjustQuantityRequest;
import com.sharp.modules.resource.dto.ResourceRequest;
import com.sharp.modules.resource.dto.ResourceResponse;
import com.sharp.modules.resource.event.ResourceLowStockEvent;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;
    private final ResourceMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Page<ResourceResponse> list(String search, ResourceType type, ResourceStatus status, Pageable pageable) {
        Specification<Resource> spec = Specification.allOf(
                ResourceSpecifications.search(search),
                ResourceSpecifications.hasType(type),
                ResourceSpecifications.hasStatus(status));
        return resourceRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    public ResourceResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    @Transactional
    public ResourceResponse create(ResourceRequest request) {
        Resource resource = Resource.builder()
                .name(request.name())
                .type(request.type())
                .totalQuantity(request.totalQuantity())
                .availableQuantity(request.totalQuantity()) // new stock starts fully available
                .lowStockThreshold(request.lowStockThreshold())
                .build();
        resource.setStatus(deriveStatus(resource));
        Resource saved = resourceRepository.save(resource);
        notifyIfWorse(saved, ResourceStatus.AVAILABLE);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ResourceResponse update(Long id, ResourceRequest request) {
        Resource resource = find(id);
        ResourceStatus previousStatus = resource.getStatus();

        resource.setName(request.name());
        resource.setType(request.type());
        resource.setTotalQuantity(request.totalQuantity());
        resource.setLowStockThreshold(request.lowStockThreshold());
        if (resource.getAvailableQuantity() > request.totalQuantity()) {
            resource.setAvailableQuantity(request.totalQuantity());
        }
        resource.setStatus(deriveStatus(resource));

        Resource saved = resourceRepository.save(resource);
        notifyIfWorse(saved, previousStatus);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        resourceRepository.delete(find(id));
    }

    @Override
    @Transactional
    @com.sharp.modules.audit.Audited(action = "ADJUST_STOCK", entityType = "RESOURCE")
    public ResourceResponse adjust(Long id, AdjustQuantityRequest request) {
        Resource resource = find(id);
        ResourceStatus previousStatus = resource.getStatus();

        int newAvailable = resource.getAvailableQuantity() + request.delta();
        if (newAvailable < 0 || newAvailable > resource.getTotalQuantity()) {
            throw new BusinessRuleException(
                    "Adjustment would bring available quantity outside [0, %d]".formatted(resource.getTotalQuantity()));
        }
        resource.setAvailableQuantity(newAvailable);
        resource.setStatus(deriveStatus(resource));

        Resource saved = resourceRepository.save(resource);
        notifyIfWorse(saved, previousStatus);
        return mapper.toResponse(saved);
    }

    @Override
    public List<ResourceResponse> lowStock() {
        return resourceRepository.findByStatusNot(ResourceStatus.AVAILABLE).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void recomputeAllStatuses() {
        List<Resource> all = resourceRepository.findAll();
        for (Resource resource : all) {
            ResourceStatus previousStatus = resource.getStatus();
            ResourceStatus recomputed = deriveStatus(resource);
            if (recomputed != previousStatus) {
                resource.setStatus(recomputed);
                resourceRepository.save(resource);
                notifyIfWorse(resource, previousStatus);
            }
        }
    }

    private ResourceStatus deriveStatus(Resource resource) {
        if (resource.getAvailableQuantity() <= 0) {
            return ResourceStatus.OUT_OF_STOCK;
        }
        if (resource.getAvailableQuantity() <= resource.getLowStockThreshold()) {
            return ResourceStatus.LOW;
        }
        return ResourceStatus.AVAILABLE;
    }

    private int severityRank(ResourceStatus status) {
        return switch (status) {
            case AVAILABLE -> 0;
            case LOW -> 1;
            case OUT_OF_STOCK -> 2;
        };
    }

    /** Only fires when stock crosses into a worse state than before — never on every tick. */
    private void notifyIfWorse(Resource resource, ResourceStatus previousStatus) {
        if (severityRank(resource.getStatus()) > severityRank(previousStatus)) {
            eventPublisher.publishEvent(new ResourceLowStockEvent(
                    resource.getId(), resource.getName(), resource.getAvailableQuantity(), resource.getStatus()));
        }
    }

    private Resource find(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", "id", id));
    }
}
