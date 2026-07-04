package com.sharp.modules.bed.allocation;

import com.sharp.modules.bed.Bed;
import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedType;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Emergency arrivals cannot wait for a bed of the "right" type: if no EMERGENCY
 * bed is free, this strategy overflows onto the nearest vacant GENERAL bed
 * rather than reporting failure — the one strategy that cascades.
 */
@Component
public class EmergencyBedAllocationStrategy extends AbstractBedAllocationStrategy {

    public EmergencyBedAllocationStrategy(BedRepository bedRepository) {
        super(bedRepository);
    }

    @Override
    public BedType supports() {
        return BedType.EMERGENCY;
    }

    @Override
    public Optional<Bed> allocate(Long preferredDepartmentId) {
        Optional<Bed> emergencyBed = findVacant(BedType.EMERGENCY, preferredDepartmentId);
        if (emergencyBed.isPresent()) {
            return emergencyBed;
        }
        return findVacant(BedType.GENERAL, preferredDepartmentId); // overflow
    }
}
