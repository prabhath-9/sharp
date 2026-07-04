package com.sharp.modules.bed.allocation;

import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedType;
import org.springframework.stereotype.Component;

@Component
public class PrivateBedAllocationStrategy extends AbstractBedAllocationStrategy {

    public PrivateBedAllocationStrategy(BedRepository bedRepository) {
        super(bedRepository);
    }

    @Override
    public BedType supports() {
        return BedType.PRIVATE;
    }
}
