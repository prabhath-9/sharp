package com.sharp.modules.emergency;

import com.sharp.modules.emergency.dto.EmergencyRegisterRequest;
import com.sharp.modules.emergency.dto.EmergencyResponse;
import java.util.List;

public interface EmergencyService {

    EmergencyResponse register(EmergencyRegisterRequest request);

    /** The live triage board: WAITING cases ordered by priority (highest first). */
    List<EmergencyResponse> queue();

    EmergencyResponse get(Long id);

    EmergencyResponse assignDoctor(Long id, Long doctorId);

    EmergencyResponse resolve(Long id);

    /** Recomputes priority for every WAITING case so waiting time is reflected. */
    int recomputeWaiting();
}
