package com.sharp.modules.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.modules.resource.dto.AdjustQuantityRequest;
import com.sharp.modules.resource.dto.ResourceResponse;
import com.sharp.modules.resource.event.ResourceLowStockEvent;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Verifies stock status is always derived (never set directly) and that the
 * low-stock notification event fires only on a genuine transition to a worse
 * state — never repeatedly for a resource that is already low, and never on
 * a status *improvement* (restock).
 *
 * <p>Lenient strictness: rejected-adjustment tests never reach the {@code save}/
 * {@code mapper} stubs from {@code setUp()} — that's the branch being tested, not
 * an unused stub.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ResourceServiceImplTest {

    @Mock private ResourceRepository resourceRepository;
    @Mock private ResourceMapper mapper;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ResourceServiceImpl service;

    private Resource resource;

    @BeforeEach
    void setUp() {
        resource = Resource.builder()
                .name("Ambulance").type(ResourceType.AMBULANCE)
                .totalQuantity(6).availableQuantity(4).lowStockThreshold(2)
                .status(ResourceStatus.AVAILABLE)
                .build();
        resource.setId(1L);
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(resource));
        when(resourceRepository.save(any(Resource.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any(Resource.class))).thenReturn(
                new ResourceResponse(1L, "Ambulance", ResourceType.AMBULANCE, 6, 0, 2, ResourceStatus.AVAILABLE, null));
    }

    @Test
    void consumingBelowThreshold_transitionsToLow_andFiresOneEvent() {
        service.adjust(1L, new AdjustQuantityRequest(-2)); // 4 -> 2, at threshold

        assertThat(resource.getStatus()).isEqualTo(ResourceStatus.LOW);
        verify(eventPublisher, times(1)).publishEvent(any(ResourceLowStockEvent.class));
    }

    @Test
    void consumingToZero_transitionsToOutOfStock_andFiresEvent() {
        service.adjust(1L, new AdjustQuantityRequest(-4)); // 4 -> 0

        assertThat(resource.getStatus()).isEqualTo(ResourceStatus.OUT_OF_STOCK);
        verify(eventPublisher, times(1)).publishEvent(any(ResourceLowStockEvent.class));
    }

    @Test
    void stayingWithinAvailableBand_neverFiresAnEvent() {
        service.adjust(1L, new AdjustQuantityRequest(-1)); // 4 -> 3, still AVAILABLE (threshold 2)

        assertThat(resource.getStatus()).isEqualTo(ResourceStatus.AVAILABLE);
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void restockingBackToAvailable_doesNotFireAnEvent() {
        resource.setAvailableQuantity(1);
        resource.setStatus(ResourceStatus.LOW);

        service.adjust(1L, new AdjustQuantityRequest(3)); // 1 -> 4, LOW -> AVAILABLE (an improvement)

        assertThat(resource.getStatus()).isEqualTo(ResourceStatus.AVAILABLE);
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void adjust_rejectsGoingBelowZero() {
        assertThatThrownBy(() -> service.adjust(1L, new AdjustQuantityRequest(-10)))
                .isInstanceOf(BusinessRuleException.class);
        verify(resourceRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void adjust_rejectsExceedingTotalQuantity() {
        assertThatThrownBy(() -> service.adjust(1L, new AdjustQuantityRequest(100)))
                .isInstanceOf(BusinessRuleException.class);
        verify(resourceRepository, never()).save(any());
    }
}
