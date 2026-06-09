import { Layout, Menu, Button, Avatar, Typography, theme } from 'antd';
import {
  DashboardOutlined, AlertOutlined, MedicineBoxOutlined,
  LogoutOutlined, UserOutlined, UnorderedListOutlined, SettingOutlined
} from '@ant-design/icons';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

const { Header, Sider, Content } = Layout;

const baseMenuItems = [
  { key: '/',        icon: <DashboardOutlined />,     label: 'Dashboard' },
  { key: '/alerts',  icon: <AlertOutlined />,          label: 'Alertas de vencimiento' },
  { key: '/carts',   icon: <MedicineBoxOutlined />,    label: 'Carros de paro' },
  { key: '/catalog', icon: <UnorderedListOutlined />,  label: 'Catálogo de ítems' },
];

const roleLabels = {
  ADMIN: 'Administrador', PHARMACIST: 'Farmacéutico',
  NURSE: 'Enfermería',   AUDITOR: 'Auditor'
};

export default function AppLayout() {
  const { user, logout }          = useAuth();
  const navigate                  = useNavigate();
  const location                  = useLocation();
  const { token: { colorBgContainer } } = theme.useToken();

  const menuItems = user?.role === 'ADMIN'
    ? [...baseMenuItems, { key: '/admin', icon: <SettingOutlined />, label: 'Administración' }]
    : baseMenuItems;

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider theme="dark" breakpoint="lg" collapsedWidth="0">
        <div style={{ padding: '16px 20px', color: 'white' }}>
          <Typography.Text strong style={{ color: 'white', fontSize: 16 }}>
            Carro de Paro
          </Typography.Text>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>

      <Layout>
        <Header style={{
          background: colorBgContainer, padding: '0 24px',
          display: 'flex', alignItems: 'center', justifyContent: 'flex-end',
          gap: 12, boxShadow: '0 1px 4px rgba(0,0,0,0.1)'
        }}>
          <Avatar icon={<UserOutlined />} />
          <span>
            <strong>{user?.fullName}</strong>
            {' · '}
            <Typography.Text type="secondary">
              {roleLabels[user?.role] || user?.role}
            </Typography.Text>
          </span>
          <Button
            icon={<LogoutOutlined />}
            onClick={handleLogout}
            size="small"
          >
            Salir
          </Button>
        </Header>

        <Content style={{ margin: 0, background: '#f5f5f5', minHeight: 'calc(100vh - 64px)' }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
}
