import apiClient from './apiClient';

export const getExpiringLots = () => apiClient.get('/alerts/expiring');
