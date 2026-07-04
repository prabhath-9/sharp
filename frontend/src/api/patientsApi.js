import api from './axios';

export const patientsApi = {
  list: (params) => api.get('/patients', { params }).then((r) => r.data.data),
  get: (id) => api.get(`/patients/${id}`).then((r) => r.data.data),
  create: (body) => api.post('/patients', body).then((r) => r.data.data),
  update: (id, body) => api.put(`/patients/${id}`, body).then((r) => r.data.data),
  remove: (id) => api.delete(`/patients/${id}`).then((r) => r.data),
};
