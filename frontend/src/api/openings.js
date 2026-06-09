import apiClient from './apiClient';

export const startOpening    = (data)         => apiClient.post('/openings', data);
export const getOpening      = (id)           => apiClient.get(`/openings/${id}`);
export const getCartOpenings = (cartId)       => apiClient.get(`/openings/cart/${cartId}`);
export const scanItem        = (id, barcode)  => apiClient.post(`/openings/${id}/scan`, { barcode });
export const completeOpening = (id, data)     => apiClient.post(`/openings/${id}/complete`, data);
export const getOpeningReport = (id)          => apiClient.get(`/openings/${id}/report`, { responseType: 'blob' });
