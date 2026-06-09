import { useEffect, useState } from 'react';
import {
  Table, Tag, Button, Modal, Form, Input, Select,
  DatePicker, Typography, Space, message, Spin
} from 'antd';
import { PlayCircleOutlined, SyncOutlined, PlusOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';
import { getCarts, createCart, getProtocols } from '../api/carts';
import { startOpening, getCartOpenings } from '../api/openings';
import { getUsers } from '../api/users';
import { useAuth } from '../contexts/AuthContext';

const { Title } = Typography;

const REASONS = [
  { value: 'CODIGO_AZUL',               label: 'Código Azul' },
  { value: 'CODIGO_ROJO',               label: 'Código Rojo' },
  { value: 'INCONFORMIDAD_VERIFICACION',label: 'Inconformidad en verificación' },
  { value: 'VERIFICACION_MENSUAL',      label: 'Verificación mensual' },
  { value: 'SUMINISTRO_INICIAL',        label: 'Suministro inicial de lo requerido' },
  { value: 'AUDITORIA',                 label: 'Auditoría' },
  { value: 'OTRO',                      label: 'Otro' },
];

export default function Carts() {
  const { user }                = useAuth();
  const canWrite                = user?.role === 'ADMIN' || user?.role === 'PHARMACIST';

  const [carts, setCarts]       = useState([]);
  const [users, setUsers]       = useState([]);
  const [protocols, setProtocols] = useState([]);
  const [loading, setLoading]   = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [selectedCart, setSelectedCart] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [reason, setReason]     = useState('');
  const [newCartOpen, setNewCartOpen] = useState(false);
  const [form]                  = Form.useForm();
  const [cartForm]              = Form.useForm();
  const navigate                = useNavigate();

  useEffect(() => {
    Promise.all([getCarts(), getUsers(), getProtocols()])
      .then(([cartsRes, usersRes, protocolsRes]) => {
        setCarts(cartsRes.data);
        setUsers(usersRes.data);
        setProtocols(protocolsRes.data);
      })
      .finally(() => setLoading(false));
  }, []);

  const handleStartClick = (cart) => {
    setSelectedCart(cart);
    form.resetFields();
    form.setFieldValue('openingDate', dayjs());
    setReason('');
    setModalOpen(true);
  };

  const handleContinueClick = async (cart) => {
    try {
      const { data } = await getCartOpenings(cart.id);
      const inProgress = data.find(o => o.status === 'IN_PROGRESS');
      if (inProgress) navigate(`/opening/${inProgress.id}`);
      else message.warning('No se encontró apertura en progreso');
    } catch {
      message.error('Error al buscar la apertura activa');
    }
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      const payload = {
        cartId:             selectedCart.id,
        openingDate:        values.openingDate.format('YYYY-MM-DD'),
        openingReason:      values.openingReason,
        otherReasonDetail:  values.otherReasonDetail || null,
        openingLockNumber:  values.openingLockNumber,
        verifiedById:       values.verifiedById || null,
        witnessedByName:    values.witnessedByName,
        witnessedByPosition:values.witnessedByPosition,
      };
      const { data } = await startOpening(payload);
      setModalOpen(false);
      navigate(`/opening/${data.id}`);
    } catch (e) {
      message.error(e.response?.data?.message || 'Error al iniciar apertura');
    } finally {
      setSubmitting(false);
    }
  };

  const handleCreateCart = async (values) => {
    setSubmitting(true);
    try {
      const { data } = await createCart({
        name:       values.name,
        location:   values.location,
        protocolId: values.protocolId || null,
      });
      message.success('Carro creado');
      setNewCartOpen(false);
      setCarts(prev => [...prev, data]);
    } catch (e) {
      message.error(e.response?.data?.message || 'Error al crear carro');
    } finally {
      setSubmitting(false);
    }
  };

  const columns = [
    { title: 'Nombre',     dataIndex: 'name' },
    { title: 'Ubicación',  dataIndex: 'location' },
    { title: 'Protocolo',  dataIndex: 'protocolName', render: v => v || '—' },
    { title: 'Candado',    dataIndex: 'currentSealNumber', render: v => v || '—' },
    {
      title: 'Estado',
      dataIndex: 'status',
      render: s => s === 'SEALED'
        ? <Tag color="blue">Sellado</Tag>
        : <Tag color="orange">Abierto</Tag>
    },
    {
      title: 'Acción',
      render: (_, cart) => cart.status === 'SEALED'
        ? (
          <Button
            type="primary" size="small"
            icon={<PlayCircleOutlined />}
            onClick={() => handleStartClick(cart)}
          >
            Iniciar verificación
          </Button>
        ) : (
          <Button
            size="small" icon={<SyncOutlined />}
            onClick={() => handleContinueClick(cart)}
          >
            Continuar
          </Button>
        )
    },
  ];

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '80px auto' }} />;

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Title level={4} style={{ margin: 0 }}>Carros de paro</Title>
        {canWrite && (
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => { cartForm.resetFields(); setNewCartOpen(true); }}
          >
            Nuevo carro
          </Button>
        )}
      </div>

      <Table
        dataSource={carts}
        columns={columns}
        rowKey="id"
        size="middle"
        pagination={false}
      />

      <Modal
        title={`Iniciar verificación — ${selectedCart?.name}`}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        footer={null}
        width={520}
        destroyOnClose
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit} style={{ marginTop: 16 }}>
          <Form.Item name="openingDate" label="Fecha" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
          </Form.Item>

          <Form.Item name="openingReason" label="Motivo" rules={[{ required: true, message: 'Selecciona el motivo' }]}>
            <Select options={REASONS} onChange={setReason} placeholder="Seleccionar motivo" />
          </Form.Item>

          {reason === 'OTRO' && (
            <Form.Item name="otherReasonDetail" label="Especificar motivo" rules={[{ required: true }]}>
              <Input />
            </Form.Item>
          )}

          <Form.Item name="openingLockNumber" label="Número de candado (apertura)" rules={[{ required: true }]}>
            <Input placeholder="Ej: CA-001" />
          </Form.Item>

          <Form.Item name="verifiedById" label="Verificado por">
            <Select
              allowClear
              placeholder="Seleccionar usuario (opcional)"
              options={users.map(u => ({ value: u.id, label: u.fullName }))}
            />
          </Form.Item>

          <Form.Item name="witnessedByName" label="Testigo">
            <Input placeholder="Nombre del testigo" />
          </Form.Item>

          <Form.Item name="witnessedByPosition" label="Cargo del testigo">
            <Input placeholder="Cargo" />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setModalOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>
                Iniciar
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
      {/* Modal nuevo carro */}
      <Modal
        title="Nuevo carro de paro"
        open={newCartOpen}
        onCancel={() => setNewCartOpen(false)}
        footer={null}
        destroyOnClose
        width={460}
      >
        <Form form={cartForm} layout="vertical" onFinish={handleCreateCart} style={{ marginTop: 16 }}>
          <Form.Item name="name" label="Nombre" rules={[{ required: true, message: 'El nombre es obligatorio' }]}>
            <Input placeholder="Ej: Carro de paro UCI" />
          </Form.Item>

          <Form.Item name="location" label="Ubicación" rules={[{ required: true, message: 'La ubicación es obligatoria' }]}>
            <Input placeholder="Ej: Urgencias piso 2" />
          </Form.Item>

          <Form.Item name="protocolId" label="Protocolo (opcional)">
            <Select
              allowClear
              placeholder="Seleccionar protocolo"
              options={protocols.map(p => ({ value: p.id, label: p.name }))}
            />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setNewCartOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>Crear</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
