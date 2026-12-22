import { useRef, useState } from 'react';
import { Download as DownloadIcon, Paperclip as PaperclipIcon, Trash2 as Trash2Icon } from 'lucide-react';
import { del, download, errorMessage, get, post } from '../services/api';
import useFetch from '../hooks/useFetch';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { canWrite } from '../utils/access';
import { fmtBytes, fmtDate, fmtDateTime, fmtNum } from '../utils/format';
import { EmptyState, ErrorState, Loader, StatusBadge } from './ui';

const useList = (path, params) => {
  const r = useFetch(`/${path}`, { size: 200, sort: 'id,asc', ...params });
  return { ...r, rows: r.data?.content || [] };
};

/** Drill-down: build stages of a work order, with line/shift progress and bottleneck markers. */
export function OperationsDrill({ workOrder: wo }) {
  const { rows, loading, error } = useList('operations', { workOrderId: wo.id, sort: 'sequenceNo,asc' });
  const pct = wo.qtyPlanned ? Math.round((wo.qtyCompleted / wo.qtyPlanned) * 100) : 0;
  return (
    <div>
      <div className="row g-3 mb-3">
        {[['Line', wo.lineName], ['Shift', wo.shiftName], ['Throughput', wo.throughputPerHr ? `${wo.throughputPerHr} units/hr` : '-'], ['Cycle time', wo.cycleTimeSec ? `${wo.cycleTimeSec} s` : '-'], ['Completion', `${pct}%`]].map(([k, v]) => (
          <div className="col-6 col-md" key={k}><div className="small text-muted">{k}</div><div className="fw-semibold">{v || '-'}</div></div>
        ))}
      </div>
      {wo.bottleneck && <div className="alert alert-warning py-2">This work order is flagged as a bottleneck.</div>}
      <h6>Build stages</h6>
      {loading ? <Loader /> : error ? <ErrorState message={error} /> : rows.length === 0 ? <EmptyState title="No stages recorded" /> : (
        <div className="d-flex flex-column gap-2">
          {rows.map((o) => (
            <div key={o.id} className="d-flex align-items-center gap-3">
              <div style={{ width: 28 }} className="text-muted small">{o.sequenceNo}</div>
              <div style={{ width: 170 }}>{o.name}<div className="small text-muted">{o.station}</div></div>
              <div className="progress flex-grow-1" style={{ height: 16 }}>
                <div className={`progress-bar ${o.bottleneck ? 'bg-danger' : o.status === 'COMPLETED' ? 'bg-success' : ''}`} style={{ width: `${o.progress}%` }}>{o.progress}%</div>
              </div>
              <div style={{ width: 90 }} className="small text-muted">{o.cycleTimeSec ? `${o.cycleTimeSec}s` : ''}</div>
              <div style={{ width: 110 }}>{o.bottleneck ? <span className="badge text-bg-warning">Bottleneck</span> : <StatusBadge value={o.status} />}</div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

/** Interactive BOM: availability signal per part (green = covered, amber = low, red = none) and lifecycle risk. */
export function BomItemsDrill({ bom }) {
  const { rows, loading, error } = useList('bom-items', { bomId: bom.id });
  if (loading) return <Loader />;
  if (error) return <ErrorState message={error} />;
  if (!rows.length) return <EmptyState title="This BOM has no items yet" hint="Add items from the BOM items tab." />;
  const signal = (i) => {
    const need = (i.qty || 1) * 100;                // signal threshold: enough stock for 100 builds
    return !i.availableQty ? ['danger', 'None'] : i.availableQty < need ? ['warning', 'Low'] : ['success', 'OK'];
  };
  return (
    <table className="table table-sm align-middle">
      <thead><tr><th>Part</th><th>Description</th><th>Qty</th><th>Available</th><th>Signal</th><th>Lifecycle</th></tr></thead>
      <tbody>{rows.map((i) => {
        const [tone, text] = signal(i);
        return (
          <tr key={i.id}><td>{i.partNumber}</td><td>{i.description}</td><td>{i.qty}</td><td>{fmtNum(i.availableQty)}</td>
            <td><span className={`badge text-bg-${tone}`}>{text}</span></td><td><StatusBadge value={i.lifecycle} /></td></tr>);
      })}</tbody>
    </table>
  );
}

export function ShipmentEventsDrill({ shipment }) {
  const { rows, loading, error } = useList('shipment-events', { shipmentId: shipment.id, sort: 'eventTime,asc' });
  return (
    <div>
      <div className="mb-2 small text-muted">Tracking {shipment.trackingNo || '-'} via {shipment.carrier || '-'} • ETA {fmtDate(shipment.eta)}</div>
      {shipment.exceptionNote && <div className="alert alert-danger py-2">{shipment.exceptionNote}</div>}
      {loading ? <Loader /> : error ? <ErrorState message={error} /> : rows.length === 0 ? <EmptyState title="No tracking events yet" /> : (
        <ul className="timeline list-unstyled mb-0">
          {rows.map((e) => <li key={e.id}><span className="dot" /><div className="fw-semibold">{e.eventName}</div><div className="small text-muted">{e.location} • {fmtDateTime(e.eventTime)}</div></li>)}
        </ul>
      )}
    </div>
  );
}

/** Upload / list / download / delete files attached to any record (photos for NCRs, RMAs ...). */
export function AttachmentsPanel({ ownerType, ownerId }) {
  const { user } = useAuth();
  const toast = useToast();
  const { rows, loading, reload } = useList('attachments', { ownerType, ownerId });
  const input = useRef();
  const [busy, setBusy] = useState(false);
  const mayWrite = canWrite(user, 'attachments');

  const upload = async (file) => {
    if (!file) return;
    const form = new FormData();
    form.append('file', file); form.append('ownerType', ownerType); form.append('ownerId', ownerId);
    setBusy(true);
    try { await post('/attachments/upload', form); toast.success('File attached'); reload(); } catch (e) { toast.error(errorMessage(e)); } finally { setBusy(false); input.current.value = ''; }
  };

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-2">
        <h6 className="mb-0"><PaperclipIcon className="me-1" />Attachments & photos</h6>
        {mayWrite && <>
          <input ref={input} type="file" hidden onChange={(e) => upload(e.target.files[0])} />
          <button className="btn btn-sm btn-outline-primary" disabled={busy} onClick={() => input.current.click()}>{busy ? 'Uploading...' : 'Add file'}</button></>}
      </div>
      {loading ? <Loader /> : rows.length === 0 ? <div className="text-muted small">No files attached.</div> : (
        <ul className="list-group">
          {rows.map((a) => (
            <li key={a.id} className="list-group-item d-flex justify-content-between align-items-center">
              <span>{a.fileName} <span className="text-muted small">({fmtBytes(a.sizeBytes)} • {a.uploadedBy})</span></span>
              <span>
                <button className="btn btn-sm btn-outline-secondary me-1" aria-label="Download" onClick={() => download(`/attachments/${a.id}/download`, null, a.fileName).catch((e) => toast.error(errorMessage(e)))}><DownloadIcon /></button>
                {canWrite(user, 'attachments', 'DELETE') && <button className="btn btn-sm btn-outline-danger" aria-label="Remove" onClick={() => del(`/attachments/${a.id}`).then(reload)}><Trash2Icon /></button>}
              </span>
            </li>))}
        </ul>
      )}
    </div>
  );
}

/** NCR: containment, root cause, 5-Why, fishbone, linked CAPAs and photo evidence. */
export function NcrDrill({ ncr }) {
  const capas = useList('capa', { ncrId: ncr.id });
  const whys = (ncr.fiveWhy || '').split(/\n|->/).map((s) => s.trim()).filter(Boolean);
  return (
    <div className="row g-4">
      <div className="col-md-6">
        <h6>Containment</h6><p className="text-muted">{ncr.containment || '-'}</p>
        <h6>Root cause</h6><p className="text-muted">{ncr.rootCause || '-'}</p>
        <h6>5-Why analysis</h6>
        {whys.length ? <ol className="mb-3">{whys.map((w, i) => <li key={i}>{w}</li>)}</ol> : <p className="text-muted">-</p>}
        <h6>Fishbone category</h6><p className="text-muted">{ncr.fishbone || '-'}</p>
      </div>
      <div className="col-md-6">
        <h6>Corrective / preventive actions</h6>
        {capas.loading ? <Loader /> : capas.rows.length === 0 ? <p className="text-muted">No CAPA linked yet.</p> : (
          <ul className="list-group mb-3">{capas.rows.map((c) => <li className="list-group-item" key={c.id}><div className="d-flex justify-content-between"><strong>{c.capaNumber}</strong><StatusBadge value={c.status} /></div>
            <div className="small">{c.actionPlan}</div><div className="small text-muted">{c.ownerName} • due {fmtDate(c.dueDate)} • effectiveness {c.effectivenessVerified ? 'verified' : 'not yet verified'}</div></li>)}</ul>)}
        <AttachmentsPanel ownerType="NCR" ownerId={ncr.id} />
      </div>
    </div>
  );
}

export function RmaDrill({ rma, flow }) {
  const idx = flow.indexOf(rma.status);
  return (
    <div>
      <h6>Progress</h6>
      <div className="d-flex flex-wrap gap-2 mb-3">
        {flow.map((s, i) => <span key={s} className={`badge ${i < idx ? 'text-bg-success' : i === idx ? 'text-bg-primary' : 'text-bg-light border text-muted'}`}>{s.replace(/_/g, ' ')}</span>)}
      </div>
      <div className="row mb-3">
        <div className="col-md-4"><div className="small text-muted">Return label</div>{rma.labelCode || 'Issued after approval'}</div>
        <div className="col-md-4"><div className="small text-muted">Inbound tracking</div>{rma.inboundTracking || '-'}</div>
        <div className="col-md-4"><div className="small text-muted">Outbound tracking</div>{rma.outboundTracking || '-'}</div>
      </div>
      <AttachmentsPanel ownerType="RMA" ownerId={rma.id} />
    </div>
  );
}

export function AuditDrill({ audit }) {
  const findings = useList('audit-findings', { auditId: audit.id });
  const items = (audit.checklist || '').split(/\n|\|/).map((s) => s.trim()).filter(Boolean);
  return (
    <div className="row g-4">
      <div className="col-md-5"><h6>Checklist</h6>{items.length ? <ul className="list-unstyled">{items.map((c, i) => <li key={i}>☐ {c}</li>)}</ul> : <p className="text-muted">No checklist.</p>}</div>
      <div className="col-md-7"><h6>Findings</h6>
        {findings.loading ? <Loader /> : findings.rows.length === 0 ? <p className="text-muted">No findings.</p> : (
          <ul className="list-group">{findings.rows.map((f) => <li key={f.id} className="list-group-item d-flex justify-content-between"><span>{f.description}</span><span className="text-nowrap ms-2"><StatusBadge value={f.severity} /> <StatusBadge value={f.status} /></span></li>)}</ul>)}
      </div>
    </div>
  );
}

/** Gantt-style planned vs actual milestones, with dependencies, critical-path flags and delay reasons. */
export function GanttChart({ projectId, compact }) {
  const { rows, loading, error } = useList('milestones', { projectId, sort: 'plannedStart,asc' });
  if (loading) return <Loader />;
  if (error) return <ErrorState message={error} />;
  if (!rows.length) return <EmptyState title="No milestones for this project" />;

  const day = (s) => new Date(s).getTime();
  const dates = rows.flatMap((m) => [m.plannedStart, m.plannedEnd, m.actualStart, m.actualEnd].filter(Boolean)).map(day);
  const today = Date.now();
  const min = Math.min(...dates, today), max = Math.max(...dates, today);
  const span = Math.max(max - min, 86400000);
  const pos = (t) => `${((t - min) / span) * 100}%`;
  const width = (a, b) => `${Math.max(((day(b) - day(a)) / span) * 100, 1)}%`;
  const names = Object.fromEntries(rows.map((m) => [m.id, m.name]));
  const color = { COMPLETED: '#39ff88', DELAYED: '#ff3b4a', IN_PROGRESS: '#1fbf6a', PLANNED: '#71717a' };

  return (
    <div className="gantt">
      <div className="d-flex gap-3 small text-muted mb-2">
        <span><span className="legend planned" /> Planned</span><span><span className="legend actual" /> Actual</span><span className="text-danger">▮ Critical path</span><span>| Today</span>
      </div>
      {rows.map((m) => (
        <div className="gantt-row" key={m.id}>
          <div className="gantt-label">
            <div className={m.critical ? 'fw-semibold text-danger' : 'fw-semibold'}>{m.name}</div>
            {!compact && <div className="small text-muted">{m.dependsOnId ? `after: ${names[m.dependsOnId] || '#' + m.dependsOnId}` : 'no dependency'}</div>}
            {m.delayReason && <div className="small text-danger">{m.delayReason}</div>}
          </div>
          <div className="gantt-track">
            <div className="today" style={{ left: pos(today) }} />
            {m.plannedStart && m.plannedEnd && <div className="bar planned" style={{ left: pos(day(m.plannedStart)), width: width(m.plannedStart, m.plannedEnd) }} title={`Planned ${m.plannedStart} → ${m.plannedEnd}`} />}
            {m.actualStart && <div className={`bar actual ${m.critical ? 'critical' : ''}`}
              style={{ left: pos(day(m.actualStart)), width: width(m.actualStart, m.actualEnd || new Date().toISOString().slice(0, 10)), background: color[m.status] }}
              title={`Actual ${m.actualStart} → ${m.actualEnd || 'ongoing'}`} />}
          </div>
          <div className="gantt-status"><StatusBadge value={m.status} /><div className="small text-muted">{m.progress}%</div></div>
        </div>
      ))}
      <div className="d-flex justify-content-between small text-muted mt-1 ps-1" style={{ marginLeft: 230, marginRight: 110 }}>
        <span>{new Date(min).toISOString().slice(0, 10)}</span><span>{new Date(max).toISOString().slice(0, 10)}</span>
      </div>
    </div>
  );
}

// small helper so other pages can show a project picker + gantt
export async function loadProjects() {
  return (await get('/projects', { size: 200, sort: 'name,asc' })).content;
}
