import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Box, ToggleButtonGroup, ToggleButton } from '@mui/material';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import { analyticsApi } from '../../api/analyticsApi';
import PatientTrendAreaChart from './PatientTrendAreaChart';
import AdmissionDischargeChart from './AdmissionDischargeChart';
import DoctorWorkloadChart from './DoctorWorkloadChart';
import DepartmentHeatMap from './DepartmentHeatMap';
import WaitingTimeCard from './WaitingTimeCard';
import ResourceUtilizationChart from './ResourceUtilizationChart';

const RANGES = [
  { value: 7, label: '7 days' },
  { value: 30, label: '30 days' },
  { value: 90, label: '90 days' },
];

export default function AnalyticsPage() {
  const [days, setDays] = useState(30);

  const { data: patientTrend } = useQuery({
    queryKey: ['analytics', 'patient-trends', days],
    queryFn: () => analyticsApi.patientTrends(days),
  });
  const { data: admissionTrend } = useQuery({
    queryKey: ['analytics', 'admission-discharge-trends', days],
    queryFn: () => analyticsApi.admissionDischargeTrends(Math.min(days, 30)),
  });
  const { data: doctorWorkload } = useQuery({
    queryKey: ['analytics', 'doctor-workload'],
    queryFn: analyticsApi.doctorWorkload,
    refetchInterval: 30_000,
  });
  const { data: departmentLoad } = useQuery({
    queryKey: ['analytics', 'department-load'],
    queryFn: analyticsApi.departmentLoad,
    refetchInterval: 30_000,
  });
  const { data: waitingTime } = useQuery({
    queryKey: ['analytics', 'waiting-time'],
    queryFn: analyticsApi.waitingTime,
    refetchInterval: 20_000,
  });
  const { data: resourceUtilization } = useQuery({
    queryKey: ['analytics', 'resource-utilization'],
    queryFn: analyticsApi.resourceUtilization,
    refetchInterval: 30_000,
  });

  return (
    <PageTransition>
      <PageHeader
        title="Hospital Analytics"
        subtitle="Trends, staffing load, occupancy and resource utilization"
        action={
          <ToggleButtonGroup
            size="small" exclusive color="primary"
            value={days}
            onChange={(_e, val) => val && setDays(val)}
          >
            {RANGES.map((r) => <ToggleButton key={r.value} value={r.value}>{r.label}</ToggleButton>)}
          </ToggleButtonGroup>
        }
      />

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 2, mb: 2 }}>
        <PatientTrendAreaChart data={patientTrend ?? []} days={days} />
        <AdmissionDischargeChart data={admissionTrend ?? []} days={Math.min(days, 30)} />
      </Box>

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 2, mb: 2 }}>
        <DoctorWorkloadChart data={doctorWorkload ?? []} />
        <WaitingTimeCard data={waitingTime} />
      </Box>

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1.3fr 1fr' }, gap: 2 }}>
        <DepartmentHeatMap data={departmentLoad ?? []} />
        <ResourceUtilizationChart data={resourceUtilization ?? []} />
      </Box>
    </PageTransition>
  );
}
