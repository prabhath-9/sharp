package com.sharp.modules.bed.allocation;

import com.sharp.modules.bed.Bed;
import com.sharp.modules.bed.BedType;
import java.util.Optional;

/** Strategy: picks the best vacant bed for a given clinical need. */
public interface BedAllocationStrategy {

    /** The {@link BedType} this strategy handles. */
    BedType supports();

    /**
     * @param preferredDepartmentId department to search first; {@code null} searches hospital-wide
     */
    Optional<Bed> allocate(Long preferredDepartmentId);
}
