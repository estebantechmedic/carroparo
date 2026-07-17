import { useEffect, useState } from 'react';
import { Row, Col, Card, Statistic, Table, Tag, Typography, Spin, Alert, Button, message } from 'antd';
import {
  MedicineBoxOutlined, AlertOutlined,
  CheckCircleOutlined, CloseCircleOutlined, ClockCircleOutlined, FilePdfOutlined
} from '@ant-design/icons';
import { getDashboard } from '../api/dashboard';
import { getOpeningReport } from '../api/openings';

const downloadPdf = async (openingId) => {
  try {
    const res = await getOpeningReport(openingId);
    const url = URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
    const a   = document.createElement('a');
    a.href     = url;
    a.download = `auditoria-${openingId}.pdf`;
    a.click();
    URL.revokeObjectURL(url);
  } catch {
    message.error('Error al generar el reporte');
  }
};

const { Title } = Typography;

const statusColor  = { SEALED: 'blue', OPEN: 'orange' };
const statusLabel  = { SEALED: 'Sellado', OPEN: 'Abierto' };
const reasonColors = {};

const recentColumns = [
  { title: 'ID',     dataIndex: 'id',     width: 60 },
  { title: 'Carro',  dataIndex: 'cartName' },
  { title: 'Fecha',  dataIndex: 'openingDate', width: 120 },
  { title: 'Motivo', dataIndex: 'openingReasonDisplayName' },
  {
    title: 'Estado',
    dataIndex: 'status',
    width: 100,
    render: s => <Tag color={statusColor[s]}>{statusLabel[s]}</Tag>
  },
  {
    title: 'Resultado',
    dataIndex: 'compliant',
    width: 110,
    render: (ok, row) =>
      row.status === 'IN_PROGRESS'
        ? <Tag icon={<ClockCircleOutlined />} color="default">En progreso</Tag>
        : ok
          ? <Tag icon={<CheckCircleOutlined />} color="success">Cumple</Tag>
          : <Tag icon={<CloseCircleOutlined />} color="error">No cumple</Tag>
  },
  {
    title: 'Req / Enc',
    render: (_, r) => r.totalRequired > 0
      ? `${r.totalFound} / ${r.totalRequired}`
      : '—',
    width: 90
  },
  {
    title: '',
    width: 50,
    render: (_, r) => r.status !== 'IN_PROGRESS'
      ? (
        <Button
          size="small"
          icon={<FilePdfOutlined />}
          onClick={() => downloadPdf(r.id)}
        />
      )
      : null,
  }
];

export default function Dashboard() {
  const [data, setData]     = useState(null);
  const [error, setError]   = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getDashboard()
      .then(r => setData(r.data))
      .catch(() => setError('No se pudo cargar el dashboard'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '80px auto' }} />;
  if (error)   return <Alert message={error} type="error" showIcon style={{ margin: 24 }} />;

  const { carts, lots, openings, catalog } = data;

  return (
    <div style={{ padding: 24 }}>
      <Title level={4} style={{ marginBottom: 24 }}>Panel general</Title>

      {/* ── Carros ──────────────────────────────────────────────────────── */}
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic
              title="Carros registrados"
              value={carts.total}
              prefix={<MedicineBoxOutlined />}
            />
          </Card>
        </Col>
        <Col xs={12} sm={8}>
          <Card>
            <Statistic title="Sellados"  value={carts.sealed} valueStyle={{ color: '#1677ff' }} />
          </Card>
        </Col>
        <Col xs={12} sm={8}>
          <Card>
            <Statistic title="Abiertos"  value={carts.open}   valueStyle={{ color: '#fa8c16' }} />
          </Card>
        </Col>
      </Row>

      {/* ── Lotes ───────────────────────────────────────────────────────── */}
      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={12} sm={6}>
          <Card>
            <Statistic title="Lotes totales" value={lots.total} />
          </Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card>
            <Statistic
              title={`Por vencer (≤ ${lots.alertThresholdDays} días)`}
              value={lots.expiringSoon}
              valueStyle={{ color: lots.expiringSoon > 0 ? '#fa8c16' : undefined }}
              prefix={lots.expiringSoon > 0 ? <AlertOutlined /> : null}
            />
          </Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card>
            <Statistic
              title="Vencidos"
              value={lots.expired}
              valueStyle={{ color: lots.expired > 0 ? '#ff4d4f' : undefined }}
              prefix={lots.expired > 0 ? <AlertOutlined /> : null}
            />
          </Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card>
            <Statistic title="Ítems en catálogo" value={catalog.totalActiveItems} />
          </Card>
        </Col>
      </Row>

      {/* ── Aperturas ───────────────────────────────────────────────────── */}
      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={12} sm={8}>
          <Card>
            <Statistic title="Total aperturas" value={openings.total} />
          </Card>
        </Col>
        <Col xs={12} sm={8}>
          <Card>
            <Statistic title="Completadas"  value={openings.completed}  valueStyle={{ color: '#52c41a' }} />
          </Card>
        </Col>
        <Col xs={12} sm={8}>
          <Card>
            <Statistic title="En progreso" value={openings.inProgress} valueStyle={{ color: '#fa8c16' }} />
          </Card>
        </Col>
      </Row>

      {/* ── Últimas aperturas ────────────────────────────────────────────── */}
      <Card title="Últimas verificaciones" style={{ marginTop: 24 }}>
        <Table
          dataSource={openings.recent}
          columns={recentColumns}
          rowKey="id"
          pagination={false}
          size="small"
        />
      </Card>
    </div>
  );
}
