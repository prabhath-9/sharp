import api from './axios';

export const bedsApi = {
  list: (params) => api.get('/beds', { params }).then((r) => r.data.data),
  allocate: (body) => api.post('/beds/allocate', body).then((r) => r.data.data),
  release: (id) => api.post(`/beds/${id}/release`).then((r) => r.data.data),
};
