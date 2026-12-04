import axios from 'axios';

// Set VITE_API_BASE_URL in Vercel (e.g. https://api-familyhelp.abat.dev/api).
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'https://localhost:8443/api';

const api = axios.create({
  baseURL: API_BASE_URL,
});

// The API runs on a free host that sleeps when idle; the first request can take
// up to a minute. Requests slower than SLOW_MS are reported so the UI can explain.
const SLOW_MS = 3000;
let slowRequests = 0;
const reportSlow = (delta) => {
  slowRequests += delta;
  window.dispatchEvent(new CustomEvent('API_SLOW', { detail: slowRequests > 0 }));
};

const finishRequest = (config) => {
  if (!config) return;
  clearTimeout(config.slowTimer);
  if (config.markedSlow) reportSlow(-1);
};

// Interceptor to add JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  config.slowTimer = setTimeout(() => {
    config.markedSlow = true;
    reportSlow(1);
  }, SLOW_MS);
  return config;
});

api.interceptors.response.use(
  (response) => {
    finishRequest(response.config);
    return response;
  },
  (error) => {
    finishRequest(error.config);
    return Promise.reject(error);
  }
);

// Start waking the server as soon as the site opens. Any reply (even 401) means it is up.
export const wakeServer = () => api.get('/categories').catch(() => {});

export const authService = {
  login: (email, password) => api.post('/auth/signin', { email, password }),
  signup: (userData) => api.post('/auth/signup', userData),
};

export const categoryService = {
  getAll: () => api.get('/categories'),
  create: (name) => api.post('/categories', { name }),
};

export const helpService = {
  getOffers: () => api.get('/offers'),
  getRequests: () => api.get('/requests'),
  createOffer: (offer) => api.post('/offers', offer),
  createRequest: (request) => api.post('/requests', request),
};

export const taskService = {
  getTasks: (params) => api.get('/tasks', { params }),
  createTask: (task) => api.post('/tasks', task),
  completeTask: (taskId) => api.put(`/tasks/${taskId}`, { status: 'COMPLETED' }),
};

export const reputationService = {
  getReputation: (familyId) => api.get(`/reputations/${familyId}`),
};

export const feedbackService = {
  // Get all feedback for a target family (to display reviews)
  getByTarget: (targetFamilyId) => api.get('/feedback', { params: { targetFamilyId } }),
  // Check if current user already rated a specific task
  getByTask: (helpTaskId) => api.get('/feedback', { params: { helpTaskId } }),
  // Submit a new rating
  submit: (payload) => api.post('/feedback', payload),
};

export default api;
