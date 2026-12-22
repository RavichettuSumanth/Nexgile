import { useState } from 'react';
import { motion } from 'framer-motion';
import { useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import useLookup from '../hooks/useLookup';
import ResourcePage from '../components/ResourcePage';
import { GanttChart } from '../components/Drills';
import { EmptyState, PageHeader, Tabs } from '../components/ui';
import { R } from '../config/resources';
import { AfterSalesOverview, ProductionOverview, QualityOverview, SpcPanel, SupplyOverview } from './overviews';
import { DocumentsTab, KnowledgeTab, ThreadsTab } from './collab';
import { ExecutiveTab, InsightsTab, ReportsTab } from './analytics';

/** A module page = title + tabs. The active tab lives in the URL (?tab=ncr) so links and the browser Back button work. */
function ModulePage({ title, subtitle, tabs }) {
  const { user } = useAuth();
  const [params, setParams] = useSearchParams();
  const visible = tabs.filter((t) => !t.internalOnly || user.internal);
  const active = visible.find((t) => t.key === params.get('tab')) || visible[0];
  return (
    <div>
      <PageHeader title={title} subtitle={subtitle} />
      <Tabs tabs={visible} active={active.key} onChange={(key) => setParams({ tab: key })} />
      <motion.div key={active.key} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .3 }}>{active.render()}</motion.div>
    </div>
  );
}

const res = (key, label, config, extra) => ({ key, label, render: () => <ResourcePage config={config || R[key]} {...extra} />, internalOnly: false });

function MilestonesGantt() {
  const projects = useLookup('projects');
  const [id, setId] = useState('');
  const pid = id || projects.options[0]?.id;
  return (
    <div>
      <div className="d-flex gap-2 mb-3 align-items-center">
        <label className="fw-semibold">Project</label>
        <select className="form-select" style={{ maxWidth: 380 }} value={pid || ''} onChange={(e) => setId(e.target.value)}>{projects.options.map((o) => <option key={o.id} value={o.id}>{o.label}</option>)}</select>
      </div>
      {pid ? <div className="card"><div className="card-body"><GanttChart key={pid} projectId={pid} /></div></div> : <EmptyState title="No projects available" />}
      <div className="mt-4"><ResourcePage config={R.milestones} fixedFilters={pid ? { projectId: pid } : undefined} key={`m${pid}`} /></div>
    </div>
  );
}

export const ProjectsModule = () => (
  <ModulePage title="Programs & Projects" subtitle="R&D → NPI → Production tracking, planned vs actual, work orders, engineering artifacts and evidence"
    tabs={[res('projects', 'Portfolio'), res('programs', 'Programs'), { key: 'gantt', label: 'Milestones & Gantt', render: () => <MilestonesGantt /> },
      res('work-orders', 'Work orders'), res('stage-gates', 'Stage gates'), res('boms', 'BOMs'), res('bom-items', 'BOM items'), res('ecos', 'ECO / ECR'),
      res('test-results', 'Test & evidence'), res('status-history', 'Status history')]} />
);

export const ProductionModule = () => (
  <ModulePage title="Production visibility" subtitle="Multi-site output, yield, rework, inspections and capacity"
    tabs={[{ key: 'overview', label: 'Dashboard', render: () => <ProductionOverview /> }, res('production-records', 'Shift records'), res('inspections', 'Inspections (AOI / X-ray / visual)'),
      { ...res('production-lines', 'Lines & capacity'), internalOnly: true }, res('site-transfers', 'Transfers')]} />
);

export const QualityModule = () => (
  <ModulePage title="Quality & Compliance" subtitle="NCR/CAPA, certifications, audits, calibration and SPC"
    tabs={[{ key: 'overview', label: 'Overview', render: () => <QualityOverview /> }, res('ncr', 'NCR'), res('capa', 'CAPA'), res('eight-d', '8D'), res('certifications', 'Certifications'),
      res('audits', 'Audits'), res('audit-findings', 'Findings'), res('calibrations', 'Calibration & Gage R&R'), { key: 'spc', label: 'SPC', render: () => <SpcPanel /> },
      { ...res('spc-measurements', 'SPC data'), internalOnly: true }]} />
);

export const SupplyModule = () => (
  <ModulePage title="Supply Chain & Materials" subtitle="Suppliers, purchase orders, inventory, logistics, obsolescence and forecast collaboration"
    tabs={[{ key: 'overview', label: 'Overview', render: () => <SupplyOverview /> }, res('purchase-orders', 'Purchase orders'), res('suppliers', 'Suppliers'), res('inventory', 'Inventory'),
      res('shipments', 'Shipments'), res('obsolescence', 'Obsolescence', R.obsolescence), res('forecasts', 'Forecasts')]} />
);

export const AfterSalesModule = () => (
  <ModulePage title="After-Sales Service" subtitle="RMA, repair visibility, warranty, spare parts and EOL support"
    tabs={[{ key: 'overview', label: 'Overview', render: () => <AfterSalesOverview /> }, res('rma', 'RMA'), res('repairs', 'Repairs'), res('warranty', 'Warranty'),
      res('spare-parts', 'Spare parts'), res('spare-part-orders', 'Spare orders'), res('eol-notices', 'EOL & LTB')]} />
);

export const CollaborationModule = () => (
  <ModulePage title="Collaboration & Documents" subtitle="Documents, project threads, approvals and the knowledge base"
    tabs={[{ key: 'documents', label: 'Documents', render: () => <DocumentsTab /> }, { key: 'threads', label: 'Threads', render: () => <ThreadsTab /> },
      res('approvals', 'Approvals'), { key: 'knowledge', label: 'Knowledge base', render: () => <KnowledgeTab /> }]} />
);

export const AnalyticsModule = () => (
  <ModulePage title="Analytics & Reports" subtitle="Executive dashboards, predictive insights and self-service reporting"
    tabs={[{ key: 'executive', label: 'Executive dashboard', render: () => <ExecutiveTab /> }, { key: 'insights', label: 'Predictive insights', render: () => <InsightsTab /> },
      { key: 'reports', label: 'Reports', render: () => <ReportsTab /> }]} />
);
