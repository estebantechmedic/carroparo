import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Spin } from 'antd';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import AppLayout from './components/AppLayout';
import Login     from './pages/Login';
import Dashboard from './pages/Dashboard';
import Carts     from './pages/Carts';
import Opening   from './pages/Opening';
import Alerts    from './pages/Alerts';
import Catalog   from './pages/Catalog';
import Admin     from './pages/Admin';

function PrivateRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <Spin size="large" style={{ display: 'block', margin: '80px auto' }} />;
  return user ? children : <Navigate to="/login" replace />;
}

function AppRoutes() {
  const { user, loading } = useAuth();
  if (loading) return <Spin size="large" style={{ display: 'block', margin: '80px auto' }} />;

  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/" replace /> : <Login />} />
      <Route element={<PrivateRoute><AppLayout /></PrivateRoute>}>
        <Route path="/"           element={<Dashboard />} />
        <Route path="/alerts"     element={<Alerts />} />
        <Route path="/carts"      element={<Carts />} />
        <Route path="/opening/:id" element={<Opening />} />
        <Route path="/catalog"    element={<Catalog />} />
        <Route path="/admin"      element={<Admin />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}
