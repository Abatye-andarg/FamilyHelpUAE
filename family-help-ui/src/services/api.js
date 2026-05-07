import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
});

// Interceptor to add JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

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
};

export const reputationService = {
  getReputation: (familyId) => api.get(`/reputations/${familyId}`),
};

export default api;
