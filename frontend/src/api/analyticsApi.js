import api from './axios';

export const analyticsApi = {
  overview: () => api.get('/analytics/overview').then((r) => r.data.data),
  patientTrends: (days) => api.get('/analytics/patient-trends', { params: { days } }).then((r) => r.data.data),
  doctorWorkload: () => api.get('/analytics/doctor-workload').then((r) => r.data.data),
  departmentLoad: () => api.get('/analytics/department-load').then((r) => r.data.data),
  waitingTime: () => api.get('/analytics/waiting-time').then((r) => r.data.data),
  resourceUtilization: () => api.get('/analytics/resource-utilization').then((r) => r.data.data),
  admissionDischargeTrends: (days) =>
    api.get('/analytics/admission-discharge-trends', { params: { days } }).then((r) => r.data.data),
};
