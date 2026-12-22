import axios from 'axios';

// Backend address comes from .env (VITE_API_URL). No credentials are ever stored in the frontend.
export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
export const TOKEN_KEY = 'fiq_token';

const api = axios.create({ baseURL: API_URL });

api.interceptors.request.use((cfg) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

api.interceptors.response.use(
  (r) => r,
  (err) => {
    const isLogin = err.config?.url?.includes('/auth/login');
    if (err.response?.status === 401 && !isLogin) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem('fiq_user');
      if (!window.location.pathname.startsWith('/login')) window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

/** Every API answer is { success, message, data }. These helpers return `data` directly. */
export const get = (url, params) => api.get(url, { params }).then((r) => r.data.data);
export const post = (url, body, config) => api.post(url, body, config).then((r) => r.data.data);
export const put = (url, body) => api.put(url, body).then((r) => r.data.data);
export const del = (url) => api.delete(url).then((r) => r.data);

/** Human readable message from any failed request (includes field-level validation errors). */
export function errorMessage(e) {
  const res = e?.response?.data;
  if (!res) return e?.code === 'ERR_NETWORK' ? 'Cannot reach the server. Is the backend running?' : e?.message || 'Something went wrong';
  if (res.data && typeof res.data === 'object' && !Array.isArray(res.data) && Object.keys(res.data).length) {
    return `${res.message}: ` + Object.entries(res.data).map(([k, v]) => `${k} - ${v}`).join('; ');
  }
  return res.message || 'Something went wrong';
}

/** Download a file from an authenticated endpoint (browsers cannot send the token with a plain link). */
export async function download(url, params, fallbackName = 'download') {
  const res = await api.get(url, { params, responseType: 'blob' });
  const cd = res.headers['content-disposition'] || '';
  const m = /filename\*?=(?:UTF-8'')?"?([^";]+)"?/i.exec(cd);
  const name = m ? decodeURIComponent(m[1]) : fallbackName;
  const href = URL.createObjectURL(res.data);
  const a = document.createElement('a');
  a.href = href;
  a.download = name;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(href);
}

export default api;
