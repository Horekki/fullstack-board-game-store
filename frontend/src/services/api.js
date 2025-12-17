import axios from 'axios';

// Базовый URL бэкенда
const API_BASE_URL = 'http://localhost:8090/api';

// Создаём экземпляр axios с базовой конфигурацией
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Перехватчик для добавления JWT токена к запросам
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

// Перехватчик для обработки ошибок
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const url = error.config?.url || '';
      // Публичные эндпоинты, которые не требуют редиректа при 401
      const publicEndpoints = [
        '/auth/',
        '/games/',
        '/categories/',
        '/pickup-points/',
        '/reviews/game/', // GET отзывы игры - публичные
      ];
      
      // Проверяем, является ли это публичным эндпоинтом
      const isPublicEndpoint = publicEndpoints.some(endpoint => url.includes(endpoint));
      
      // Если это не публичный эндпоинт, делаем редирект
      if (!isPublicEndpoint) {
        // Токен невалиден или истёк
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        // Используем setTimeout чтобы не блокировать текущую обработку ошибки
        setTimeout(() => {
          window.location.href = '/login';
        }, 0);
      }
    }
    return Promise.reject(error);
  }
);

// API методы для аутентификации
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
};

// API методы для игр
export const gamesAPI = {
  getAll: (params) => api.get('/games', { params }),
  getById: (id) => api.get(`/games/${id}`),
  search: (data) => api.post('/games/search', data),
  create: (data) => api.post('/games', data),
  update: (id, data) => api.put(`/games/${id}`, data),
  delete: (id) => api.delete(`/games/${id}`),
};

// API методы для категорий
export const categoriesAPI = {
  getAll: () => api.get('/categories'),
  getById: (id) => api.get(`/categories/${id}`),
  create: (data) => api.post('/categories', data),
  update: (id, data) => api.put(`/categories/${id}`, data),
  delete: (id) => api.delete(`/categories/${id}`),
};

// API методы для корзины
export const cartAPI = {
  get: () => api.get('/cart'),
  add: (data) => api.post('/cart', data),
  update: (id, quantity) => api.put(`/cart/${id}`, null, { params: { quantity } }),
  remove: (id) => api.delete(`/cart/${id}`),
  clear: () => api.delete('/cart'),
};

// API методы для избранного
export const favoritesAPI = {
  get: () => api.get('/favorites'),
  add: (gameId) => api.post(`/favorites/${gameId}`),
  remove: (gameId) => api.delete(`/favorites/${gameId}`),
  isFavorite: (gameId) => api.get(`/favorites/check/${gameId}`),
};

// API методы для заказов
export const ordersAPI = {
  getMyOrders: (params) => api.get('/orders/my', { params }),
  getById: (id) => api.get(`/orders/${id}`),
  create: (data) => api.post('/orders', data),
};

// API методы для отзывов
export const reviewsAPI = {
  getByGameId: (gameId) => api.get(`/reviews/game/${gameId}`),
  getById: (id) => api.get(`/reviews/${id}`),
  getMyReview: (gameId) => api.get(`/reviews/my/game/${gameId}`),
  create: (gameId, data) => api.post(`/reviews/game/${gameId}`, data),
  update: (id, data) => api.put(`/reviews/${id}`, data),
  delete: (id) => api.delete(`/reviews/${id}`),
};

// API методы для пользователя
export const userAPI = {
  getCurrent: () => api.get('/user/me'),
  update: (data) => api.put('/user/me', data),
};

// API методы для админа
export const adminAPI = {
  getAllUsers: (params) => api.get('/admin/users', { params }),
  getUserById: (id) => api.get(`/admin/users/${id}`),
  toggleUserBlock: (id, isBlocked) => api.put(`/admin/users/${id}/block`, null, { params: { isBlocked } }),
  updateUserRole: (id, data) => api.put(`/admin/users/${id}/role`, data),
  getAllOrders: (params) => api.get('/orders', { params }), // Админ использует /orders без /my
  updateOrderStatus: (id, data) => api.put(`/orders/${id}/status`, data),
  getSalesAnalytics: () => api.get('/admin/analytics/sales'),
  getReviewAnalytics: () => api.get('/admin/analytics/reviews'),
  getPaymentAnalytics: () => api.get('/admin/analytics/payments'),
};

// API методы для пунктов выдачи
export const pickupPointsAPI = {
  getAll: () => api.get('/pickup-points'),
};

// API методы для платежей
export const paymentsAPI = {
  createPayment: (orderId) => api.post(`/payments/create/${orderId}`),
  confirmPayment: (data) => api.post('/payments/confirm', null, { 
    params: { orderId: data.orderId, paymentIntentId: data.paymentIntentId } 
  }),
};

export default api;

