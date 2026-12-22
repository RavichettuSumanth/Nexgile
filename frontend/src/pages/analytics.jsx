import { useEffect, useState } from 'react';
import { Copy as CopyIcon, Download as DownloadIcon, Play as PlayIcon, Save as SaveIcon, Share2 as Share2Icon, Trash2 as Trash2Icon } from 'lucide-react';
import useFetch from '../hooks/useFetch';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { del, download, errorMessage, get, post, put } from '../services/api';
import { Card, EmptyState, ErrorState, Loader, StatCard, StatusBadge } from '../components/ui';
import { Bars, Donut, Lines } from '../components/Charts';
import { COLORS, camelToLabel, fmtNum } from '../utils/format';

const WIDGETS = [['health', 'Portfolio health'], ['progress', 'Planned vs actual progress'], ['yield', 'Yield trend'], ['ncr', 'NCR trend'], ['capacity', 'Capacity utilisation'], ['service', 'Service KPIs']];

/** Executive / customer dashboard with widgets the user can switch on and off (saved per user). */
export function ExecutiveTab() {
  const toast = useToast();
  const { data, loading, error, reload } = useFetch('/analytics/executive');
  const saved = useFetch('/saved-views', { scope: 'DASHBOARD' });
  const [hidden, setHidden] = useState([]);
  const [showCfg, setShowCfg] = useState(false);
  const rec = saved.data?.[0];
  useEffect(() => { if (rec) try { setHidden(JSON.parse(rec.filtersJson).hidden || []); } catch { /* ignore */ } }, [rec]);

  const toggle = async (key) => {
    const next = hidden.includes(key) ? hidden.filter((k) => k !== key) : [...hidden, key];
    setHidden(next);
    try {
      const body = { name: 'widgets', scopeName: 'DASHBOARD', filtersJson: JSON.stringify({ hidden: next }) };
      if (rec) await put(`/saved-views/${rec.id}`, body); else await post('/saved-views', body);
      saved.reload();
    } catch (e) { toast.error(errorMessage(e)); }
  };

  if (loading) return <Loader />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const on = (k) => !hidden.includes(k);
  const s = data.service || {};
  return (
    <div>
      <div className="d-flex justify-content-between mb-3 no-print">
        <button className="btn btn-outline-secondary btn-sm" onClick={() => setShowCfg(!showCfg)}>Configure widgets</button>
        <button className="btn btn-outline-secondary btn-sm" onClick={() => window.print()}>Print / save as PDF</button>
      </div>
      {showCfg && <div className="card card-body mb-3 no-print"><div className="d-flex flex-wrap gap-3">{WIDGETS.map(([k, l]) => (
        <div className="form-check form-switch" key={k}><input className="form-check-input" id={`w-${k}`} type="checkbox" checked={on(k)} onChange={() => toggle(k)} /><label className="form-check-label" htmlFor={`w-${k}`}>{l}</label></div>))}</div></div>}
      <div className="row g-3 mb-3">
        <div className="col-6 col-md-3"><StatCard label="On-time delivery" value={`${data.onTimeDeliveryPct}%`} tone={data.onTimeDeliveryPct >= 90 ? 'success' : 'warning'} /></div>
        <div className="col-6 col-md-3"><StatCard label="Supplier on-time" value={`${data.supplierOnTimePct}%`} tone={data.supplierOnTimePct >= 90 ? 'success' : 'warning'} /></div>
        <div className="col-6 col-md-3"><StatCard label="Open RMAs" value={s.openRma} tone="warning" /></div>
        <div className="col-6 col-md-3"><StatCard label="RMA turnaround" value={`${s.avgTurnaroundDays} d`} /></div>
      </div>
      <div className="row g-3">
        {on('health') && <div className="col-lg-4"><Card title="Portfolio health"><Donut data={data.portfolioHealth} /></Card></div>}
        {on('progress') && <div className="col-lg-8"><Card title="Planned vs actual progress by project"><Bars data={data.programProgress} series={[{ key: 'planned', label: 'Planned %', color: '#52525b' }, { key: 'actual', label: 'Actual %' }]} /></Card></div>}
        {on('yield') && <div className="col-lg-6"><Card title="Quality trend - yield %"><Lines data={data.yieldTrend} xKey="date" domain={[90, 100]} series={[{ key: 'yieldPct', label: 'Yield %', color: COLORS.green }]} /></Card></div>}
        {on('ncr') && <div className="col-lg-3"><Card title="NCRs raised per month"><Bars data={data.ncrTrend} xKey="month" series={[{ key: 'count', label: 'NCRs', color: COLORS.red }]} /></Card></div>}
        {on('capacity') && <div className="col-lg-3"><Card title="Capacity utilisation by site"><Bars horizontal data={data.capacityUtilization} series={[{ key: 'value', label: 'Utilisation %' }]} /></Card></div>}
        {on('service') && <div className="col-12"><Card title="Service KPIs">
          <div className="row text-center">{[['Open RMAs', s.openRma], ['Avg turnaround (days)', s.avgTurnaroundDays], ['Warranty claims', s.warrantyClaims], ['Active EOL notices', s.activeEolNotices], ['Low-stock spares', s.lowStockSpares]].map(([l, v]) => <div className="col" key={l}><div className="fs-4 fw-bold">{v}</div><div className="small text-muted">{l}</div></div>)}</div></Card></div>}
      </div>
    </div>
  );
}

/** Predictive insights: transparent rules (not machine learning) over the live data. */
export function InsightsTab() {
  const { user } = useAuth();
  const toast = useToast();
  const { data, loading, error, reload } = useFetch('/analytics/insights');
  const scan = async () => { try { const r = await post('/notifications/scan'); toast.success(`Risk scan done (${r.alertsChecked} alerts raised or refreshed)`); } catch (e) { toast.error(errorMessage(e)); } };
  if (loading) return <Loader />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const tone = { HIGH: 'danger', MEDIUM: 'warning', LOW: 'secondary' };
  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <div className="text-muted">Rule-based risk flags: delivery risk, quality risk, supply disruption and trends. {data.length} active.</div>
        {user.internal && <button className="btn btn-outline-primary btn-sm" onClick={scan}>Run risk scan &amp; notify</button>}
      </div>
      {data.length === 0 ? <EmptyState title="No risks detected" /> : (
        <div className="list-group">
          {data.map((i, n) => (
            <div key={n} className="list-group-item d-flex justify-content-between align-items-start">
              <div><span className={`badge text-bg-${tone[i.severity]} me-2`}>{i.severity}</span><span className="badge text-bg-light border me-2">{i.type}</span><strong>{i.title}</strong><div className="small text-muted mt-1">{i.detail}</div></div>
            </div>))}
        </div>)}
    </div>
  );
}

/** Self-service reporting: pick data, filter, preview, export CSV/Excel, print to PDF, save, schedule and share. */
export function ReportsTab() {
  const toast = useToast();
  const resources = useFetch('/reports/resources');
  const saved = useFetch('/reports/saved');
  const [resource, setResource] = useState('ncr');
  const [q, setQ] = useState('');
  const [status, setStatus] = useState('');
  const [rows, setRows] = useState(null);
  const [busy, setBusy] = useState(false);
  const [name, setName] = useState('');
  const [shown, setShown] = useState(null);

  const filters = () => ({ ...(q ? { q } : {}), ...(status ? { status } : {}) });
  const preview = async () => {
    setBusy(true);
    try { setRows(await get('/reports/data', { resource, ...filters() })); } catch (e) { toast.error(errorMessage(e)); } finally { setBusy(false); }
  };
  const exportCsv = () => download('/reports/export', { resource, ...filters() }, `${resource}.csv`).catch((e) => toast.error(errorMessage(e)));
  const save = async () => {
    try { await post('/reports/saved', { name, resource, filtersJson: JSON.stringify(filters()), scheduleType: 'NONE' }); toast.success('Report saved'); setName(''); saved.reload(); } catch (e) { toast.error(errorMessage(e)); }
  };
  const run = async (r) => { try { setShown({ name: r.name, rows: await get(`/reports/saved/${r.id}/run`) }); } catch (e) { toast.error(errorMessage(e)); } };
  const share = async (r) => {
    try {
      const { token } = await post(`/reports/saved/${r.id}/share`);
      const link = `${window.location.origin}/shared/${token}`;
      await navigator.clipboard?.writeText(link).catch(() => {});
      toast.success(`Share link copied: ${link}`); saved.reload();
    } catch (e) { toast.error(errorMessage(e)); }
  };
  const schedule = async (r, type) => { try { await put(`/reports/saved/${r.id}/schedule?type=${type}`); toast.success('Schedule updated'); saved.reload(); } catch (e) { toast.error(errorMessage(e)); } };

  const table = (list) => {
    if (!list) return null;
    if (!list.length) return <EmptyState title="No rows match" />;
    const cols = Object.keys(list[0]).filter((c) => !['createdAt', 'updatedAt'].includes(c)).slice(0, 10);
    return (
      <div className="table-responsive" style={{ maxHeight: 360 }}>
        <table className="table table-sm table-striped"><thead className="table-light"><tr>{cols.map((c) => <th key={c}>{camelToLabel(c)}</th>)}</tr></thead>
          <tbody>{list.slice(0, 200).map((r, i) => <tr key={i}>{cols.map((c) => <td key={c}>{r[c] === null ? '' : String(r[c])}</td>)}</tr>)}</tbody></table>
        <div className="small text-muted">Showing up to 200 of {list.length} rows - export for the full set.</div>
      </div>);
  };

  return (
    <div className="row g-3">
      <div className="col-lg-7">
        <Card title="Report builder">
          <div className="row g-2 mb-3">
            <div className="col-md-4"><label className="form-label small">Data</label>
              <select className="form-select" value={resource} onChange={(e) => { setResource(e.target.value); setRows(null); }}>{(resources.data || []).map((r) => <option key={r}>{r}</option>)}</select></div>
            <div className="col-md-4"><label className="form-label small">Search text</label><input className="form-control" value={q} onChange={(e) => setQ(e.target.value)} /></div>
            <div className="col-md-4"><label className="form-label small">Status filter</label><input className="form-control" placeholder="e.g. OPEN or OPEN,IN_PROGRESS" value={status} onChange={(e) => setStatus(e.target.value)} /></div>
          </div>
          <div className="d-flex flex-wrap gap-2 mb-3">
            <button className="btn btn-primary" onClick={preview} disabled={busy}>{busy ? 'Loading...' : 'Preview'}</button>
            <button className="btn btn-outline-secondary" onClick={exportCsv}><DownloadIcon className="me-1" />CSV / Excel</button>
            <button className="btn btn-outline-secondary" onClick={() => window.print()}>Print / PDF</button>
            <div className="input-group ms-auto" style={{ maxWidth: 300 }}>
              <input className="form-control" placeholder="Name to save this report" value={name} onChange={(e) => setName(e.target.value)} />
              <button className="btn btn-outline-primary" disabled={!name.trim()} onClick={save}><SaveIcon /></button>
            </div>
          </div>
          {table(rows)}
        </Card>
      </div>
      <div className="col-lg-5">
        <Card title="Saved reports">
          {saved.loading ? <Loader /> : (saved.data || []).length === 0 ? <EmptyState title="No saved reports" hint="Build a report and save it to reuse, schedule or share it." /> : (
            <ul className="list-group list-group-flush">
              {saved.data.map((r) => (
                <li key={r.id} className="list-group-item px-0">
                  <div className="d-flex justify-content-between"><strong>{r.name}</strong><span className="text-muted small">{r.resource}</span></div>
                  <div className="d-flex flex-wrap gap-1 align-items-center mt-1">
                    <button className="btn btn-sm btn-outline-primary" onClick={() => run(r)}><PlayIcon /> Run</button>
                    <button className="btn btn-sm btn-outline-secondary" onClick={() => share(r)}><Share2Icon /> Share link</button>
                    {r.shareToken && <button className="btn btn-sm btn-outline-secondary" title="Copy link" onClick={() => navigator.clipboard?.writeText(`${window.location.origin}/shared/${r.shareToken}`).then(() => toast.success('Link copied'))}><CopyIcon /></button>}
                    <select className="form-select form-select-sm" style={{ width: 'auto' }} value={r.scheduleType} onChange={(e) => schedule(r, e.target.value)} aria-label="Scheduled export">
                      <option value="NONE">No schedule</option><option value="DAILY">Daily export</option><option value="WEEKLY">Weekly export (Mon)</option></select>
                    <button className="btn btn-sm text-danger" aria-label="Delete report" onClick={async () => { await del(`/reports/saved/${r.id}`); saved.reload(); }}><Trash2Icon /></button>
                  </div>
                </li>))}
            </ul>)}
          <div className="form-text mt-2">Scheduled exports are written as CSV files to the server's <code>exports/</code> folder at 02:00.</div>
        </Card>
      </div>
      {shown && <div className="col-12"><Card title={`Result: ${shown.name}`} actions={<button className="btn btn-sm btn-outline-secondary" onClick={() => setShown(null)}>Close</button>}>{table(shown.rows)}</Card></div>}
    </div>
  );
}

/** Public, read-only page behind a shared report link (no login). */
export function SharedReportTable({ data }) {
  const cols = data.rows.length ? Object.keys(data.rows[0]).filter((c) => !['createdAt', 'updatedAt'].includes(c)).slice(0, 12) : [];
  return (
    <div className="table-responsive">
      <table className="table table-sm table-striped"><thead className="table-light"><tr>{cols.map((c) => <th key={c}>{camelToLabel(c)}</th>)}</tr></thead>
        <tbody>{data.rows.map((r, i) => <tr key={i}>{cols.map((c) => <td key={c}>{c.toLowerCase().includes('status') && r[c] ? <StatusBadge value={r[c]} /> : r[c] === null ? '' : String(r[c])}</td>)}</tr>)}</tbody></table>
      <div className="text-muted small">{fmtNum(data.rows.length)} rows</div>
    </div>
  );
}
