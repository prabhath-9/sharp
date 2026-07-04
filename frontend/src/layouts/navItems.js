import DashboardRoundedIcon from '@mui/icons-material/DashboardRounded';
import PeopleAltRoundedIcon from '@mui/icons-material/PeopleAltRounded';
import MedicalServicesRoundedIcon from '@mui/icons-material/MedicalServicesRounded';
import ApartmentRoundedIcon from '@mui/icons-material/ApartmentRounded';
import LocalHospitalRoundedIcon from '@mui/icons-material/LocalHospitalRounded';
import EventAvailableRoundedIcon from '@mui/icons-material/EventAvailableRounded';
import HotelRoundedIcon from '@mui/icons-material/HotelRounded';
import Inventory2RoundedIcon from '@mui/icons-material/Inventory2Rounded';
import InsightsRoundedIcon from '@mui/icons-material/InsightsRounded';
import NotificationsRoundedIcon from '@mui/icons-material/NotificationsRounded';
import DescriptionRoundedIcon from '@mui/icons-material/DescriptionRounded';
import FactCheckRoundedIcon from '@mui/icons-material/FactCheckRounded';

// `ready` flags which modules are wired in the current slice; others show "soon".
// `roles` empty means visible to everyone.
export const NAV_ITEMS = [
  { label: 'Dashboard', path: '/dashboard', icon: DashboardRoundedIcon, ready: true, roles: [] },
  { label: 'Patients', path: '/patients', icon: PeopleAltRoundedIcon, ready: true, roles: [] },
  { label: 'Doctors', path: '/doctors', icon: MedicalServicesRoundedIcon, ready: true, roles: [] },
  { label: 'Departments', path: '/departments', icon: ApartmentRoundedIcon, ready: true, roles: [] },
  { label: 'Emergency', path: '/emergency', icon: LocalHospitalRoundedIcon, ready: true, roles: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST'] },
  { label: 'Appointments', path: '/appointments', icon: EventAvailableRoundedIcon, ready: true, roles: [] },
  { label: 'Beds', path: '/beds', icon: HotelRoundedIcon, ready: true, roles: ['ADMIN', 'NURSE', 'RECEPTIONIST'] },
  { label: 'Resources', path: '/resources', icon: Inventory2RoundedIcon, ready: true, roles: ['ADMIN', 'NURSE', 'PHARMACIST'] },
  { label: 'Analytics', path: '/analytics', icon: InsightsRoundedIcon, ready: true, roles: [] },
  { label: 'Notifications', path: '/notifications', icon: NotificationsRoundedIcon, ready: true, roles: [] },
  { label: 'Reports', path: '/reports', icon: DescriptionRoundedIcon, ready: true, roles: ['ADMIN'] },
  { label: 'Audit Logs', path: '/audit', icon: FactCheckRoundedIcon, ready: true, roles: ['ADMIN'] },
];

export const SIDEBAR_WIDTH = 264;
