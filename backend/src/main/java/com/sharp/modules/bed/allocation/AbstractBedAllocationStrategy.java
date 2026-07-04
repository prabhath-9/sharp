package com.sharp.modules.bed.allocation;

import com.sharp.modules.bed.Bed;
import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedStatus;
import com.sharp.modules.bed.BedType;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

/**
 * Shared search logic for the common case: look for a vacant bed of {@link #supports()}'s
 * type in the preferred department first, then fall back hospital-wide. Among candidates,
 * the lowest bed number wins (deterministic, first-available ordering).
 */
@RequiredArgsConstructor
abstract class AbstractBedAllocationStrategy implements BedAllocationStrategy {

    protected final BedRepository bedRepository;

    @Override
    public Optional<Bed> allocate(Long preferredDepartmentId) {
        return findVacant(supports(), preferredDepartmentId);
    }

    protected Optional<Bed> findVacant(BedType type, Long preferredDepartmentId) {
        if (preferredDepartmentId != null) {
            Optional<Bed> inPreferred = pickLowestNumber(
                    bedRepository.findByStatusAndBedTypeAndDepartmentId(BedStatus.VACANT, type, preferredDepartmentId));
            if (inPreferred.isPresent()) {
                return inPreferred;
            }
        }
        return pickLowestNumber(bedRepository.findByStatusAndBedType(BedStatus.VACANT, type));
    }

    private Optional<Bed> pickLowestNumber(List<Bed> candidates) {
        return candidates.stream().min(Comparator.comparing(Bed::getBedNumber));
    }
}
