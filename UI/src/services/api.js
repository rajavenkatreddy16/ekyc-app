import axios from 'axios';

const BASE_URL = 'http://localhost:8080/api/v1/verification';

const api = axios.create({
  baseURL: BASE_URL,
  headers: {
    'Accept': 'application/json'
  },
  withCredentials: false,
});

// Basic interceptor for errors and responses
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // Normalize error
    const message = error?.response?.data?.message || error.message || 'Network error';
    const status = error?.response?.status;
    const err = { message, status, original: error };
    return Promise.reject(err);
  }
);

export default api;
