import { useEffect, useState } from 'react';
import {
  Table, Tag, Input, InputNumber, Select, Typography, Spin,
  Space, Tooltip, Button, Modal, Form, Switch, DatePicker, message
} from 'antd';
import { SearchOutlined, BarcodeOutlined, PlusOutlined, QrcodeOutlined, PrinterOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { getItems, createItem, getItemLots, registerLot, getLotLabelUrl, getLotQrUrl } from '../api/items';
import { printLotQrLabel } from '../utils/brotherPrint';
import { useAuth } from '../contexts/AuthContext';

const { Title } = Typography;

const CATEGORIES = [
  { value: 'MEDICATION',           label: 'Medicamento' },
  { value: 'IV_SOLUTION',          label: 'Solución Intravenosa' },
  { value: 'MEDICAL_DEVICE',       label: 'Dispositivo Médico' },
  { value: 'BIOMEDICAL_EQUIPMENT', label: 'Equipo Biomédico' },
  { value: 'OTHER',                label: 'Otro' },
];

// ── Tabla de lotes (fila expandida) ─────────────────────────────────────────

function LotsTable({ item, canWrite }) {
  const [lots, setLots]       = useState(null);
  const [loading, setLoading] = useState(true);
  const [lotOpen, setLotOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [qrLot, setQrLot]       = useState(null);
  const [copies, setCopies]     = useState(1);
  const [printing, setPrinting] = useState(false);
  const [form]                = Form.useForm();

  const loadLots = () =>
    getItemLots(item.id)
      .then(res => setLots(res.data))
      .finally(() => setLoading(false));

  useEffect(() => { loadLots(); }, [item.id]);

  const handleRegisterLot = async (values) => {
    setSubmitting(true);
    try {
      await registerLot({
        itemCatalogId: item.id,
        lotNumber:     values.lotNumber,
        expirationDate: values.expirationDate.format('YYYY-MM-DD'),
      });
      message.success('Lote registrado');
      setLotOpen(false);
      setLoading(true);
      loadLots();
    } catch (e) {
      message.error(e.response?.data?.message || 'Error al registrar lote');
    } finally {
      setSubmitting(false);
    }
  };

  const handlePrintQr = async () => {
    setPrinting(true);
    try {
      await printLotQrLabel(qrLot, copies);
      message.success('Enviado a imprimir');
    } catch (e) {
      console.error('[b-PAC] Error al imprimir:', e);
      message.error(e.message || 'Error desconocido al imprimir', 8);
    } finally {
      setPrinting(false);
    }
  };

  if (loading) return <Spin size="small" />;

  const cols = [
    { title: 'Lote',        dataIndex: 'lotNumber' },
    { title: 'Barcode',     dataIndex: 'internalBarcode' },
    { title: 'Vencimiento', dataIndex: 'expirationDate' },
    {
      title: 'Estado',
      dataIndex: 'expiringSoon',
      render: v => v
        ? <Tag color="orange">Por vencer</Tag>
        : <Tag color="green">Vigente</Tag>,
    },
    {
      title: 'Etiqueta',
      render: (_, lot) => (
        <Space>
          <Tooltip title="Ver etiqueta de barcode">
            <Button
              size="small"
              icon={<BarcodeOutlined />}
              onClick={() => window.open(getLotLabelUrl(lot.id), '_blank')}
            />
          </Tooltip>
          <Tooltip title="Ver código QR">
            <Button
              size="small"
              icon={<QrcodeOutlined />}
              onClick={() => setQrLot(lot)}
            />
          </Tooltip>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ marginLeft: 48, marginBottom: 8 }}>
      {canWrite && item.requiresLot && (
        <Button
          size="small"
          icon={<PlusOutlined />}
          style={{ marginBottom: 8 }}
          onClick={() => { form.resetFields(); setLotOpen(true); }}
        >
          Agregar lote
        </Button>
      )}

      {!lots?.length
        ? <Typography.Text type="secondary">Sin lotes registrados</Typography.Text>
        : <Table dataSource={lots} columns={cols} rowKey="id" size="small" pagination={false} />
      }

      <Modal
        title={`Código QR — ${qrLot?.internalBarcode}`}
        open={!!qrLot}
        onCancel={() => { setQrLot(null); setCopies(1); }}
        width={280}
        centered
        footer={
          <Button
            type="primary"
            icon={<PrinterOutlined />}
            loading={printing}
            onClick={handlePrintQr}
          >
            Imprimir en PT-P750W
          </Button>
        }
      >
        {qrLot && (
          <div style={{ textAlign: 'center', padding: '16px 0' }}>
            <img
              src={getLotQrUrl(qrLot.id)}
              alt="QR del lote"
              style={{ width: 200, height: 200 }}
            />
            <div style={{ marginTop: 8, fontSize: 12, color: '#666' }}>
              {qrLot.internalBarcode}
            </div>
            <div style={{ marginTop: 16 }}>
              <span style={{ fontSize: 13, marginRight: 8 }}>Copias:</span>
              <InputNumber
                min={1}
                max={99}
                value={copies}
                onChange={v => setCopies(v || 1)}
                style={{ width: 80 }}
              />
            </div>
          </div>
        )}
      </Modal>

      <Modal
        title={`Agregar lote — ${item.name}`}
        open={lotOpen}
        onCancel={() => setLotOpen(false)}
        footer={null}
        destroyOnClose
        width={400}
      >
        <Form form={form} layout="vertical" onFinish={handleRegisterLot} style={{ marginTop: 16 }}>
          <Form.Item name="lotNumber" label="Número de lote" rules={[{ required: true }]}>
            <Input placeholder="Ej: LOT-2024-001" />
          </Form.Item>
          <Form.Item
            name="expirationDate"
            label="Fecha de vencimiento"
            rules={[
              { required: true },
              { validator: (_, v) => v && v.isAfter(dayjs()) ? Promise.resolve() : Promise.reject('Debe ser una fecha futura') },
            ]}
          >
            <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" disabledDate={d => d && d.isBefore(dayjs(), 'day')} />
          </Form.Item>
          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setLotOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>Registrar</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

// ── Página principal ─────────────────────────────────────────────────────────

export default function Catalog() {
  const { user }                    = useAuth();
  const canWrite                    = user?.role === 'ADMIN' || user?.role === 'PHARMACIST';

  const [items, setItems]           = useState([]);
  const [loading, setLoading]       = useState(true);
  const [search, setSearch]         = useState('');
  const [category, setCategory]     = useState(null);
  const [newItemOpen, setNewItemOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [form]                      = Form.useForm();

  const load = (params = {}) => {
    setLoading(true);
    getItems(params)
      .then(res => setItems(res.data))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleSearch = (value) => {
    setSearch(value);
    setCategory(null);
    load(value ? { search: value } : {});
  };

  const handleCategory = (value) => {
    setCategory(value);
    setSearch('');
    load(value ? { category: value } : {});
  };

  const handleCreateItem = async (values) => {
    setSubmitting(true);
    try {
      await createItem({
        name:            values.name,
        category:        values.category,
        invimaRegistry:  values.invimaRegistry || null,
        inventoryCode:   values.inventoryCode  || null,
        requiresLot:     values.requiresLot ?? true,
      });
      message.success('Ítem creado');
      setNewItemOpen(false);
      load(category ? { category } : search ? { search } : {});
    } catch (e) {
      message.error(e.response?.data?.message || 'Error al crear ítem');
    } finally {
      setSubmitting(false);
    }
  };

  const columns = [
    {
      title: 'Nombre',
      dataIndex: 'name',
      sorter: (a, b) => a.name.localeCompare(b.name),
    },
    { title: 'Categoría',      dataIndex: 'categoryDisplayName' },
    { title: 'Cód. INVIMA',    dataIndex: 'invimaRegistry',  render: v => v || '—' },
    { title: 'Cód. inventario',dataIndex: 'inventoryCode',   render: v => v || '—' },
    {
      title: 'Requiere lote',
      dataIndex: 'requiresLot',
      render: v => v ? <Tag color="blue">Sí</Tag> : <Tag color="default">No</Tag>,
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Title level={4} style={{ margin: 0 }}>Catálogo de ítems</Title>
        {canWrite && (
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => { form.resetFields(); form.setFieldValue('requiresLot', true); setNewItemOpen(true); }}
          >
            Nuevo ítem
          </Button>
        )}
      </div>

      <Space style={{ marginBottom: 16 }}>
        <Input.Search
          placeholder="Buscar por nombre"
          allowClear
          value={search}
          onChange={e => !e.target.value && load()}
          onSearch={handleSearch}
          prefix={<SearchOutlined />}
          style={{ width: 260 }}
        />
        <Select
          allowClear
          placeholder="Filtrar por categoría"
          value={category}
          options={CATEGORIES}
          onChange={handleCategory}
          style={{ width: 220 }}
        />
      </Space>

      <Table
        dataSource={items}
        columns={columns}
        rowKey="id"
        loading={loading}
        size="middle"
        pagination={{ pageSize: 20, showSizeChanger: false }}
        expandable={{
          expandedRowRender: record => <LotsTable item={record} canWrite={canWrite} />,
          rowExpandable: () => true,
        }}
      />

      {/* Modal nuevo ítem */}
      <Modal
        title="Nuevo ítem"
        open={newItemOpen}
        onCancel={() => setNewItemOpen(false)}
        footer={null}
        destroyOnClose
        width={500}
      >
        <Form form={form} layout="vertical" onFinish={handleCreateItem} style={{ marginTop: 16 }}>
          <Form.Item name="name" label="Nombre" rules={[{ required: true, message: 'El nombre es obligatorio' }]}>
            <Input placeholder="Ej: Adrenalina 1mg/mL" />
          </Form.Item>

          <Form.Item name="category" label="Categoría" rules={[{ required: true, message: 'Selecciona la categoría' }]}>
            <Select options={CATEGORIES} placeholder="Seleccionar categoría" />
          </Form.Item>

          <Form.Item name="invimaRegistry" label="Registro INVIMA">
            <Input placeholder="Ej: INVIMA2020M-0012345" />
          </Form.Item>

          <Form.Item name="inventoryCode" label="Código de inventario">
            <Input placeholder="Ej: TM-UG-026" />
          </Form.Item>

          <Form.Item name="requiresLot" label="Requiere manejo de lote" valuePropName="checked">
            <Switch checkedChildren="Sí" unCheckedChildren="No" defaultChecked />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setNewItemOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>Crear</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
