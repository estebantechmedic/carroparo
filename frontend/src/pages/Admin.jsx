import { useEffect, useState } from 'react';
import {
  Table, Tag, Button, Modal, Form, Input, Select,
  InputNumber, Typography, Space, message, Tabs, Card, Spin
} from 'antd';
import { PlusOutlined, LockOutlined } from '@ant-design/icons';
import { getUsers, createUser, toggleUser, changePassword } from '../api/users';
import { getSettings, updateSetting } from '../api/settings';
import { getProtocols, createProtocol, addProtocolItem } from '../api/carts';
import { getItems } from '../api/items';

const { Title, Text } = Typography;

const ROLES = [
  { value: 'ADMIN',      label: 'Administrador' },
  { value: 'PHARMACIST', label: 'Químico Farmacéutico' },
  { value: 'NURSE',      label: 'Enfermero/a' },
  { value: 'AUDITOR',    label: 'Auditor' },
];

const ROLE_COLORS = {
  ADMIN: 'purple', PHARMACIST: 'blue', NURSE: 'green', AUDITOR: 'default',
};

// ── Pestaña usuarios ─────────────────────────────────────────────────────────

function UsersTab() {
  const [users, setUsers]             = useState([]);
  const [loading, setLoading]         = useState(true);
  const [newUserOpen, setNewUserOpen] = useState(false);
  const [pwdOpen, setPwdOpen]         = useState(false);
  const [selectedUser, setSelectedUser] = useState(null);
  const [submitting, setSubmitting]   = useState(false);
  const [newUserForm]                 = Form.useForm();
  const [pwdForm]                     = Form.useForm();

  const load = () =>
    getUsers().then(r => setUsers(r.data)).finally(() => setLoading(false));

  useEffect(() => { load(); }, []);

  const handleCreate = async (values) => {
    setSubmitting(true);
    try {
      await createUser(values);
      message.success('Usuario creado');
      setNewUserOpen(false);
      load();
    } catch (e) {
      message.error(e.response?.data?.message || 'Error al crear usuario');
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggle = async (user) => {
    try {
      await toggleUser(user.id);
      message.success(`Usuario ${user.enabled ? 'desactivado' : 'activado'}`);
      load();
    } catch {
      message.error('Error al cambiar estado');
    }
  };

  const handlePasswordSubmit = async (values) => {
    setSubmitting(true);
    try {
      await changePassword(selectedUser.id, values.newPassword);
      message.success('Contraseña actualizada');
      setPwdOpen(false);
    } catch {
      message.error('Error al cambiar contraseña');
    } finally {
      setSubmitting(false);
    }
  };

  const columns = [
    { title: 'Usuario',    dataIndex: 'username' },
    { title: 'Nombre',     dataIndex: 'fullName' },
    { title: 'Cargo',      dataIndex: 'position',        render: v => v || '—' },
    {
      title: 'Rol',
      dataIndex: 'role',
      render: (role, row) => <Tag color={ROLE_COLORS[role]}>{row.roleDisplayName}</Tag>,
    },
    {
      title: 'Estado',
      dataIndex: 'enabled',
      render: v => v
        ? <Tag color="green">Activo</Tag>
        : <Tag color="red">Inactivo</Tag>,
    },
    {
      title: 'Acciones',
      render: (_, user) => (
        <Space>
          <Button
            size="small"
            onClick={() => handleToggle(user)}
          >
            {user.enabled ? 'Desactivar' : 'Activar'}
          </Button>
          <Button
            size="small"
            icon={<LockOutlined />}
            onClick={() => { setSelectedUser(user); pwdForm.resetFields(); setPwdOpen(true); }}
          >
            Contraseña
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 16 }}>
        <Button
          type="primary" icon={<PlusOutlined />}
          onClick={() => { newUserForm.resetFields(); setNewUserOpen(true); }}
        >
          Nuevo usuario
        </Button>
      </div>

      <Table
        dataSource={users}
        columns={columns}
        rowKey="id"
        loading={loading}
        size="middle"
        pagination={false}
      />

      {/* Modal nuevo usuario */}
      <Modal
        title="Nuevo usuario"
        open={newUserOpen}
        onCancel={() => setNewUserOpen(false)}
        footer={null}
        destroyOnClose
        width={480}
      >
        <Form form={newUserForm} layout="vertical" onFinish={handleCreate} style={{ marginTop: 16 }}>
          <Form.Item name="username" label="Usuario" rules={[{ required: true }]}>
            <Input autoComplete="off" />
          </Form.Item>
          <Form.Item name="password" label="Contraseña" rules={[{ required: true, min: 6, message: 'Mínimo 6 caracteres' }]}>
            <Input.Password autoComplete="new-password" />
          </Form.Item>
          <Form.Item name="fullName" label="Nombre completo" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="position" label="Cargo">
            <Input />
          </Form.Item>
          <Form.Item name="role" label="Rol" rules={[{ required: true, message: 'Selecciona un rol' }]}>
            <Select options={ROLES} placeholder="Seleccionar rol" />
          </Form.Item>
          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setNewUserOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>Crear</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      {/* Modal cambio de contraseña */}
      <Modal
        title={`Cambiar contraseña — ${selectedUser?.fullName}`}
        open={pwdOpen}
        onCancel={() => setPwdOpen(false)}
        footer={null}
        destroyOnClose
        width={400}
      >
        <Form form={pwdForm} layout="vertical" onFinish={handlePasswordSubmit} style={{ marginTop: 16 }}>
          <Form.Item name="newPassword" label="Nueva contraseña" rules={[{ required: true, min: 6, message: 'Mínimo 6 caracteres' }]}>
            <Input.Password autoComplete="new-password" />
          </Form.Item>
          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setPwdOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>Guardar</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

// ── Pestaña configuración ────────────────────────────────────────────────────

const ALERT_KEY = 'alert_days_before_expiry';

function SettingsTab() {
  const [settings, setSettings] = useState([]);
  const [loading, setLoading]   = useState(true);
  const [saving, setSaving]     = useState(false);
  const [alertDays, setAlertDays] = useState(90);

  useEffect(() => {
    getSettings()
      .then(r => {
        setSettings(r.data);
        const s = r.data.find(x => x.key === ALERT_KEY);
        if (s) setAlertDays(parseInt(s.value, 10));
      })
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async () => {
    setSaving(true);
    try {
      await updateSetting(ALERT_KEY, String(alertDays));
      message.success('Configuración guardada');
    } catch {
      message.error('Error al guardar');
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <Spin />;

  const alertSetting = settings.find(s => s.key === ALERT_KEY);

  return (
    <Card style={{ maxWidth: 480 }}>
      <Title level={5} style={{ marginTop: 0 }}>Alertas de vencimiento</Title>
      <Text type="secondary" style={{ display: 'block', marginBottom: 16 }}>
        {alertSetting?.description || 'Días de anticipación para alertar sobre lotes próximos a vencer'}
      </Text>
      <Space>
        <InputNumber
          min={1}
          max={365}
          value={alertDays}
          onChange={v => setAlertDays(v)}
          addonAfter="días"
          style={{ width: 160 }}
        />
        <Button type="primary" onClick={handleSave} loading={saving}>
          Guardar
        </Button>
      </Space>
    </Card>
  );
}

// ── Pestaña protocolos ───────────────────────────────────────────────────────

function ProtocolsTab() {
  const [protocols, setProtocols]         = useState([]);
  const [loading, setLoading]             = useState(true);
  const [newProtoOpen, setNewProtoOpen]   = useState(false);
  const [manageOpen, setManageOpen]       = useState(false);
  const [selectedProto, setSelectedProto] = useState(null);
  const [catalogItems, setCatalogItems]   = useState([]);
  const [submitting, setSubmitting]       = useState(false);
  const [protoForm]                       = Form.useForm();
  const [itemForm]                        = Form.useForm();

  const load = () =>
    getProtocols().then(r => setProtocols(r.data)).finally(() => setLoading(false));

  useEffect(() => { load(); }, []);

  const handleCreateProtocol = async (values) => {
    setSubmitting(true);
    try {
      await createProtocol({ name: values.name, description: values.description || null });
      message.success('Protocolo creado');
      setNewProtoOpen(false);
      load();
    } catch (e) {
      message.error(e.response?.data?.message || 'Error al crear protocolo');
    } finally {
      setSubmitting(false);
    }
  };

  const handleAddItem = async (values) => {
    setSubmitting(true);
    try {
      const { data: updated } = await addProtocolItem(selectedProto.id, {
        itemCatalogId:    values.itemCatalogId,
        requiredQuantity: values.requiredQuantity,
        notes:            values.notes || null,
      });
      message.success('Ítem agregado');
      itemForm.resetFields();
      itemForm.setFieldValue('requiredQuantity', 1);
      setSelectedProto(updated);
      setProtocols(prev => prev.map(p => p.id === updated.id ? updated : p));
    } catch (e) {
      message.error(e.response?.data?.message || 'Error al agregar ítem');
    } finally {
      setSubmitting(false);
    }
  };

  const openManage = (proto) => {
    setSelectedProto(proto);
    itemForm.resetFields();
    itemForm.setFieldValue('requiredQuantity', 1);
    getItems().then(r => setCatalogItems(r.data));
    setManageOpen(true);
  };

  const currentItemCols = [
    { title: 'Ítem',     dataIndex: 'itemName',        ellipsis: true },
    { title: 'Cantidad', dataIndex: 'requiredQuantity', width: 90 },
    { title: 'Notas',    dataIndex: 'notes',            render: v => v || '—', ellipsis: true },
  ];

  const columns = [
    { title: 'Nombre',      dataIndex: 'name' },
    { title: 'Descripción', dataIndex: 'description', render: v => v || '—' },
    {
      title: 'Estado',
      dataIndex: 'active',
      width: 100,
      render: v => v ? <Tag color="green">Activo</Tag> : <Tag color="default">Inactivo</Tag>,
    },
    {
      title: 'Ítems',
      dataIndex: 'items',
      width: 80,
      render: items => <Tag>{items?.length ?? 0}</Tag>,
    },
    {
      title: 'Acciones',
      width: 140,
      render: (_, proto) => (
        <Button size="small" onClick={() => openManage(proto)}>
          Gestionar ítems
        </Button>
      ),
    },
  ];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 16 }}>
        <Button
          type="primary" icon={<PlusOutlined />}
          onClick={() => { protoForm.resetFields(); setNewProtoOpen(true); }}
        >
          Nuevo protocolo
        </Button>
      </div>

      <Table
        dataSource={protocols}
        columns={columns}
        rowKey="id"
        loading={loading}
        size="middle"
        pagination={false}
      />

      {/* Modal nuevo protocolo */}
      <Modal
        title="Nuevo protocolo"
        open={newProtoOpen}
        onCancel={() => setNewProtoOpen(false)}
        footer={null}
        destroyOnClose
        width={460}
      >
        <Form form={protoForm} layout="vertical" onFinish={handleCreateProtocol} style={{ marginTop: 16 }}>
          <Form.Item name="name" label="Nombre" rules={[{ required: true, message: 'El nombre es obligatorio' }]}>
            <Input placeholder="Ej: Protocolo UCI Adultos" />
          </Form.Item>
          <Form.Item name="description" label="Descripción">
            <Input.TextArea rows={3} placeholder="Descripción del protocolo (opcional)" />
          </Form.Item>
          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setNewProtoOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>Crear</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      {/* Modal gestionar ítems del protocolo */}
      <Modal
        title={`Ítems del protocolo — ${selectedProto?.name}`}
        open={manageOpen}
        onCancel={() => setManageOpen(false)}
        footer={<Button onClick={() => setManageOpen(false)}>Cerrar</Button>}
        width={620}
        destroyOnClose
      >
        {selectedProto?.items?.length
          ? (
            <Table
              dataSource={selectedProto.items}
              columns={currentItemCols}
              rowKey="itemCatalogId"
              size="small"
              pagination={false}
              style={{ marginBottom: 24 }}
            />
          ) : (
            <Text type="secondary" style={{ display: 'block', marginBottom: 24 }}>
              Este protocolo aún no tiene ítems. Agrega el primero a continuación.
            </Text>
          )
        }

        <Text strong style={{ display: 'block', marginBottom: 12 }}>Agregar ítem</Text>
        <Form form={itemForm} layout="vertical" onFinish={handleAddItem}>
          <Form.Item name="itemCatalogId" label="Ítem del catálogo" rules={[{ required: true, message: 'Selecciona un ítem' }]}>
            <Select
              showSearch
              placeholder="Buscar por nombre"
              optionFilterProp="label"
              options={catalogItems.map(i => ({ value: i.id, label: i.name }))}
            />
          </Form.Item>
          <Space style={{ width: '100%' }} align="start">
            <Form.Item name="requiredQuantity" label="Cantidad requerida" rules={[{ required: true }]} style={{ width: 160 }}>
              <InputNumber min={1} style={{ width: '100%' }} />
            </Form.Item>
            <Form.Item name="notes" label="Notas" style={{ flex: 1, minWidth: 200 }}>
              <Input placeholder="Observaciones (opcional)" />
            </Form.Item>
          </Space>
          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Button type="primary" htmlType="submit" icon={<PlusOutlined />} loading={submitting}>
              Agregar ítem
            </Button>
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

// ── Página ───────────────────────────────────────────────────────────────────

export default function Admin() {
  return (
    <div style={{ padding: 24 }}>
      <Title level={4} style={{ marginBottom: 16 }}>Administración</Title>
      <Tabs
        defaultActiveKey="users"
        items={[
          { key: 'users',     label: 'Usuarios',      children: <UsersTab /> },
          { key: 'protocols', label: 'Protocolos',    children: <ProtocolsTab /> },
          { key: 'settings',  label: 'Configuración', children: <SettingsTab /> },
        ]}
      />
    </div>
  );
}
