import { post, put } from '../services/api';
import { errorMessage } from '../services/api';
import { OperationsDrill, BomItemsDrill, ShipmentEventsDrill, NcrDrill, RmaDrill, AuditDrill, GanttChart } from '../components/Drills';

/**
 * One entry per backend resource. ResourcePage turns each into a full CRUD screen.
 *  columns: {key,label,type,lookup}      types: status | health | date | datetime | bool | money | num | progress
 *  fields : form fields {name,label,type,required,options,lookup,default,internalOnly}
 *  filters: dropdown filters sent to the API as ?name=value
 */
const opts = (...v) => v;
const text = (name, label, extra) => ({ name, label, type: 'text', ...extra });
const area = (name, label, extra) => ({ name, label, type: 'textarea', ...extra });
const num = (name, label, extra) => ({ name, label, type: 'number', ...extra });
const date = (name, label, extra) => ({ name, label, type: 'date', ...extra });
const select = (name, label, options, extra) => ({ name, label, type: 'select', options, ...extra });
const look = (name, label, lookup, extra) => ({ name, label, type: 'lookup', lookup, ...extra });
const check = (name, label, extra) => ({ name, label, type: 'checkbox', ...extra });
const customer = look('customerId', 'Customer', 'customers', { internalOnly: true, required: true, help: 'Which customer owns this record' });
const customerOpt = { ...customer, required: false, help: 'Leave empty for internal / supplier records' };

const HEALTH = opts('GREEN', 'YELLOW', 'RED');
const STAGE = opts('R&D', 'NPI', 'PRODUCTION');
const SEVERITY = opts('MINOR', 'MAJOR', 'CRITICAL');

export const R = {};
const add = (c) => { R[c.path] = c; return c; };

// ----------------------------------------------------------------- Programs & projects
add({
  path: 'programs', title: 'Programs', singular: 'program', description: 'R&D → NPI → Production programs per customer',
  columns: [{ key: 'name', label: 'Program' }, { key: 'code', label: 'Code' }, { key: 'customerId', label: 'Customer', lookup: 'customers', sortable: false },
    { key: 'stage', label: 'Stage', type: 'status' }, { key: 'health', label: 'Health', type: 'health' }, { key: 'ownerName', label: 'Owner' }, { key: 'endDate', label: 'Target end', type: 'date' }],
  fields: [customer, text('name', 'Program name', { required: true }), text('code', 'Code', { required: true }), text('ownerName', 'Owner'),
    select('stage', 'Stage', STAGE, { default: 'NPI' }), select('health', 'Health', HEALTH, { default: 'GREEN' }),
    select('status', 'Status', opts('ACTIVE', 'ON_HOLD', 'COMPLETED'), { default: 'ACTIVE' }), date('startDate', 'Start'), date('endDate', 'End'), area('description', 'Description')],
  filters: [{ name: 'stage', label: 'Stage', options: STAGE }, { name: 'health', label: 'Health', options: HEALTH }],
});

add({
  path: 'projects', title: 'Projects', singular: 'project', description: 'Portfolio view with health, planned vs actual progress, owners and sites',
  defaultSort: 'id,asc',
  columns: [{ key: 'name', label: 'Project' }, { key: 'code', label: 'Code' }, { key: 'programId', label: 'Program', lookup: 'programs', sortable: false },
    { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'stage', label: 'Stage', type: 'status' }, { key: 'health', label: 'Health', type: 'health' },
    { key: 'plannedProgress', label: 'Planned', type: 'progress' }, { key: 'actualProgress', label: 'Actual', type: 'progress' },
    { key: 'criticalPath', label: 'Critical path', type: 'bool' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('programId', 'Program', 'programs'), look('siteId', 'Site', 'sites'), text('name', 'Project name', { required: true }), text('code', 'Code', { required: true }),
    select('stage', 'Stage', STAGE, { default: 'NPI' }), select('health', 'Health', HEALTH, { default: 'GREEN' }),
    select('status', 'Status', opts('ACTIVE', 'ON_HOLD', 'COMPLETED', 'CANCELLED'), { default: 'ACTIVE' }), text('ownerName', 'Owner'),
    num('plannedProgress', 'Planned progress %', { min: 0 }), num('actualProgress', 'Actual progress %', { min: 0 }), date('startDate', 'Start'), date('endDate', 'End'),
    text('delayReason', 'Delay reason'), check('criticalPath', 'On critical path')],
  filters: [{ name: 'health', label: 'Health', options: HEALTH }, { name: 'stage', label: 'Stage', options: STAGE }, { name: 'status', label: 'Status', options: opts('ACTIVE', 'ON_HOLD', 'COMPLETED') }],
  drill: (row) => <GanttChart projectId={row.id} compact />,
});

add({
  path: 'milestones', title: 'Milestones', singular: 'milestone',
  columns: [{ key: 'name', label: 'Milestone' }, { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false }, { key: 'plannedStart', label: 'Planned start', type: 'date' },
    { key: 'plannedEnd', label: 'Planned end', type: 'date' }, { key: 'actualEnd', label: 'Actual end', type: 'date' }, { key: 'progress', label: 'Progress', type: 'progress' },
    { key: 'status', label: 'Status', type: 'status' }, { key: 'critical', label: 'Critical', type: 'bool' }, { key: 'delayReason', label: 'Delay reason' }],
  fields: [customer, look('projectId', 'Project', 'projects', { required: true }), text('name', 'Milestone', { required: true }), look('dependsOnId', 'Depends on', 'milestones'),
    date('plannedStart', 'Planned start'), date('plannedEnd', 'Planned end'), date('actualStart', 'Actual start'), date('actualEnd', 'Actual end'),
    num('progress', 'Progress %', { min: 0 }), select('status', 'Status', opts('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'DELAYED'), { default: 'PLANNED' }),
    check('critical', 'Critical path'), text('delayReason', 'Delay reason')],
  filters: [{ name: 'projectId', label: 'Project', lookup: 'projects' }, { name: 'status', label: 'Status', options: opts('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'DELAYED') }],
});

add({
  path: 'work-orders', title: 'Work orders', singular: 'work order', description: 'Open a work order to drill into build stages, line/shift progress and bottlenecks',
  columns: [{ key: 'woNumber', label: 'Work order' }, { key: 'product', label: 'Product' }, { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false },
    { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'lineName', label: 'Line' }, { key: 'shiftName', label: 'Shift' },
    { key: 'qtyCompleted', label: 'Done / planned', render: (r) => `${r.qtyCompleted ?? 0} / ${r.qtyPlanned ?? 0}` },
    { key: 'throughputPerHr', label: 'Units/hr', type: 'num' }, { key: 'cycleTimeSec', label: 'Cycle (s)', type: 'num' },
    { key: 'bottleneck', label: 'Bottleneck', type: 'bool' }, { key: 'dueDate', label: 'Due', type: 'date' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('woNumber', 'Work order no.', { required: true }), look('projectId', 'Project', 'projects'), look('siteId', 'Site', 'sites'), text('product', 'Product'),
    num('qtyPlanned', 'Qty planned', { min: 0 }), num('qtyCompleted', 'Qty completed', { min: 0 }),
    select('status', 'Status', opts('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'DELAYED', 'ON_HOLD'), { default: 'PLANNED' }), text('lineName', 'Line'),
    select('shiftName', 'Shift', opts('Day', 'Night')), date('startDate', 'Start'), date('dueDate', 'Due'), num('throughputPerHr', 'Throughput / hr'), num('cycleTimeSec', 'Cycle time (s)'),
    check('bottleneck', 'Bottleneck')],
  filters: [{ name: 'status', label: 'Status', options: opts('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'DELAYED', 'ON_HOLD') }, { name: 'siteId', label: 'Site', lookup: 'sites' }],
  drill: (row) => <OperationsDrill workOrder={row} />,
});

add({
  path: 'operations', title: 'Operations / stations', singular: 'operation',
  columns: [{ key: 'name', label: 'Operation' }, { key: 'workOrderId', label: 'Work order', lookup: 'work-orders', sortable: false }, { key: 'station', label: 'Station' },
    { key: 'sequenceNo', label: 'Seq' }, { key: 'progress', label: 'Progress', type: 'progress' }, { key: 'cycleTimeSec', label: 'Cycle (s)' }, { key: 'bottleneck', label: 'Bottleneck', type: 'bool' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('workOrderId', 'Work order', 'work-orders', { required: true }), text('name', 'Operation', { required: true }), text('station', 'Station'), num('sequenceNo', 'Sequence'),
    select('status', 'Status', opts('PENDING', 'IN_PROGRESS', 'COMPLETED'), { default: 'PENDING' }), num('progress', 'Progress %'), num('cycleTimeSec', 'Cycle time (s)'), check('bottleneck', 'Bottleneck')],
  filters: [{ name: 'workOrderId', label: 'Work order', lookup: 'work-orders' }],
});

add({
  path: 'stage-gates', title: 'R&D / NPI stage gates', singular: 'stage gate', description: 'Requirements traceability, design reviews, prototype iterations, qualification checklists',
  columns: [{ key: 'gateName', label: 'Gate' }, { key: 'gateType', label: 'Type', type: 'status' }, { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false },
    { key: 'iteration', label: 'Iteration' }, { key: 'approver', label: 'Approver' }, { key: 'dueDate', label: 'Due', type: 'date' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('projectId', 'Project', 'projects', { required: true }), text('gateName', 'Gate / review name', { required: true }),
    select('gateType', 'Type', opts('REQUIREMENTS', 'DESIGN_REVIEW', 'PROTOTYPE', 'QUALIFICATION'), { default: 'DESIGN_REVIEW' }),
    select('status', 'Status', opts('PENDING', 'IN_REVIEW', 'PASSED', 'FAILED'), { default: 'PENDING' }), text('approver', 'Approver'), date('dueDate', 'Due'), num('iteration', 'Iteration', { min: 1 }), area('notes', 'Notes')],
  filters: [{ name: 'gateType', label: 'Type', options: opts('REQUIREMENTS', 'DESIGN_REVIEW', 'PROTOTYPE', 'QUALIFICATION') }, { name: 'status', label: 'Status', options: opts('PENDING', 'IN_REVIEW', 'PASSED', 'FAILED') }],
});

add({
  path: 'boms', title: 'Bills of material', singular: 'BOM', description: 'Open a BOM to see its items with availability signals',
  columns: [{ key: 'name', label: 'BOM' }, { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false }, { key: 'revision', label: 'Revision' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('projectId', 'Project', 'projects'), text('name', 'BOM name', { required: true }), text('revision', 'Revision'), select('status', 'Status', opts('DRAFT', 'IN_REVIEW', 'RELEASED'), { default: 'DRAFT' })],
  drill: (row) => <BomItemsDrill bom={row} />,
});

add({
  path: 'bom-items', title: 'BOM items', singular: 'BOM item',
  columns: [{ key: 'partNumber', label: 'Part' }, { key: 'description', label: 'Description' }, { key: 'bomId', label: 'BOM', lookup: 'boms', sortable: false }, { key: 'qty', label: 'Qty / unit' },
    { key: 'availableQty', label: 'Available', type: 'num' }, { key: 'lifecycle', label: 'Lifecycle', type: 'status' }],
  fields: [customer, look('bomId', 'BOM', 'boms', { required: true }), text('partNumber', 'Part number', { required: true }), text('description', 'Description'), num('qty', 'Qty per unit', { min: 0 }),
    num('availableQty', 'Available qty', { min: 0 }), select('lifecycle', 'Lifecycle', opts('ACTIVE', 'NRND', 'EOL'), { default: 'ACTIVE' }), look('supplierId', 'Supplier', 'suppliers')],
  filters: [{ name: 'bomId', label: 'BOM', lookup: 'boms' }, { name: 'lifecycle', label: 'Lifecycle', options: opts('ACTIVE', 'NRND', 'EOL') }],
});

add({
  path: 'ecos', title: 'ECO / ECR change log', singular: 'change', description: 'Engineering change orders and requests with impact summary and approvals',
  columns: [{ key: 'ecoNumber', label: 'Number' }, { key: 'kind', label: 'Type' }, { key: 'title', label: 'Title' }, { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false },
    { key: 'requestedBy', label: 'Requested by' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('ecoNumber', 'ECO / ECR number', { required: true }), select('kind', 'Type', opts('ECO', 'ECR'), { default: 'ECO' }), look('projectId', 'Project', 'projects'), text('title', 'Title', { required: true }),
    select('status', 'Status', opts('OPEN', 'IN_REVIEW', 'APPROVED', 'REJECTED', 'IMPLEMENTED'), { default: 'OPEN' }), text('requestedBy', 'Requested by'), area('impactSummary', 'Change impact summary')],
  filters: [{ name: 'status', label: 'Status', options: opts('OPEN', 'IN_REVIEW', 'APPROVED', 'REJECTED', 'IMPLEMENTED') }, { name: 'kind', label: 'Type', options: opts('ECO', 'ECR') }],
});

add({
  path: 'test-results', title: 'Test plans, results & FAI/PPAP', singular: 'test record', description: 'Evidence repository for qualification',
  columns: [{ key: 'name', label: 'Name' }, { key: 'kind', label: 'Type', type: 'status' }, { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false }, { key: 'resultDate', label: 'Date', type: 'date' }, { key: 'result', label: 'Result', type: 'status' }, { key: 'notes', label: 'Notes' }],
  fields: [customer, look('projectId', 'Project', 'projects'), text('name', 'Name', { required: true }), select('kind', 'Type', opts('TEST_PLAN', 'TEST_RESULT', 'FAI', 'PPAP'), { default: 'TEST_RESULT' }),
    select('result', 'Result', opts('PENDING', 'PASS', 'FAIL'), { default: 'PENDING' }), date('resultDate', 'Date'), area('notes', 'Notes')],
  filters: [{ name: 'kind', label: 'Type', options: opts('TEST_PLAN', 'TEST_RESULT', 'FAI', 'PPAP') }, { name: 'result', label: 'Result', options: opts('PENDING', 'PASS', 'FAIL') }],
});

add({
  path: 'status-history', title: 'Status history', singular: 'history entry', readOnly: true, description: 'Automatic audit trail of every status change',
  columns: [{ key: 'createdAt', label: 'When', type: 'datetime' }, { key: 'entityType', label: 'Record type' }, { key: 'entityId', label: 'Record #' }, { key: 'oldStatus', label: 'From', type: 'status' }, { key: 'newStatus', label: 'To', type: 'status' }, { key: 'changedBy', label: 'By' }, { key: 'note', label: 'Note' }],
  filters: [{ name: 'entityType', label: 'Type', options: opts('Project', 'Milestone', 'WorkOrder', 'Ncr', 'Capa', 'Shipment', 'Eco', 'Rma', 'Document') }],
});

// ----------------------------------------------------------------- Production
add({
  path: 'production-records', title: 'Shift production records', singular: 'production record',
  columns: [{ key: 'recordDate', label: 'Date', type: 'date' }, { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'lineName', label: 'Line' }, { key: 'shiftName', label: 'Shift' },
    { key: 'workOrderId', label: 'Work order', lookup: 'work-orders', sortable: false }, { key: 'plannedOutput', label: 'Planned', type: 'num' }, { key: 'actualOutput', label: 'Actual', type: 'num' },
    { key: 'goodUnits', label: 'Good', type: 'num' }, { key: 'reworkUnits', label: 'Rework', type: 'num' }, { key: 'wip', label: 'WIP', type: 'num' }],
  fields: [customer, look('siteId', 'Site', 'sites', { required: true }), look('workOrderId', 'Work order', 'work-orders'), date('recordDate', 'Date', { required: true }),
    select('shiftName', 'Shift', opts('Day', 'Night')), text('lineName', 'Line'), num('plannedOutput', 'Planned output', { min: 0 }), num('actualOutput', 'Actual output', { min: 0 }),
    num('goodUnits', 'Good units', { min: 0 }), num('reworkUnits', 'Rework units', { min: 0 }), num('wip', 'WIP', { min: 0 })],
  filters: [{ name: 'siteId', label: 'Site', lookup: 'sites' }, { name: 'shiftName', label: 'Shift', options: opts('Day', 'Night') }],
});

add({
  path: 'production-lines', title: 'Lines, capacity & constraints', singular: 'line', description: 'Internal view: line capacity, utilisation, changeovers and constraints',
  columns: [{ key: 'name', label: 'Line' }, { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'capacityPerShift', label: 'Capacity / shift', type: 'num' },
    { key: 'utilization', label: 'Utilisation', type: 'progress' }, { key: 'lastChangeoverMins', label: 'Last changeover (min)' }, { key: 'constraintNote', label: 'Constraint' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [look('siteId', 'Site', 'sites', { required: true }), text('name', 'Line name', { required: true }), num('capacityPerShift', 'Capacity per shift', { min: 0 }), num('utilization', 'Utilisation %', { min: 0 }),
    select('status', 'Status', opts('RUNNING', 'CHANGEOVER', 'RAMPING', 'DOWN'), { default: 'RUNNING' }), num('lastChangeoverMins', 'Last changeover (min)'), text('constraintNote', 'Constraint')],
  filters: [{ name: 'siteId', label: 'Site', lookup: 'sites' }],
});

add({
  path: 'inspections', title: 'AOI / X-ray / visual inspection', singular: 'inspection result',
  columns: [{ key: 'resultDate', label: 'Date', type: 'date' }, { key: 'inspectionMethod', label: 'Method', type: 'status' }, { key: 'defectMode', label: 'Defect mode' }, { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false },
    { key: 'workOrderId', label: 'Work order', lookup: 'work-orders', sortable: false }, { key: 'inspected', label: 'Inspected', type: 'num' }, { key: 'defects', label: 'Defects', type: 'num' }],
  fields: [customer, look('siteId', 'Site', 'sites'), look('workOrderId', 'Work order', 'work-orders'), select('inspectionMethod', 'Method', opts('AOI', 'XRAY', 'VISUAL'), { required: true }),
    text('defectMode', 'Defect mode'), num('inspected', 'Inspected', { min: 0 }), num('defects', 'Defects', { min: 0 }), date('resultDate', 'Date')],
  filters: [{ name: 'inspectionMethod', label: 'Method', options: opts('AOI', 'XRAY', 'VISUAL') }, { name: 'siteId', label: 'Site', lookup: 'sites' }],
});

add({
  path: 'site-transfers', title: 'Inter-facility transfers', singular: 'transfer',
  columns: [{ key: 'workOrderId', label: 'Work order', lookup: 'work-orders', sortable: false }, { key: 'fromSiteId', label: 'From', lookup: 'sites', sortable: false }, { key: 'toSiteId', label: 'To', lookup: 'sites', sortable: false }, { key: 'status', label: 'Status', type: 'status' }, { key: 'note', label: 'Note' }],
  fields: [customer, look('workOrderId', 'Work order', 'work-orders'), look('fromSiteId', 'From site', 'sites', { required: true }), look('toSiteId', 'To site', 'sites', { required: true }),
    select('status', 'Status', opts('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'ON_HOLD'), { default: 'PLANNED' }), text('note', 'Note')],
  filters: [{ name: 'status', label: 'Status', options: opts('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'ON_HOLD') }],
});

// ----------------------------------------------------------------- Quality
add({
  path: 'ncr', title: 'NCR - non-conformance reports', singular: 'NCR', description: 'Open an NCR for containment, 5-Why / fishbone analysis and photo evidence',
  columns: [{ key: 'ncrNumber', label: 'NCR' }, { key: 'title', label: 'Title' }, { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false }, { key: 'severity', label: 'Severity', type: 'status' },
    { key: 'detectedDate', label: 'Detected', type: 'date' }, { key: 'escaped', label: 'Escaped', type: 'bool' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('ncrNumber', 'NCR number', { required: true }), look('projectId', 'Project', 'projects'), look('workOrderId', 'Work order', 'work-orders'), text('title', 'Title', { required: true }),
    select('severity', 'Severity', SEVERITY, { default: 'MINOR' }), select('status', 'Status', opts('OPEN', 'IN_PROGRESS', 'CLOSED'), { default: 'OPEN' }), date('detectedDate', 'Detected on', { default: () => new Date().toISOString().slice(0, 10) }),
    check('escaped', 'Escaped to customer'), area('description', 'Description'), area('containment', 'Containment action'), area('rootCause', 'Root cause'),
    area('fiveWhy', '5-Why analysis', { help: 'Write one why per line' }), area('fishbone', 'Fishbone categories (Man / Machine / Method / Material / Measurement / Environment)')],
  filters: [{ name: 'status', label: 'Status', options: opts('OPEN', 'IN_PROGRESS', 'CLOSED') }, { name: 'severity', label: 'Severity', options: SEVERITY }],
  drill: (row) => <NcrDrill ncr={row} />,
});

add({
  path: 'capa', title: 'CAPA - corrective & preventive actions', singular: 'CAPA',
  columns: [{ key: 'capaNumber', label: 'CAPA' }, { key: 'kind', label: 'Type', type: 'status' }, { key: 'ncrId', label: 'NCR', lookup: 'ncr', sortable: false }, { key: 'actionPlan', label: 'Action' },
    { key: 'ownerName', label: 'Owner' }, { key: 'dueDate', label: 'Due', type: 'date' }, { key: 'effectivenessVerified', label: 'Effective?', type: 'bool' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('capaNumber', 'CAPA number', { required: true }), look('ncrId', 'Related NCR', 'ncr'), select('kind', 'Type', opts('CORRECTIVE', 'PREVENTIVE'), { default: 'CORRECTIVE' }),
    area('actionPlan', 'Action plan'), text('ownerName', 'Owner'), date('dueDate', 'Due date'), select('status', 'Status', opts('OPEN', 'IN_PROGRESS', 'VERIFIED', 'CLOSED'), { default: 'OPEN' }),
    check('effectivenessVerified', 'Effectiveness verified'), area('effectivenessNotes', 'Effectiveness verification notes')],
  filters: [{ name: 'status', label: 'Status', options: opts('OPEN', 'IN_PROGRESS', 'VERIFIED', 'CLOSED') }, { name: 'kind', label: 'Type', options: opts('CORRECTIVE', 'PREVENTIVE') }],
});

add({
  path: 'eight-d', title: '8D problem solving', singular: '8D report',
  columns: [{ key: 'title', label: 'Title' }, { key: 'ncrId', label: 'NCR', lookup: 'ncr', sortable: false }, { key: 'd1Team', label: 'Team' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('ncrId', 'Related NCR', 'ncr'), text('title', 'Title', { required: true }), select('status', 'Status', opts('OPEN', 'IN_PROGRESS', 'CLOSED'), { default: 'OPEN' }), text('d1Team', 'D1 Team'),
    area('d2Problem', 'D2 Problem description'), area('d3Containment', 'D3 Containment'), area('d4RootCause', 'D4 Root cause'), area('d5Corrective', 'D5 Corrective action'),
    area('d6Implementation', 'D6 Implementation / validation'), area('d7Prevention', 'D7 Prevent recurrence'), area('d8Recognition', 'D8 Team recognition')],
  filters: [{ name: 'status', label: 'Status', options: opts('OPEN', 'IN_PROGRESS', 'CLOSED') }],
});

add({
  path: 'certifications', title: 'Certifications & compliance library', singular: 'certification', description: 'ISO, IATF, AS/EN, IRIS, NADCAP, FDA - with expiry tracking',
  defaultSort: 'expiryDate,asc',
  columns: [{ key: 'name', label: 'Certification' }, { key: 'standard', label: 'Standard' }, { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'certificateNo', label: 'Certificate no.' },
    { key: 'issueDate', label: 'Issued', type: 'date' }, { key: 'expiryDate', label: 'Expires', type: 'date' }, { key: 'status', label: 'Status', type: 'status' }, { key: 'renewalTask', label: 'Renewal task' }],
  fields: [text('name', 'Name', { required: true }), select('standard', 'Standard', opts('ISO 9001', 'IATF 16949', 'AS/EN 9100', 'IRIS', 'NADCAP', 'ISO 13485', 'FDA', 'ISO 14001', 'Other'), { required: true }),
    look('siteId', 'Site', 'sites'), text('certificateNo', 'Certificate no.'), date('issueDate', 'Issue date'), date('expiryDate', 'Expiry date'),
    select('status', 'Status', opts('VALID', 'EXPIRING', 'EXPIRED'), { default: 'VALID' }), text('renewalTask', 'Renewal task'), look('documentId', 'Certificate document', 'documents')],
  filters: [{ name: 'status', label: 'Status', options: opts('VALID', 'EXPIRING', 'EXPIRED') }, { name: 'siteId', label: 'Site', lookup: 'sites' }],
});

add({
  path: 'audits', title: 'Audits', singular: 'audit', description: 'Open an audit to review its checklist and findings',
  columns: [{ key: 'name', label: 'Audit' }, { key: 'kind', label: 'Type', type: 'status' }, { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'auditDate', label: 'Date', type: 'date' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customerOpt, text('name', 'Audit name', { required: true }), select('kind', 'Type', opts('INTERNAL', 'EXTERNAL', 'CUSTOMER', 'SUPPLIER'), { default: 'INTERNAL' }), look('siteId', 'Site', 'sites'),
    date('auditDate', 'Audit date'), select('status', 'Status', opts('SCHEDULED', 'IN_PROGRESS', 'COMPLETED'), { default: 'SCHEDULED' }), area('checklist', 'Checklist (one item per line, use | to separate)'), area('notes', 'Notes')],
  filters: [{ name: 'status', label: 'Status', options: opts('SCHEDULED', 'IN_PROGRESS', 'COMPLETED') }, { name: 'kind', label: 'Type', options: opts('INTERNAL', 'EXTERNAL', 'CUSTOMER', 'SUPPLIER') }],
  drill: (row) => <AuditDrill audit={row} />,
});

add({
  path: 'audit-findings', title: 'Audit findings', singular: 'finding',
  columns: [{ key: 'description', label: 'Finding' }, { key: 'auditId', label: 'Audit', lookup: 'audits', sortable: false }, { key: 'severity', label: 'Severity', type: 'status' }, { key: 'closedDate', label: 'Closed', type: 'date' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('auditId', 'Audit', 'audits', { required: true }), area('description', 'Finding', { required: true }), select('severity', 'Severity', SEVERITY, { default: 'MINOR' }),
    select('status', 'Status', opts('OPEN', 'IN_PROGRESS', 'CLOSED'), { default: 'OPEN' }), date('closedDate', 'Closed on')],
  filters: [{ name: 'status', label: 'Status', options: opts('OPEN', 'IN_PROGRESS', 'CLOSED') }, { name: 'auditId', label: 'Audit', lookup: 'audits' }],
});

add({
  path: 'calibrations', title: 'Calibration & Gage R&R', singular: 'record',
  columns: [{ key: 'instrument', label: 'Instrument / study' }, { key: 'kind', label: 'Type', type: 'status' }, { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'lastDate', label: 'Last', type: 'date' },
    { key: 'dueDate', label: 'Due', type: 'date' }, { key: 'resultValue', label: 'GRR %' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [text('instrument', 'Instrument / study', { required: true }), select('kind', 'Type', opts('CALIBRATION', 'GAGE_RR'), { default: 'CALIBRATION' }), look('siteId', 'Site', 'sites'), date('lastDate', 'Last done'), date('dueDate', 'Due'),
    num('resultValue', 'Gage R&R % (if applicable)'), select('status', 'Status', opts('VALID', 'DUE_SOON', 'OVERDUE', 'MARGINAL'), { default: 'VALID' })],
  filters: [{ name: 'kind', label: 'Type', options: opts('CALIBRATION', 'GAGE_RR') }, { name: 'status', label: 'Status', options: opts('VALID', 'DUE_SOON', 'OVERDUE', 'MARGINAL') }],
});

add({
  path: 'spc-measurements', title: 'SPC measurements', singular: 'measurement', description: 'Raw data behind the control charts',
  columns: [{ key: 'characteristic', label: 'Characteristic' }, { key: 'subgroupNo', label: 'Sample #' }, { key: 'measuredValue', label: 'Value' }, { key: 'lsl', label: 'LSL' }, { key: 'usl', label: 'USL' }, { key: 'measuredAt', label: 'Measured', type: 'datetime' }],
  fields: [customer, look('projectId', 'Project', 'projects'), text('characteristic', 'Characteristic', { required: true }), num('subgroupNo', 'Sample #'), num('measuredValue', 'Value', { required: true }), num('lsl', 'Lower spec limit'), num('usl', 'Upper spec limit')],
  filters: [{ name: 'projectId', label: 'Project', lookup: 'projects' }],
  defaultSort: 'id,desc',
});

// ----------------------------------------------------------------- Supply chain
add({
  path: 'suppliers', title: 'Suppliers & scorecards', singular: 'supplier',
  columns: [{ key: 'name', label: 'Supplier' }, { key: 'code', label: 'Code' }, { key: 'country', label: 'Country' }, { key: 'rating', label: 'Rating' }, { key: 'onTimePct', label: 'On-time %', type: 'progress' },
    { key: 'qualityPct', label: 'Quality %', type: 'progress' }, { key: 'avgLeadDays', label: 'Lead time (d)' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [text('name', 'Supplier name', { required: true }), text('code', 'Code', { required: true }), text('country', 'Country'), { name: 'contactEmail', label: 'Contact email', type: 'email' },
    num('rating', 'Rating (0-100)', { min: 0 }), num('onTimePct', 'On-time delivery %', { min: 0 }), num('qualityPct', 'Quality %', { min: 0 }), num('avgLeadDays', 'Average lead time (days)', { min: 0 }),
    select('status', 'Status', opts('APPROVED', 'ON_WATCH', 'BLOCKED'), { default: 'APPROVED' })],
  filters: [{ name: 'status', label: 'Status', options: opts('APPROVED', 'ON_WATCH', 'BLOCKED') }],
});

add({
  path: 'purchase-orders', title: 'Purchase orders', singular: 'purchase order',
  columns: [{ key: 'poNumber', label: 'PO' }, { key: 'supplierId', label: 'Supplier', lookup: 'suppliers', sortable: false }, { key: 'partNumber', label: 'Part' }, { key: 'qty', label: 'Qty', type: 'num' },
    { key: 'orderDate', label: 'Ordered', type: 'date' }, { key: 'promisedDate', label: 'Promised', type: 'date' }, { key: 'receivedDate', label: 'Received', type: 'date' }, { key: 'leadTimeDays', label: 'Lead (d)' },
    { key: 'incomingInspection', label: 'Incoming insp.', type: 'status' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('poNumber', 'PO number', { required: true }), look('supplierId', 'Supplier', 'suppliers', { required: true }), look('projectId', 'Project', 'projects'), text('partNumber', 'Part number'),
    num('qty', 'Quantity', { min: 0 }), num('unitPrice', 'Unit price', { min: 0 }), select('status', 'Status', opts('OPEN', 'PARTIALLY_RECEIVED', 'RECEIVED', 'CANCELLED'), { default: 'OPEN' }),
    date('orderDate', 'Order date'), date('promisedDate', 'Promised date'), date('receivedDate', 'Received date'), select('incomingInspection', 'Incoming inspection', opts('PENDING', 'PASSED', 'FAILED'), { default: 'PENDING' }), num('leadTimeDays', 'Lead time (days)')],
  filters: [{ name: 'status', label: 'Status', options: opts('OPEN', 'PARTIALLY_RECEIVED', 'RECEIVED', 'CANCELLED') }, { name: 'supplierId', label: 'Supplier', lookup: 'suppliers' }, { name: 'incomingInspection', label: 'Inspection', options: opts('PENDING', 'PASSED', 'FAILED') }],
});

const stockCols = [{ key: 'partNumber', label: 'Part' }, { key: 'description', label: 'Description' }, { key: 'siteId', label: 'Site', lookup: 'sites', sortable: false }, { key: 'binLocation', label: 'Bin' },
  { key: 'onHand', label: 'On hand', type: 'num' }, { key: 'allocated', label: 'Allocated', type: 'num' },
  { key: 'available', label: 'Available', noSort: true, render: (r) => { const a = (r.onHand || 0) - (r.allocated || 0); return <span className={r.minQty && a < r.minQty ? 'text-danger fw-semibold' : ''}>{a.toLocaleString()}</span>; } },
  { key: 'consignmentQty', label: 'Consignment', type: 'num' }, { key: 'minQty', label: 'Min' }, { key: 'maxQty', label: 'Max' }, { key: 'lifecycle', label: 'Lifecycle', type: 'status' }];
const stockFields = [customer, text('partNumber', 'Part number', { required: true }), text('description', 'Description'), look('siteId', 'Site', 'sites'), text('binLocation', 'Bin / location'), text('lotNumber', 'Lot'),
  num('onHand', 'On hand', { min: 0 }), num('allocated', 'Allocated', { min: 0 }), num('consignmentQty', 'Consignment stock', { min: 0 }), num('minQty', 'Minimum', { min: 0 }), num('maxQty', 'Maximum', { min: 0 }),
  select('lifecycle', 'Lifecycle', opts('ACTIVE', 'NRND', 'EOL'), { default: 'ACTIVE' }), text('alternatePart', 'Alternate part'), num('lastTimeBuyQty', 'Last-time-buy qty'), text('redesignStatus', 'Redesign status')];
add({
  path: 'inventory', title: 'Inventory', singular: 'inventory item', description: 'Global, allocated, available and consignment stock with min/max thresholds',
  columns: stockCols, fields: stockFields,
  filters: [{ name: 'siteId', label: 'Site', lookup: 'sites' }, { name: 'lifecycle', label: 'Lifecycle', options: opts('ACTIVE', 'NRND', 'EOL') }],
});
R.obsolescence = {
  ...R.inventory, path: 'inventory', title: 'Obsolescence (NRND / EOL parts)', description: 'Lifecycle status, alternates, last-time-buy planning and redesign tracking',
  columns: [{ key: 'partNumber', label: 'Part' }, { key: 'description', label: 'Description' }, { key: 'lifecycle', label: 'Lifecycle', type: 'status' }, { key: 'onHand', label: 'On hand', type: 'num' }, { key: 'alternatePart', label: 'Alternate' },
    { key: 'lastTimeBuyQty', label: 'LTB qty', type: 'num' }, { key: 'redesignStatus', label: 'Redesign status' }],
  filters: [{ name: 'lifecycle', label: 'Lifecycle', options: opts('NRND', 'EOL') }],
};

add({
  path: 'shipments', title: 'Shipments & logistics', singular: 'shipment', description: 'Tracking, customs milestones, exceptions and ETA updates - open one to see its tracking events',
  columns: [{ key: 'shipmentNo', label: 'Shipment' }, { key: 'direction', label: 'Direction', type: 'status' }, { key: 'carrier', label: 'Carrier' }, { key: 'origin', label: 'Origin' }, { key: 'destination', label: 'Destination' },
    { key: 'customsStatus', label: 'Customs', type: 'status' }, { key: 'eta', label: 'ETA', type: 'date' }, { key: 'status', label: 'Status', type: 'status' }, { key: 'exceptionNote', label: 'Exception' }],
  fields: [customer, text('shipmentNo', 'Shipment no.', { required: true }), look('projectId', 'Project', 'projects'), select('direction', 'Direction', opts('INBOUND', 'OUTBOUND'), { default: 'OUTBOUND' }), text('carrier', 'Carrier'), text('trackingNo', 'Tracking no.'),
    text('origin', 'Origin'), text('destination', 'Destination'), select('status', 'Status', opts('IN_TRANSIT', 'DELIVERED', 'DELAYED', 'EXCEPTION', 'CANCELLED'), { default: 'IN_TRANSIT' }),
    select('customsStatus', 'Customs', opts('NOT_REQUIRED', 'IN_CUSTOMS', 'HELD_AT_CUSTOMS', 'CLEARED_EXPORT', 'CLEARED'), { default: 'NOT_REQUIRED' }), date('eta', 'ETA'), date('shippedDate', 'Shipped'), date('deliveredDate', 'Delivered'), text('exceptionNote', 'Exception note')],
  filters: [{ name: 'status', label: 'Status', options: opts('IN_TRANSIT', 'DELIVERED', 'DELAYED', 'EXCEPTION', 'CANCELLED') }, { name: 'direction', label: 'Direction', options: opts('INBOUND', 'OUTBOUND') }],
  drill: (row) => <ShipmentEventsDrill shipment={row} />,
});

add({
  path: 'shipment-events', title: 'Tracking events', singular: 'tracking event',
  columns: [{ key: 'eventTime', label: 'Time', type: 'datetime' }, { key: 'eventName', label: 'Event' }, { key: 'location', label: 'Location' }, { key: 'shipmentId', label: 'Shipment', lookup: 'shipments', sortable: false }],
  fields: [customer, look('shipmentId', 'Shipment', 'shipments', { required: true }), text('eventName', 'Event', { required: true }), text('location', 'Location')],
  filters: [{ name: 'shipmentId', label: 'Shipment', lookup: 'shipments' }],
});

add({
  path: 'forecasts', title: 'Forecast collaboration', singular: 'forecast line', description: 'Customer forecast, MRP output, capacity commitment and actuals',
  columns: [{ key: 'partNumber', label: 'Part' }, { key: 'forecastPeriod', label: 'Period' }, { key: 'forecastQty', label: 'Forecast', type: 'num' }, { key: 'mrpQty', label: 'MRP output', type: 'num' },
    { key: 'committedQty', label: 'Capacity committed', type: 'num' }, { key: 'actualQty', label: 'Actual', type: 'num' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('projectId', 'Project', 'projects'), text('partNumber', 'Part number', { required: true }), text('forecastPeriod', 'Period (YYYY-MM)', { required: true }), num('forecastQty', 'Forecast qty', { min: 0 }),
    num('mrpQty', 'MRP output', { min: 0 }), num('committedQty', 'Capacity committed', { min: 0 }), num('actualQty', 'Actual', { min: 0 }), select('status', 'Status', opts('SUBMITTED', 'FROZEN'), { default: 'SUBMITTED' })],
  filters: [{ name: 'status', label: 'Status', options: opts('SUBMITTED', 'FROZEN') }],
  defaultSort: 'forecastPeriod,desc',
});

// ----------------------------------------------------------------- After-sales
const RMA_FLOW = ['REQUESTED', 'APPROVED', 'IN_TRANSIT', 'RECEIVED', 'IN_REPAIR', 'TESTING', 'SHIPPED_BACK', 'CLOSED'];
add({
  path: 'rma', title: 'RMA requests', singular: 'RMA', description: 'Self-service returns: reason codes, return label, tracking and triage routing',
  columns: [{ key: 'rmaNumber', label: 'RMA' }, { key: 'product', label: 'Product' }, { key: 'serialNumber', label: 'Serial' }, { key: 'reasonCode', label: 'Reason', type: 'status' }, { key: 'warrantyStatus', label: 'Warranty' },
    { key: 'labelCode', label: 'Return label' }, { key: 'triageRoute', label: 'Triage route' }, { key: 'requestedDate', label: 'Requested', type: 'date' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('product', 'Product', { required: true }), text('serialNumber', 'Serial number', { required: true }),
    select('reasonCode', 'Reason code', opts('FAILED_IN_FIELD', 'DOA', 'WARRANTY', 'PHYSICAL_DAMAGE', 'WRONG_ITEM', 'OTHER'), { required: true }),
    select('warrantyStatus', 'Warranty', opts('IN_WARRANTY', 'OUT_OF_WARRANTY')), text('inboundTracking', 'Inbound tracking no.'), area('description', 'Describe the problem')],
  filters: [{ name: 'status', label: 'Status', options: RMA_FLOW }, { name: 'reasonCode', label: 'Reason', options: opts('FAILED_IN_FIELD', 'DOA', 'WARRANTY', 'PHYSICAL_DAMAGE', 'WRONG_ITEM', 'OTHER') }],
  canEdit: (u) => u.internal,
  rowActions: [{
    label: 'Advance', tone: 'success', show: (r, u) => u.internal && r.status !== 'CLOSED',
    run: async (r, { reload, toast }) => { try { const n = await post(`/rma/${r.id}/advance`); toast.success(`RMA moved to ${n.status}`); reload(); } catch (e) { toast.error(errorMessage(e)); } },
  }],
  drill: (row) => <RmaDrill rma={row} flow={RMA_FLOW} />,
});

add({
  path: 'repairs', title: 'Repair cases', singular: 'repair case', description: 'Diagnostics, quote & approval workflow, repair actions, final test and outbound tracking',
  columns: [{ key: 'id', label: 'Case #' }, { key: 'rmaId', label: 'RMA', lookup: 'rma', sortable: false }, { key: 'diagnostics', label: 'Diagnostics' }, { key: 'quoteAmount', label: 'Quote', type: 'money' },
    { key: 'quoteStatus', label: 'Quote status', type: 'status' }, { key: 'finalTestResult', label: 'Final test' }, { key: 'outboundTracking', label: 'Outbound tracking' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, look('rmaId', 'RMA', 'rma', { required: true, createOnly: true }), area('diagnostics', 'Diagnostics'), area('repairActions', 'Repair actions log'), select('finalTestResult', 'Final test result', opts('PASS', 'FAIL')),
    text('outboundTracking', 'Outbound tracking'), select('status', 'Status', opts('OPEN', 'IN_REPAIR', 'AWAITING_APPROVAL', 'TESTING', 'COMPLETED', 'CLOSED'), { default: 'OPEN' })],
  filters: [{ name: 'status', label: 'Status', options: opts('OPEN', 'IN_REPAIR', 'AWAITING_APPROVAL', 'TESTING', 'COMPLETED', 'CLOSED') }],
  rowActions: [{
    label: 'Send quote', show: (r, u) => u.internal && r.quoteStatus !== 'APPROVED' && r.quoteStatus !== 'PENDING',
    run: async (r, { reload, toast }) => {
      const amount = window.prompt('Quote amount for the customer');
      if (!amount) return;
      try { await post(`/repairs/${r.id}/request-quote`, { amount }); toast.success('Quote sent for customer approval'); reload(); } catch (e) { toast.error(errorMessage(e)); }
    },
  }],
});

add({
  path: 'warranty', title: 'Warranty claims', singular: 'warranty claim', canEdit: (u) => u.internal, description: 'Coverage checks, claims workflow and approvals',
  columns: [{ key: 'claimNumber', label: 'Claim' }, { key: 'rmaId', label: 'RMA', lookup: 'rma', sortable: false }, { key: 'product', label: 'Product' }, { key: 'failureMode', label: 'Failure mode' }, { key: 'coverage', label: 'Coverage', type: 'status' },
    { key: 'amount', label: 'Amount', type: 'money' }, { key: 'approver', label: 'Approver' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('claimNumber', 'Claim number', { required: true }), look('rmaId', 'RMA', 'rma'), text('product', 'Product'), text('failureMode', 'Failure mode'),
    select('coverage', 'Coverage', opts('IN_WARRANTY', 'OUT_OF_WARRANTY'), { default: 'IN_WARRANTY' }), num('amount', 'Claim amount', { min: 0 }), text('approver', 'Approver'),
    select('status', 'Status', opts('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED'), { default: 'SUBMITTED' })],
  filters: [{ name: 'status', label: 'Status', options: opts('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED') }, { name: 'coverage', label: 'Coverage', options: opts('IN_WARRANTY', 'OUT_OF_WARRANTY') }],
});

add({
  path: 'spare-parts', title: 'Spare parts catalogue', singular: 'spare part', description: 'Catalogue, stock availability and cross-references',
  columns: [{ key: 'partNumber', label: 'Part' }, { key: 'name', label: 'Name' }, { key: 'crossReference', label: 'Cross reference' }, { key: 'stockQty', label: 'In stock', type: 'num' }, { key: 'price', label: 'Price', type: 'money' }, { key: 'lifecycle', label: 'Lifecycle', type: 'status' }],
  fields: [text('partNumber', 'Part number', { required: true }), text('name', 'Name', { required: true }), text('crossReference', 'Cross reference'), num('stockQty', 'Stock qty', { min: 0 }), num('price', 'Price', { min: 0 }),
    select('lifecycle', 'Lifecycle', opts('ACTIVE', 'NRND', 'EOL'), { default: 'ACTIVE' })],
  filters: [{ name: 'lifecycle', label: 'Lifecycle', options: opts('ACTIVE', 'NRND', 'EOL') }],
});

add({
  path: 'spare-part-orders', title: 'Spare part orders', singular: 'spare part order', canEdit: (u) => u.internal,
  columns: [{ key: 'orderNumber', label: 'Order' }, { key: 'sparePartId', label: 'Part', lookup: 'spare-parts', sortable: false }, { key: 'qty', label: 'Qty' }, { key: 'orderedDate', label: 'Ordered', type: 'date' }, { key: 'trackingNo', label: 'Tracking' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('orderNumber', 'Order number', { required: true, default: () => `SPO-${Math.floor(Math.random() * 9000 + 1000)}` }), look('sparePartId', 'Spare part', 'spare-parts', { required: true }), num('qty', 'Quantity', { required: true, min: 1, default: 1 }),
    date('orderedDate', 'Order date', { default: () => new Date().toISOString().slice(0, 10) }), text('trackingNo', 'Tracking no.'), select('status', 'Status', opts('ORDERED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED'), { default: 'ORDERED' })],
  filters: [{ name: 'status', label: 'Status', options: opts('ORDERED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED') }],
});

add({
  path: 'eol-notices', title: 'EOL notices & LTB programs', singular: 'EOL notice', description: 'Last-time-buy, long-term storage, consignment and migration coordination',
  columns: [{ key: 'partNumber', label: 'Part' }, { key: 'title', label: 'Notice' }, { key: 'noticeDate', label: 'Noticed', type: 'date' }, { key: 'lastTimeBuyDate', label: 'Last buy', type: 'date' }, { key: 'ltbQty', label: 'LTB qty', type: 'num' },
    { key: 'consignmentQty', label: 'Consignment', type: 'num' }, { key: 'migrationPlan', label: 'Migration plan' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, text('partNumber', 'Part number', { required: true }), text('title', 'Title', { required: true }), date('noticeDate', 'Notice date'), date('lastTimeBuyDate', 'Last time buy date'), num('ltbQty', 'LTB quantity'),
    text('storagePlan', 'Long-term storage plan'), num('consignmentQty', 'Consignment qty'), area('migrationPlan', 'Redesign / migration plan'), select('status', 'Status', opts('ANNOUNCED', 'LTB_OPEN', 'LTB_CLOSED', 'CLOSED'), { default: 'ANNOUNCED' })],
  filters: [{ name: 'status', label: 'Status', options: opts('ANNOUNCED', 'LTB_OPEN', 'LTB_CLOSED', 'CLOSED') }],
});

// ----------------------------------------------------------------- Collaboration
add({
  path: 'approvals', title: 'Approvals', singular: 'approval', canEdit: (u) => u.internal, canCreate: (u) => u.internal, description: 'Documents, stage gates, ECOs and repair quotes waiting for a decision',
  columns: [{ key: 'title', label: 'Request' }, { key: 'entityType', label: 'Type', type: 'status' }, { key: 'requestedBy', label: 'Requested by' }, { key: 'approverRole', label: 'Approver role' }, { key: 'decidedBy', label: 'Decided by' },
    { key: 'decidedAt', label: 'Decided', type: 'datetime' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [customer, select('entityType', 'Type', opts('DOCUMENT', 'STAGE_GATE', 'ECO', 'REPAIR_QUOTE'), { required: true }), num('entityId', 'Record id'), text('title', 'Request', { required: true }), text('requestedBy', 'Requested by'),
    select('approverRole', 'Approver role', opts('CUSTOMER', 'ENGINEERING', 'QUALITY', 'ADMIN'))],
  filters: [{ name: 'status', label: 'Status', options: opts('PENDING', 'APPROVED', 'REJECTED') }, { name: 'entityType', label: 'Type', options: opts('DOCUMENT', 'STAGE_GATE', 'ECO', 'REPAIR_QUOTE') }],
  rowActions: ['APPROVED', 'REJECTED'].map((decision) => ({
    label: decision === 'APPROVED' ? 'Approve' : 'Reject', tone: decision === 'APPROVED' ? 'success' : 'danger', show: (r) => r.status === 'PENDING',
    run: async (r, { reload, toast }) => {
      const note = window.prompt(`${decision === 'APPROVED' ? 'Approve' : 'Reject'} - optional comment`, '');
      if (note === null) return;
      try { await post(`/approvals/${r.id}/decide`, { decision, note }); toast.success(decision === 'APPROVED' ? 'Approved' : 'Rejected'); reload(); } catch (e) { toast.error(errorMessage(e)); }
    },
  })),
});

add({
  path: 'revisions', title: 'Revision history', singular: 'revision', readOnly: true,
  columns: [{ key: 'documentId', label: 'Document', lookup: 'documents', sortable: false }, { key: 'revisionLabel', label: 'Revision' }, { key: 'changeSummary', label: 'Change summary' }, { key: 'createdBy', label: 'By' }, { key: 'createdAt', label: 'When', type: 'datetime' }],
  filters: [{ name: 'documentId', label: 'Document', lookup: 'documents' }],
});

// ----------------------------------------------------------------- Admin
add({
  path: 'users', title: 'Users', singular: 'user', description: 'Role assignment and customer segregation',
  columns: [{ key: 'fullName', label: 'Name' }, { key: 'username', label: 'Username' }, { key: 'email', label: 'Email' }, { key: 'roleName', label: 'Role', sortable: false }, { key: 'customerName', label: 'Customer', sortable: false }, { key: 'internal', label: 'Internal', type: 'bool', sortable: false }, { key: 'active', label: 'Active', type: 'bool' }],
  fields: [text('fullName', 'Full name', { required: true }), text('username', 'Username', { required: true }), { name: 'email', label: 'Email', type: 'email', required: true },
    look('roleId', 'Role', 'roles', { required: true }), look('customerId', 'Customer account', 'customers', { help: 'Required for customer-side roles; ignored for internal roles' }), look('siteId', 'Home site', 'sites'),
    { name: 'password', label: 'Password', type: 'password', minLength: 8, help: 'Min 8 characters. Leave empty when editing to keep the current password.' }, check('active', 'Active', { default: true })],
  filters: [{ name: 'roleId', label: 'Role', lookup: 'roles' }, { name: 'customerId', label: 'Customer', lookup: 'customers' }],
  save: async (body, initial) => {
    if (!initial.id && !body.password) throw Object.assign(new Error('Password is required'), { response: { data: { message: 'Password is required', data: { password: 'Required for new users' } } } });
    return initial.id ? put(`/users/${initial.id}`, body) : post('/users', body);
  },
});

add({
  path: 'customers', title: 'Customer accounts', singular: 'customer',
  columns: [{ key: 'name', label: 'Customer' }, { key: 'code', label: 'Code' }, { key: 'industry', label: 'Industry' }, { key: 'country', label: 'Country' }, { key: 'contactName', label: 'Contact' }, { key: 'contactEmail', label: 'Email' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [text('name', 'Name', { required: true }), text('code', 'Code', { required: true, help: 'Used by customer users when registering' }), text('industry', 'Industry'), text('country', 'Country'), text('contactName', 'Contact name'),
    { name: 'contactEmail', label: 'Contact email', type: 'email' }, select('status', 'Status', opts('ACTIVE', 'INACTIVE'), { default: 'ACTIVE' })],
});

add({
  path: 'sites', title: 'Sites / facilities', singular: 'site',
  columns: [{ key: 'name', label: 'Site' }, { key: 'code', label: 'Code' }, { key: 'city', label: 'City' }, { key: 'country', label: 'Country' }, { key: 'capacityPerDay', label: 'Capacity / day', type: 'num' }, { key: 'status', label: 'Status', type: 'status' }],
  fields: [text('name', 'Name', { required: true }), text('code', 'Code', { required: true }), text('city', 'City'), text('country', 'Country'), num('capacityPerDay', 'Capacity per day', { min: 0 }), select('status', 'Status', opts('ACTIVE', 'RAMPING', 'INACTIVE'), { default: 'ACTIVE' })],
});

export default R;
