import apiClient from './apiClient';

export const getItems       = (params)  => apiClient.get('/items', { params });
export const createItem     = (data)    => apiClient.post('/items', data);
export const getItemLots    = (id)      => apiClient.get(`/items/${id}/lots`);
export const registerLot    = (data)    => apiClient.post('/items/lots', data);
export const getLotLabelUrl = (lotId)   => `http://localhost:8080/api/items/lots/${lotId}/label`;
export const getLotQrUrl    = (lotId)   => `http://localhost:8080/api/items/lots/${lotId}/qr`;
