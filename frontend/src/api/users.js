import apiClient from './apiClient';

export const getUsers       = ()              => apiClient.get('/users');
export const createUser     = (data)          => apiClient.post('/users', data);
export const toggleUser     = (id)            => apiClient.patch(`/users/${id}/toggle`);
export const changePassword = (id, password)  => apiClient.patch(`/users/${id}/password`, null, { params: { newPassword: password } });
