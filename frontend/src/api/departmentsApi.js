import api from './axios';

export const departmentsApi = {
  list: (params) => api.get('/departments', { params }).then((r) => r.data.data),
  get: (id) => api.get(`/departments/${id}`).then((r) => r.data.data),
  stats: (id) => api.get(`/departments/${id}/stats`).then((r) => r.data.data),
  create: (body) => api.post('/departments', body).then((r) => r.data.data),
  update: (id, body) => api.put(`/departments/${id}`, body).then((r) => r.data.data),
  remove: (id) => api.delete(`/departments/${id}`).then((r) => r.data),
};
