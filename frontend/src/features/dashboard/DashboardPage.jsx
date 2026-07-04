import { useQuery } from '@tanstack/react-query';
import { Box, Card, CardContent, Typography, Chip, Stack, Skeleton } from '@mui/material';
import PeopleAltRoundedIcon from '@mui/icons-material/PeopleAltRounded';
import HowToRegRoundedIcon from '@mui/icons-material/HowToRegRounded';
import MedicalServicesRoundedIcon from '@mui/icons-material/MedicalServicesRounded';
import EventAvailableRoundedIcon from '@mui/icons-material/EventAvailableRounded';
import ApartmentRoundedIcon from '@mui/icons-material/ApartmentRounded';
import BeachAccessRoundedIcon from '@mui/icons-material/BeachAccessRounded';
import { motion } from 'framer-motion';
import PageTransition from '../../components/PageTransition';
import StatCard from '../../components/StatCard';
import DepartmentLoadChart from './DepartmentLoadChart';
import GenderSplitChart from './GenderSplitChart';
import PatientTrendChart from './PatientTrendChart';
import RecentPatientsCard from './RecentPatientsCard';
import { analyticsApi } from '../../api/analyticsApi';
import { useAuth } from '../../auth/AuthContext';
import { BRAND_GRADIENT } from '../../app/theme';

export default function DashboardPage() {
  const { user } = useAuth();

  const { data, isLoading } = useQuery({
    queryKey: ['analytics', 'overview'],
    queryFn: analyticsApi.overview,
    refetchInterval: 30_000,
  });

  const stats = data && [
    { label: 'Total Patients', value: data.totalPatients, icon: <PeopleAltRoundedIcon />, color: 'primary' },
    { label: 'Active Patients', value: data.activePatients, icon: <HowToRegRoundedIcon />, color: 'success' },
    { label: 'Total Doctors', value: data.totalDoctors, icon: <MedicalServicesRoundedIcon />, color: 'info' },
    { label: 'Available Doctors', value: data.availableDoctors, icon: <EventAvailableRoundedIcon />, color: 'success' },
    { label: 'Departments', value: data.totalDepartments, icon: <ApartmentRoundedIcon />, color: 'secondary' },
    { label: 'Doctors On Leave', value: data.onLeaveDoctors, icon: <BeachAccessRoundedIcon />, color: 'warning' },
  ];

  return (
    <PageTransition>
      {/* Hero */}
      <motion.div initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.45 }}>
        <Card
          sx={{
            mb: 3,
            color: '#fff',
            backgroundImage: BRAND_GRADIENT,
            border: 'none',
            overflow: 'hidden',
            position: 'relative',
          }}
        >
          <CardContent sx={{ p: { xs: 3, md: 4 } }}>
            <Typography variant="overline" sx={{ opacity: 0.85 }}>
              Operations Overview
            </Typography>
            <Typography variant="h4" sx={{ fontWeight: 800 }}>
              Hello, {user?.fullName?.split(' ')[0] || 'there'} 👋
            </Typography>
            <Typography sx={{ opacity: 0.92, mt: 1, maxWidth: 560 }}>
              Here's the live pulse of your hospital — patients, staffing and departments, updated in real time.
            </Typography>
            <Stack direction="row" spacing={1} sx={{ mt: 2 }}>
              {user?.roles?.map((r) => (
                <Chip key={r} label={r} size="small" sx={{ bgcolor: 'rgba(255,255,255,0.2)', color: '#fff', fontWeight: 700 }} />
              ))}
            </Stack>
            <Box sx={{ position: 'absolute', top: -60, right: -40, width: 220, height: 220, borderRadius: '50%', background: 'rgba(255,255,255,0.12)' }} />
          </CardContent>
        </Card>
      </motion.div>

      {/* Stat grid */}
      <Box
        sx={{
          display: 'grid',
          gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: 'repeat(3, 1fr)' },
          gap: 2,
          mb: 2,
        }}
      >
        {isLoading || !stats
          ? Array.from({ length: 6 }).map((_, i) => (
              <Skeleton key={i} variant="rounded" height={92} sx={{ borderRadius: 4.5 }} />
            ))
          : stats.map((s, i) => <StatCard key={s.label} {...s} delay={i * 0.06} />)}
      </Box>

      {/* Charts */}
      <Box
        sx={{
          display: 'grid',
          gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' },
          gap: 2,
          mb: 2,
        }}
      >
        <PatientTrendChart data={data?.newPatientTrend ?? []} />
        <GenderSplitChart data={data?.patientsByGender ?? []} />
      </Box>

      <Box
        sx={{
          display: 'grid',
          gridTemplateColumns: { xs: '1fr', md: '1.2fr 1fr' },
          gap: 2,
        }}
      >
        <DepartmentLoadChart data={data?.doctorsByDepartment ?? []} />
        <RecentPatientsCard patients={data?.recentPatients ?? []} />
      </Box>
    </PageTransition>
  );
}
