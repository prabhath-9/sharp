import api from './axios';

export const resourcesApi = {
  list: (params) => api.get('/resources', { params }).then((r) => r.data.data),
  lowStock: () => api.get('/resources/low-stock').then((r) => r.data.data),
  create: (body) => api.post('/resources', body).then((r) => r.data.data),
  update: (id, body) => api.put(`/resources/${id}`, body).then((r) => r.data.data),
  remove: (id) => api.delete(`/resources/${id}`).then((r) => r.data),
  adjust: (id, delta) => api.patch(`/resources/${id}/adjust`, { delta }).then((r) => r.data.data),
};
