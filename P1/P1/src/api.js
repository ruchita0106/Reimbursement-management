 import axios from 'axios';

// Create axios instance with base URL
const api = axios.create({
  baseURL: '/api',
});

// Add request interceptor to include JWT token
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

// Auth APIs
export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  signup: (data) => api.post('/auth/signup', data),
};

// User APIs
export const userAPI = {
  createUser: (data) => api.post('/users', data),
  getAllUsers: () => api.get('/users'),
  getUserById: (id) => api.get(`/users/${id}`),
  assignRole: (id, data) => api.put(`/users/${id}/role`, data),
  assignManager: (id, data) => api.put(`/users/${id}/manager`, data),
};

// Expense APIs
export const expenseAPI = {
  submitExpense: (data) => api.post('/expenses', data),
  getMyExpenses: () => api.get('/expenses/my'),
  getMyExpensesByStatus: (status) => api.get(`/expenses/my/filter?status=${status}`),
  getMySummary: () => api.get('/expenses/my/summary'),
  getAllExpenses: (status) => status ? api.get(`/expenses?status=${status}`) : api.get('/expenses'),
  getDashboardSummary: () => api.get('/expenses/summary'),
  getExpenseById: (id) => api.get(`/expenses/${id}`),
  getTeamExpenses: (status) => status ? api.get(`/expenses/team?status=${status}`) : api.get('/expenses/team'),
  getPendingApprovals: () => api.get('/expenses/pending'),
  approveExpense: (id, data) => api.post(`/expenses/${id}/approve`, data),
  rejectExpense: (id, data) => api.post(`/expenses/${id}/reject`, data),
  getApprovalHistory: (id) => api.get(`/expenses/${id}/approval-history`),
  assignApprovalFlow: (id, flowId) => api.post(`/expenses/${id}/assign-flow`, { approvalFlowId: flowId }),
  uploadReceipt: (id, file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post(`/expenses/${id}/receipt`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  uploadReceiptWithOCR: (id, file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post(`/expenses/${id}/receipt-ocr`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

// Reports APIs
export const reportsAPI = {
  getMonthlyExpenseSummary: (year, month) => api.get(`/reports/monthly?year=${year}&month=${month}`),
  getEmployeeExpenseSummary: (year, month) => api.get(`/reports/my-monthly?year=${year}&month=${month}`),
  getAnnualSummary: (year) => api.get(`/reports/annual?year=${year}`),
  getDepartmentSummary: (managerId, year, month) => api.get(`/reports/department/${managerId}?year=${year}&month=${month}`),
};

// Approval Flow APIs
export const approvalFlowAPI = {
  createFlow: (data) => api.post('/approval-flows', data),
  getAllFlows: () => api.get('/approval-flows'),
  getFlowById: (id) => api.get(`/approval-flows/${id}`),
  updateFlow: (id, data) => api.put(`/approval-flows/${id}`, data),
  deleteFlow: (id) => api.delete(`/approval-flows/${id}`),
};

export default api;
