import axios from 'axios';

const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true,        // envía la cookie de sesión en cada petición
  headers: { 'Content-Type': 'application/json' },
});

// Si el servidor devuelve 401 en cualquier endpoint que NO sea de auth,
// redirige al login (sesión expirada a mitad del uso).
// Los endpoints /auth/* se excluyen porque AuthContext y Login ya manejan sus propios 401.
apiClient.interceptors.response.use(
  response => response,
  error => {
    const url = error.config?.url || '';
    if (error.response?.status === 401 && !url.includes('/auth/')) {
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
