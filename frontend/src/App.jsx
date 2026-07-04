import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ColorModeProvider } from './app/ColorModeContext';
import { ToastProvider } from './app/ToastProvider';
import { AuthProvider } from './auth/AuthContext';
import ProtectedRoute from './auth/ProtectedRoute';
import RoleGuard from './auth/RoleGuard';
import DashboardLayout from './layouts/DashboardLayout';

import LoginPage from './features/auth/LoginPage';
import RegisterPage from './features/auth/RegisterPage';
import ForgotPasswordPage from './features/auth/ForgotPasswordPage';
import DashboardPage from './features/dashboard/DashboardPage';
import PatientsPage from './features/patients/PatientsPage';
import DoctorsPage from './features/doctors/DoctorsPage';
import DepartmentsPage from './features/departments/DepartmentsPage';
import EmergencyQueuePage from './features/emergency/EmergencyQueuePage';
import BedsPage from './features/beds/BedsPage';
import AppointmentsPage from './features/appointments/AppointmentsPage';
import ResourcesPage from './features/resources/ResourcesPage';
import AnalyticsPage from './features/analytics/AnalyticsPage';
import NotificationsPage from './features/notifications/NotificationsPage';
import ReportsPage from './features/reports/ReportsPage';
import AuditLogsPage from './features/audit/AuditLogsPage';
import NotFoundPage from './features/misc/NotFoundPage';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { retry: 1, refetchOnWindowFocus: false, staleTime: 30_000 },
  },
});

export default function App() {
  return (
    <ColorModeProvider>
      <QueryClientProvider client={queryClient}>
        <ToastProvider>
          <BrowserRouter>
            <AuthProvider>
              <Routes>
                {/* Public */}
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />
                <Route path="/forgot-password" element={<ForgotPasswordPage />} />

                {/* Protected */}
                <Route element={<ProtectedRoute />}>
                  <Route element={<DashboardLayout />}>
                    <Route index element={<Navigate to="/dashboard" replace />} />
                    <Route path="/dashboard" element={<DashboardPage />} />

                    <Route path="/patients" element={<PatientsPage />} />
                    <Route path="/doctors" element={<DoctorsPage />} />
                    <Route path="/departments" element={<DepartmentsPage />} />
                    <Route path="/appointments" element={<AppointmentsPage />} />
                    <Route path="/analytics" element={<AnalyticsPage />} />
                    <Route path="/notifications" element={<NotificationsPage />} />

                    <Route
                      path="/emergency"
                      element={
                        <RoleGuard roles={['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST']}>
                          <EmergencyQueuePage />
                        </RoleGuard>
                      }
                    />
                    <Route
                      path="/beds"
                      element={
                        <RoleGuard roles={['ADMIN', 'NURSE', 'RECEPTIONIST']}>
                          <BedsPage />
                        </RoleGuard>
                      }
                    />
                    <Route
                      path="/resources"
                      element={
                        <RoleGuard roles={['ADMIN', 'NURSE', 'PHARMACIST']}>
                          <ResourcesPage />
                        </RoleGuard>
                      }
                    />
                    <Route
                      path="/reports"
                      element={
                        <RoleGuard roles={['ADMIN']}>
                          <ReportsPage />
                        </RoleGuard>
                      }
                    />
                    <Route
                      path="/audit"
                      element={
                        <RoleGuard roles={['ADMIN']}>
                          <AuditLogsPage />
                        </RoleGuard>
                      }
                    />
                  </Route>
                </Route>

                <Route path="*" element={<NotFoundPage />} />
              </Routes>
            </AuthProvider>
          </BrowserRouter>
        </ToastProvider>
      </QueryClientProvider>
    </ColorModeProvider>
  );
}
