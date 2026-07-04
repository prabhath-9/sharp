import api from './axios';

export const doctorsApi = {
  list: (params) => api.get('/doctors', { params }).then((r) => r.data.data),
  get: (id) => api.get(`/doctors/${id}`).then((r) => r.data.data),
  create: (body) => api.post('/doctors', body).then((r) => r.data.data),
  update: (id, body) => api.put(`/doctors/${id}`, body).then((r) => r.data.data),
  updateAvailability: (id, availability) =>
    api.patch(`/doctors/${id}/availability`, { availability }).then((r) => r.data.data),
  remove: (id) => api.delete(`/doctors/${id}`).then((r) => r.data),
};
