import axios from 'axios';

const ACCESS_KEY = 'sharp_access';
const REFRESH_KEY = 'sharp_refresh';

export const tokenStore = {
  getAccess: () => localStorage.getItem(ACCESS_KEY),
  getRefresh: () => localStorage.getItem(REFRESH_KEY),
  setTokens: (access, refresh) => {
    if (access) localStorage.setItem(ACCESS_KEY, access);
    if (refresh) localStorage.setItem(REFRESH_KEY, refresh);
  },
  clear: () => {
    localStorage.removeItem(ACCESS_KEY);
    localStorage.removeItem(REFRESH_KEY);
  },
};

const api = axios.create({ baseURL: '/api/v1' });

api.interceptors.request.use((config) => {
  const token = tokenStore.getAccess();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Single-flight refresh: many 401s share one refresh call.
let refreshPromise = null;

api.interceptors.response.use(
  (res) => res,
  async (error) => {
    const original = error.config;
    const status = error.response?.status;

    if (status === 401 && !original._retry && tokenStore.getRefresh()) {
      original._retry = true;
      try {
        refreshPromise =
          refreshPromise ||
          axios.post('/api/v1/auth/refresh', { refreshToken: tokenStore.getRefresh() });
        const { data } = await refreshPromise;
        refreshPromise = null;

        const auth = data.data;
        tokenStore.setTokens(auth.accessToken, auth.refreshToken);
        original.headers.Authorization = `Bearer ${auth.accessToken}`;
        return api(original);
      } catch (e) {
        refreshPromise = null;
        tokenStore.clear();
        if (window.location.pathname !== '/login') window.location.assign('/login');
        return Promise.reject(e);
      }
    }
    return Promise.reject(error);
  }
);

/** Extracts the human-friendly message from our ApiResponse error envelope. */
export function apiErrorMessage(error, fallback = 'Something went wrong') {
  return error?.response?.data?.message || error?.message || fallback;
}

export default api;
