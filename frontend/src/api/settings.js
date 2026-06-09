import apiClient from './apiClient';

export const getSettings    = ()           => apiClient.get('/settings');
export const updateSetting  = (key, value) => apiClient.put(`/settings/${key}`, { value });
