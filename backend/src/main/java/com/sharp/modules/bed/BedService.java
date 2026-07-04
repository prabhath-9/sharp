package com.sharp.modules.bed;

import com.sharp.modules.bed.dto.AllocateBedRequest;
import com.sharp.modules.bed.dto.AllocationResponse;
import com.sharp.modules.bed.dto.BedRequest;
import com.sharp.modules.bed.dto.BedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BedService {

    Page<BedResponse> list(Long departmentId, BedType type, BedStatus status, Pageable pageable);

    BedResponse get(Long id);

    BedResponse create(BedRequest request);

    BedResponse update(Long id, BedRequest request);

    void delete(Long id);

    /** Picks the best vacant bed via the allocation engine and admits the patient into it. */
    AllocationResponse allocate(AllocateBedRequest request);

    /** Frees a bed and discharges its active admission, if any. */
    BedResponse release(Long id);
}
