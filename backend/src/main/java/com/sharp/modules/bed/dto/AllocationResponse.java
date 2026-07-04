package com.sharp.modules.bed.dto;

import com.sharp.modules.admission.dto.AdmissionResponse;

public record AllocationResponse(
        BedResponse bed,
        AdmissionResponse admission
) {}
