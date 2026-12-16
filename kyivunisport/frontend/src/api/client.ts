import axios from 'axios';

/** Єдиний HTTP-клієнт: базовий шлях /api та JWT із localStorage (FR-01). */
export const api = axios.create({ baseURL: '/api' });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
