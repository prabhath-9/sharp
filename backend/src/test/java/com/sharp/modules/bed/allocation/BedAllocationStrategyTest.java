package com.sharp.modules.bed.allocation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.sharp.modules.bed.Bed;
import com.sharp.modules.bed.BedRepository;
import com.sharp.modules.bed.BedStatus;
import com.sharp.modules.bed.BedType;
import com.sharp.modules.department.Department;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BedAllocationStrategyTest {

    @Mock
    private BedRepository bedRepository;

    private Department icuDept;
    private Department otherDept;

    @BeforeEach
    void setUp() {
        icuDept = Department.builder().name("ICU").code("ICU").build();
        icuDept.setId(1L);
        otherDept = Department.builder().name("General Medicine").code("GMED").build();
        otherDept.setId(2L);
    }

    private Bed bed(Department dept, String number, BedType type) {
        Bed b = Bed.builder().department(dept).bedNumber(number).bedType(type).status(BedStatus.VACANT).build();
        return b;
    }

    @Test
    void icuStrategy_picksLowestBedNumber_inPreferredDepartment() {
        IcuBedAllocationStrategy strategy = new IcuBedAllocationStrategy(bedRepository);
        when(bedRepository.findByStatusAndBedTypeAndDepartmentId(BedStatus.VACANT, BedType.ICU, 1L))
                .thenReturn(List.of(bed(icuDept, "ICU-03", BedType.ICU), bed(icuDept, "ICU-01", BedType.ICU)));

        Optional<Bed> result = strategy.allocate(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getBedNumber()).isEqualTo("ICU-01");
    }

    @Test
    void icuStrategy_fallsBackHospitalWide_whenPreferredDepartmentHasNoVacantBed() {
        IcuBedAllocationStrategy strategy = new IcuBedAllocationStrategy(bedRepository);
        when(bedRepository.findByStatusAndBedTypeAndDepartmentId(BedStatus.VACANT, BedType.ICU, 1L))
                .thenReturn(List.of());
        when(bedRepository.findByStatusAndBedType(BedStatus.VACANT, BedType.ICU))
                .thenReturn(List.of(bed(otherDept, "ICU-99", BedType.ICU)));

        Optional<Bed> result = strategy.allocate(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getBedNumber()).isEqualTo("ICU-99");
    }

    @Test
    void icuStrategy_returnsEmpty_whenNoVacantBedsAnywhere() {
        IcuBedAllocationStrategy strategy = new IcuBedAllocationStrategy(bedRepository);
        when(bedRepository.findByStatusAndBedTypeAndDepartmentId(eq(BedStatus.VACANT), eq(BedType.ICU), anyLong()))
                .thenReturn(List.of());
        when(bedRepository.findByStatusAndBedType(BedStatus.VACANT, BedType.ICU)).thenReturn(List.of());

        assertThat(strategy.allocate(1L)).isEmpty();
    }

    @Test
    void emergencyStrategy_usesEmergencyBed_whenOneIsVacant() {
        EmergencyBedAllocationStrategy strategy = new EmergencyBedAllocationStrategy(bedRepository);
        when(bedRepository.findByStatusAndBedTypeAndDepartmentId(BedStatus.VACANT, BedType.EMERGENCY, 1L))
                .thenReturn(List.of(bed(icuDept, "EMR-01", BedType.EMERGENCY)));

        Optional<Bed> result = strategy.allocate(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getBedType()).isEqualTo(BedType.EMERGENCY);
    }

    @Test
    void emergencyStrategy_overflowsToGeneral_whenNoEmergencyBedIsVacant() {
        EmergencyBedAllocationStrategy strategy = new EmergencyBedAllocationStrategy(bedRepository);
        when(bedRepository.findByStatusAndBedTypeAndDepartmentId(BedStatus.VACANT, BedType.EMERGENCY, 1L))
                .thenReturn(List.of());
        when(bedRepository.findByStatusAndBedType(BedStatus.VACANT, BedType.EMERGENCY)).thenReturn(List.of());
        when(bedRepository.findByStatusAndBedTypeAndDepartmentId(BedStatus.VACANT, BedType.GENERAL, 1L))
                .thenReturn(List.of(bed(icuDept, "GEN-01", BedType.GENERAL)));

        Optional<Bed> result = strategy.allocate(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getBedType()).isEqualTo(BedType.GENERAL);
        assertThat(result.get().getBedNumber()).isEqualTo("GEN-01");
    }

    @Test
    void emergencyStrategy_returnsEmpty_whenNoBedsAvailableAtAll() {
        EmergencyBedAllocationStrategy strategy = new EmergencyBedAllocationStrategy(bedRepository);
        when(bedRepository.findByStatusAndBedTypeAndDepartmentId(eq(BedStatus.VACANT), any(BedType.class), anyLong()))
                .thenReturn(List.of());
        when(bedRepository.findByStatusAndBedType(eq(BedStatus.VACANT), any(BedType.class)))
                .thenReturn(List.of());

        assertThat(strategy.allocate(1L)).isEmpty();
    }
}
