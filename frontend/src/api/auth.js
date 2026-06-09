import apiClient from './apiClient';

export const login  = (username, password) =>
  apiClient.post('/auth/login', { username, password });

export const logout = () =>
  apiClient.post('/auth/logout');

export const me = () =>
  apiClient.get('/auth/me');
