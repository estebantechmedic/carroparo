import { useEffect, useState } from 'react';
import {
  Table, Tag, Typography, Spin, Statistic, Row, Col, Card, Tabs
} from 'antd';
import {
  WarningOutlined, StopOutlined, ClockCircleOutlined
} from '@ant-design/icons';
import { getExpiringLots } from '../api/alerts';

const { Title, Text } = Typography;

function daysTag(days) {
  if (days < 0)  return <Tag color="red">Vencido hace {Math.abs(days)} día{Math.abs(days) !== 1 ? 's' : ''}</Tag>;
  if (days === 0) return <Tag color="red">Vence hoy</Tag>;
  if (days <= 7)  return <Tag color="orange">{days} día{days !== 1 ? 's' : ''}</Tag>;
  if (days <= 30) return <Tag color="gold">{days} días</Tag>;
  return <Tag color="default">{days} días</Tag>;
}

const columns = [
  { title: 'Ítem',       dataIndex: 'itemName',   sorter: (a, b) => a.itemName.localeCompare(b.itemName) },
  { title: 'Categoría',  dataIndex: 'itemCategory' },
  { title: 'Lote',       dataIndex: 'lotNumber' },
  { title: 'Barcode',    dataIndex: 'internalBarcode', render: v => v || '—' },
  {
    title: 'Vencimiento',
    dataIndex: 'expirationDate',
    sorter: (a, b) => a.daysUntilExpiry - b.daysUntilExpiry,
    defaultSortOrder: 'ascend',
    render: v => v,
  },
  {
    title: 'Estado',
    dataIndex: 'daysUntilExpiry',
    render: (days) => daysTag(days),
  },
];

export default function Alerts() {
  const [data, setData]       = useState([]);
  const [loading, setLoading] = useState(true);
  const [tab, setTab]         = useState('all');

  useEffect(() => {
    getExpiringLots()
      .then(res => setData(res.data))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '80px auto' }} />;

  const expired     = data.filter(d => d.expired);
  const expiringSoon = data.filter(d => !d.expired);
  const threshold   = data[0]?.alertThresholdDays ?? 90;

  const displayed = tab === 'expired' ? expired
                  : tab === 'soon'    ? expiringSoon
                  : data;

  return (
    <div style={{ padding: 24 }}>
      <Title level={4} style={{ marginBottom: 4 }}>Alertas de vencimiento</Title>
      <Text type="secondary" style={{ display: 'block', marginBottom: 20 }}>
        Lotes que vencen dentro de {threshold} días (umbral configurado)
      </Text>

      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col>
          <Card size="small">
            <Statistic
              title="Total alertas"
              value={data.length}
              prefix={<WarningOutlined />}
            />
          </Card>
        </Col>
        <Col>
          <Card size="small">
            <Statistic
              title="Vencidos"
              value={expired.length}
              valueStyle={expired.length > 0 ? { color: '#c0392b' } : {}}
              prefix={<StopOutlined />}
            />
          </Card>
        </Col>
        <Col>
          <Card size="small">
            <Statistic
              title="Por vencer"
              value={expiringSoon.length}
              valueStyle={expiringSoon.length > 0 ? { color: '#e67e22' } : {}}
              prefix={<ClockCircleOutlined />}
            />
          </Card>
        </Col>
      </Row>

      <Tabs
        activeKey={tab}
        onChange={setTab}
        items={[
          { key: 'all',     label: `Todos (${data.length})` },
          { key: 'expired', label: `Vencidos (${expired.length})` },
          { key: 'soon',    label: `Por vencer (${expiringSoon.length})` },
        ]}
        style={{ marginBottom: 12 }}
      />

      <Table
        dataSource={displayed}
        columns={columns}
        rowKey="lotId"
        size="middle"
        pagination={{ pageSize: 20, showSizeChanger: false }}
        rowClassName={r => r.expired ? 'row-expired' : ''}
      />
    </div>
  );
}
