import axios from 'axios';

// Base API URL - Change this for production
const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth APIs
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  logout: () => api.post('/auth/logout'),
};

// Task APIs
export const taskAPI = {
  getAllTasks: () => api.get('/tasks'),
  getTaskById: (id) => api.get(`/tasks/${id}`),
  createTask: (data) => api.post('/tasks', data),
  updateTask: (id, data) => api.put(`/tasks/${id}`, data),
  deleteTask: (id) => api.delete(`/tasks/${id}`),
  markAsCompleted: (id) => api.patch(`/tasks/${id}/complete`),
  markAsPending: (id) => api.patch(`/tasks/${id}/pending`),
  filterByStatus: (status) => api.get(`/tasks/filter/status?status=${status}`),
  filterByPriority: (priority) => api.get(`/tasks/filter/priority?priority=${priority}`),
  filterByCategory: (category) => api.get(`/tasks/filter/category?category=${category}`),
  searchTasks: (keyword) => api.get(`/tasks/search?keyword=${keyword}`),
  getStatistics: () => api.get('/tasks/statistics'),
  getTasksPaginated: (page, size) => api.get(`/tasks/paginated?page=${page}&size=${size}`),
};

export default api;