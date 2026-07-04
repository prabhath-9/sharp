package com.sharp.modules.bed.allocation;

import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedType;
import org.springframework.stereotype.Component;

@Component
public class GeneralBedAllocationStrategy extends AbstractBedAllocationStrategy {

    public GeneralBedAllocationStrategy(BedRepository bedRepository) {
        super(bedRepository);
    }

    @Override
    public BedType supports() {
        return BedType.GENERAL;
    }
}
