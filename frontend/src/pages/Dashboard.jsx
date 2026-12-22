import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Activity as ActivityIcon, TriangleAlert as TriangleAlertIcon, Boxes as BoxesIcon, SquareCheck as SquareCheckIcon, ClipboardList as ClipboardListIcon, Cpu as CpuIcon, FolderKanban as FolderKanbanIcon, Layers as LayersIcon, Package as PackageIcon, Wrench as WrenchIcon, Truck as TruckIcon } from 'lucide-react';
import useFetch from '../hooks/useFetch';
import { useAuth } from '../context/AuthContext';
import { Card, ErrorState, Loader, PageHeader, StatCard } from '../components/ui';
import { Bars, Donut, Pareto } from '../components/Charts';
import { fmtDateTime, fmtNum } from '../utils/format';

/** Main dashboard: every number and chart comes from GET /api/dashboard (MySQL), scoped to the user's customer. */
export default function Dashboard() {
  const { user, auth } = useAuth();
  const navigate = useNavigate();
  const { data, loading, error, reload } = useFetch('/dashboard', null, { refreshMs: 60000 });

  if (loading) return <Loader text="Loading dashboard..." />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const k = data.kpis;
  const has = (m) => auth.modules.includes(m);
  const cards = [
    { module: 'projects', label: 'Total programs', value: k.totalPrograms, icon: <LayersIcon />, to: '/projects', tone: 'primary' },
    { module: 'projects', label: 'Active projects', value: k.activeProjects, icon: <FolderKanbanIcon />, to: '/projects', tone: 'primary' },
    { module: 'production', label: 'Production completion', value: `${k.productionCompletionPct}%`, icon: <CpuIcon />, to: '/production', tone: 'success' },
    { module: 'projects', label: 'Total work orders', value: k.totalWorkOrders, icon: <ClipboardListIcon />, to: '/projects', tone: 'primary' },
    { module: 'quality', label: 'Open quality issues', value: k.qualityIssues, icon: <TriangleAlertIcon />, to: '/quality', tone: k.qualityIssues ? 'danger' : 'success' },
    { module: 'quality', label: 'Pending NCR / CAPA', value: k.pendingNcrCapa, icon: <SquareCheckIcon />, to: '/quality', tone: 'warning' },
    { module: 'supply', label: 'Inventory available', value: fmtNum(k.inventoryAvailable), icon: <BoxesIcon />, to: '/supply', tone: 'primary' },
    { module: 'supply', label: 'Active shipments', value: k.activeShipments, icon: <TruckIcon />, to: '/supply', tone: 'primary' },
    { module: 'aftersales', label: 'Open RMA requests', value: k.openRma, icon: <WrenchIcon />, to: '/aftersales', tone: 'warning' },
    { module: 'collab', label: 'Pending approvals', value: k.pendingApprovals, icon: <PackageIcon />, to: '/collaboration?tab=approvals', tone: 'warning' },
  ].filter((c) => has(c.module));

  const quick = [
    has('aftersales') && { label: 'New RMA', to: '/aftersales?tab=rma' },
    has('quality') && user.internal && { label: 'Log NCR', to: '/quality?tab=ncr' },
    has('collab') && { label: 'Upload document', to: '/collaboration?tab=documents' },
    has('collab') && { label: 'Start thread', to: '/collaboration?tab=threads' },
    has('analytics') && { label: 'Build report', to: '/analytics?tab=reports' },
  ].filter(Boolean);

  return (
    <div>
      <PageHeader title={`Welcome, ${user.fullName.split(' ')[0]}`}
        subtitle={user.internal ? 'Internal view - all customers' : `${user.customerName} - your programs, projects and sites`}
        actions={quick.map((q) => <button key={q.label} className="btn btn-outline-primary btn-sm" onClick={() => navigate(q.to)}>{q.label}</button>)} />
      <motion.div className="row g-3 mb-4 row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-xl-5" initial="hidden" animate="show" variants={{ show: { transition: { staggerChildren: .06 } } }}>
        {cards.map((c) => <motion.div className="col" key={c.label} variants={{ hidden: { opacity: 0, y: 16 }, show: { opacity: 1, y: 0 } }}><StatCard label={c.label} value={c.value} icon={c.icon} tone={c.tone} onClick={() => navigate(c.to)} /></motion.div>)}
      </motion.div>
      <div className="row g-3 mb-3">
        <div className="col-lg-4"><Card title="Project health"><Donut data={data.projectHealth} /></Card></div>
        <div className="col-lg-4"><Card title="Work order status"><Donut data={data.workOrderStatus} /></Card></div>
        <div className="col-lg-4"><Card title="Shipments by status"><Donut data={data.shipmentStatus} /></Card></div>
      </div>
      <div className="row g-3">
        <div className="col-lg-7"><Card title="Daily output vs plan (last 14 days)"><Bars data={data.outputVsPlan} xKey="date" series={[{ key: 'planned', label: 'Planned', color: '#52525b' }, { key: 'actual', label: 'Actual' }]} /></Card></div>
        <div className="col-lg-5"><Card title="Top defect modes"><Pareto data={data.defectPareto.map((d, i, a) => ({ ...d, cumulativePct: Math.round(a.slice(0, i + 1).reduce((s, x) => s + x.value, 0) * 100 / a.reduce((s, x) => s + x.value, 0)) }))} /></Card></div>
        <div className="col-12">
          <Card title={<span><ActivityIcon className="me-2" />Recent activity</span>}>
            {data.recentActivity.length === 0 ? <div className="text-muted">No recent activity.</div> : (
              <ul className="list-group list-group-flush">
                {data.recentActivity.map((a, i) => (
                  <li key={i} className="list-group-item d-flex justify-content-between px-0"><span>{a.text}</span><span className="text-muted small">{a.by} • {fmtDateTime(a.when)}</span></li>))}
              </ul>)}
          </Card>
        </div>
      </div>
    </div>
  );
}
