import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
});

export const customerApi = {
  list: () => api.get('/api/customers'),
  get: (id: number | string) => api.get(`/api/customers/${id}`),
  create: (data: any) => api.post('/api/customers', data),
  updatePixKey: (id: number, pixKey: string) => api.patch(`/api/customers/${id}/pix-key`, { pixKey }),
  deposit: (id: number, amount: number) => api.post(`/api/customers/${id}/deposit`, { amount }),
};

export const cardApi = {
  getByCustomer: (customerId: number | string) => api.get(`/api/cartoes/customer/${customerId}`),
  activate: (customerId: number) => api.post(`/api/cartoes/activate/${customerId}`),
  deactivate: (customerId: number) => api.post(`/api/cartoes/deactivate/${customerId}`),
  loadBalance: (customerId: number, amount: number) => api.post(`/api/cartoes/load-balance/${customerId}`, null, { params: { amount } }),
};

export const pixApi = {
  transfer: (data: { originCustomerId: number; destinationPixKey: string; amount: number }) => api.post('/api/pix/transfer', data),
};

export const invoiceApi = {
  getByCustomer: (customerId: number | string) => api.get(`/api/faturas/customer/${customerId}`),
  purchase: (data: { customerId: number; amount: number; description: string }) => api.post('/api/faturas/purchase', data),
  payInvoice: (customerId: number, method: 'BANK_BALANCE' | 'CARD_DEPOSIT') => api.post('/api/faturas/pay-invoice', { customerId, method }),
  closeInvoice: (customerId: number) => api.post(`/api/faturas/close-invoice/${customerId}`),
};

export default api;
