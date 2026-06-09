import { useEffect, useRef, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Typography, Input, Table, Tag, Progress, Button, Modal,
  Form, Space, message, Spin, Descriptions, Divider, Alert
} from 'antd';
import { CheckCircleOutlined, LockOutlined, FilePdfOutlined } from '@ant-design/icons';
import { getOpening, scanItem, completeOpening, getOpeningReport } from '../api/openings';

const { Title, Text } = Typography;

const STATUS_COLORS = {
  OK:       'success',
  MISSING:  'error',
  EXTRA:    'warning',
};

const STATUS_LABELS = {
  OK:       'OK',
  MISSING:  'Faltante',
  EXTRA:    'Extra',
};

export default function Opening() {
  const { id }                          = useParams();
  const navigate                        = useNavigate();
  const barcodeRef                      = useRef(null);
  const [opening, setOpening]           = useState(null);
  const [loading, setLoading]           = useState(true);
  const [barcode, setBarcode]           = useState('');
  const [scanning, setScanning]         = useState(false);
  const [completeOpen, setCompleteOpen] = useState(false);
  const [completing, setCompleting]     = useState(false);
  const [downloading, setDownloading]   = useState(false);
  const [form]                          = Form.useForm();

  const load = () =>
    getOpening(id)
      .then(res => setOpening(res.data))
      .catch(() => message.error('Error al cargar apertura'))
      .finally(() => setLoading(false));

  useEffect(() => { load(); }, [id]);

  useEffect(() => {
    if (!loading) barcodeRef.current?.focus();
  }, [loading]);

  const handleScan = async (e) => {
    if (e.key !== 'Enter' || !barcode.trim()) return;
    setScanning(true);
    try {
      await scanItem(id, barcode.trim());
      setBarcode('');
      await load();
    } catch (err) {
      message.error(err.response?.data?.message || 'Error al escanear');
    } finally {
      setScanning(false);
      barcodeRef.current?.focus();
    }
  };

  const handleDownloadPdf = async () => {
    setDownloading(true);
    try {
      const res = await getOpeningReport(id);
      const url = URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
      const a   = document.createElement('a');
      a.href     = url;
      a.download = `auditoria-${id}.pdf`;
      a.click();
      URL.revokeObjectURL(url);
    } catch {
      message.error('Error al generar el reporte');
    } finally {
      setDownloading(false);
    }
  };

  const handleComplete = async (values) => {
    setCompleting(true);
    try {
      await completeOpening(id, {
        closingLockNumber: values.closingLockNumber,
        notes:             values.notes || null,
      });
      message.success('Verificación completada');
      navigate('/carts');
    } catch (err) {
      message.error(err.response?.data?.message || 'Error al completar');
    } finally {
      setCompleting(false);
    }
  };

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '80px auto' }} />;
  if (!opening) return null;

  const isDone      = opening.status !== 'IN_PROGRESS';
  const hasProtocol = opening.totalRequired > 0;
  const pct         = hasProtocol
    ? Math.round((opening.totalFound / opening.totalRequired) * 100)
    : null;

  const lineColumns = [
    { title: '#',          dataIndex: 'lineNumber', width: 50 },
    { title: 'Ítem',       dataIndex: 'itemName' },
    { title: 'Categoría',  dataIndex: 'categoryName', render: v => v || '—' },
    { title: 'Lote',       dataIndex: 'lotNumber',    render: v => v || '—' },
    {
      title: 'Vence',
      dataIndex: 'expiryDate',
      render: (v, row) => {
        if (!v) return '—';
        const color = row.daysUntilExpiry !== undefined && row.daysUntilExpiry < 30 ? 'orange' : undefined;
        return <Text style={color ? { color } : {}}>{v}</Text>;
      },
    },
    {
      title: 'Estado',
      dataIndex: 'status',
      render: s => s
        ? <Tag color={STATUS_COLORS[s]}>{STATUS_LABELS[s]}</Tag>
        : '—',
    },
    { title: 'Barcode',    dataIndex: 'barcode',      render: v => v || <Text type="secondary">manual</Text> },
  ];

  return (
    <div style={{ padding: 24 }}>
      <Space style={{ marginBottom: 8 }}>
        <Title level={4} style={{ margin: 0 }}>
          {opening.cartName} — verificación #{opening.id}
        </Title>
        <Tag color={opening.status === 'IN_PROGRESS' ? 'orange' : 'blue'}>
          {opening.status === 'IN_PROGRESS' ? 'En progreso' : 'Completada'}
        </Tag>
      </Space>

      <Descriptions size="small" column={3} style={{ marginBottom: 16 }}>
        <Descriptions.Item label="Fecha">{opening.openingDate}</Descriptions.Item>
        <Descriptions.Item label="Motivo">{opening.openingReasonDisplayName}</Descriptions.Item>
        <Descriptions.Item label="Candado apertura">{opening.openingLockNumber || '—'}</Descriptions.Item>
        <Descriptions.Item label="Verificado por">{opening.verifiedByName || '—'}</Descriptions.Item>
        <Descriptions.Item label="Testigo">{opening.witnessedByName || '—'}</Descriptions.Item>
        <Descriptions.Item label="Cargo testigo">{opening.witnessedByPosition || '—'}</Descriptions.Item>
      </Descriptions>

      {hasProtocol && (
        <div style={{ marginBottom: 16 }}>
          <Text strong>Cumplimiento: </Text>
          <Text>{opening.totalFound} / {opening.totalRequired} ítems</Text>
          <Progress
            percent={pct}
            status={opening.compliant ? 'success' : 'exception'}
            style={{ maxWidth: 400 }}
          />
        </div>
      )}

      {!isDone && (
        <div style={{ marginBottom: 20 }}>
          <Text strong>Escanear código de barras</Text>
          <Input
            ref={barcodeRef}
            value={barcode}
            onChange={e => setBarcode(e.target.value)}
            onKeyDown={handleScan}
            placeholder="Escanear o escribir barcode y presionar Enter"
            disabled={scanning}
            style={{ marginTop: 6, maxWidth: 420 }}
            size="large"
          />
          {scanning && <Spin size="small" style={{ marginLeft: 8 }} />}
        </div>
      )}

      <Divider orientation="left">Líneas escaneadas ({opening.lines?.length ?? 0})</Divider>

      <Table
        dataSource={opening.lines || []}
        columns={lineColumns}
        rowKey="id"
        size="small"
        pagination={false}
        style={{ marginBottom: 24 }}
      />

      {!isDone && (
        <Button
          type="primary"
          icon={<LockOutlined />}
          size="large"
          onClick={() => { form.resetFields(); setCompleteOpen(true); }}
        >
          Completar verificación
        </Button>
      )}

      {isDone && (
        <Space direction="vertical" size={12}>
          <Alert
            type={opening.compliant ? 'success' : 'error'}
            icon={<CheckCircleOutlined />}
            message={opening.compliant ? 'CUMPLE — verificación aprobada' : 'NO CUMPLE — verificación con faltantes'}
            style={{ maxWidth: 500 }}
            showIcon
          />
          <Button
            icon={<FilePdfOutlined />}
            loading={downloading}
            onClick={handleDownloadPdf}
          >
            Descargar reporte PDF
          </Button>
        </Space>
      )}

      <Modal
        title="Completar verificación"
        open={completeOpen}
        onCancel={() => setCompleteOpen(false)}
        footer={null}
        destroyOnClose
      >
        <Form form={form} layout="vertical" onFinish={handleComplete} style={{ marginTop: 16 }}>
          <Form.Item
            name="closingLockNumber"
            label="Número de candado (cierre)"
            rules={[{ required: true, message: 'Ingresa el número de candado de cierre' }]}
          >
            <Input placeholder="Ej: CC-001" />
          </Form.Item>

          <Form.Item name="notes" label="Notas (opcional)">
            <Input.TextArea rows={3} placeholder="Observaciones de la verificación" />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setCompleteOpen(false)}>Cancelar</Button>
              <Button type="primary" htmlType="submit" loading={completing}>
                Completar
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
