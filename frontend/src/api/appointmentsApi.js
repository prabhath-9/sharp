import api from './axios';

export const appointmentsApi = {
  list: (params) => api.get('/appointments', { params }).then((r) => r.data.data),
  today: () => api.get('/appointments/today').then((r) => r.data.data),
  doctorCalendar: (doctorId) => api.get(`/appointments/doctor/${doctorId}/calendar`).then((r) => r.data.data),
  book: (body) => api.post('/appointments', body).then((r) => r.data.data),
  reschedule: (id, newScheduledAt) =>
    api.put(`/appointments/${id}/reschedule`, { newScheduledAt }).then((r) => r.data.data),
  cancel: (id) => api.patch(`/appointments/${id}/cancel`).then((r) => r.data.data),
};
