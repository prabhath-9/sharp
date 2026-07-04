import api from './axios';

export const emergencyApi = {
  queue: () => api.get('/emergency/queue').then((r) => r.data.data),
  get: (id) => api.get(`/emergency/${id}`).then((r) => r.data.data),
  register: (body) => api.post('/emergency', body).then((r) => r.data.data),
  assign: (id, doctorId) => api.patch(`/emergency/${id}/assign`, { doctorId }).then((r) => r.data.data),
  resolve: (id) => api.patch(`/emergency/${id}/resolve`).then((r) => r.data.data),
};
