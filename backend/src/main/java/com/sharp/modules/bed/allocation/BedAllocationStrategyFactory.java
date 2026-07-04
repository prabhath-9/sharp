package com.sharp.modules.bed.allocation;

import com.sharp.modules.bed.BedType;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Factory: resolves the right {@link BedAllocationStrategy} bean for a requested bed type. */
@Component
public class BedAllocationStrategyFactory {

    private final Map<BedType, BedAllocationStrategy> strategies;

    public BedAllocationStrategyFactory(List<BedAllocationStrategy> strategyBeans) {
        this.strategies = strategyBeans.stream()
                .collect(Collectors.toMap(BedAllocationStrategy::supports, Function.identity()));
    }

    public BedAllocationStrategy get(BedType type) {
        BedAllocationStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("No allocation strategy registered for bed type " + type);
        }
        return strategy;
    }
}
