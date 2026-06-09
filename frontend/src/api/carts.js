import apiClient from './apiClient';

export const getCarts          = ()         => apiClient.get('/carts');
export const getCart           = (id)       => apiClient.get(`/carts/${id}`);
export const createCart        = (data)     => apiClient.post('/carts', data);
export const getProtocols      = ()         => apiClient.get('/protocols');
export const createProtocol    = (data)     => apiClient.post('/protocols', data);
export const addProtocolItem   = (id, data) => apiClient.post(`/protocols/${id}/items`, data);
