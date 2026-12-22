import { useEffect, useState } from 'react';
import { CartesianGrid, Line, LineChart, ReferenceLine, ResponsiveContainer, Scatter, ComposedChart, Tooltip, XAxis, YAxis } from 'recharts';
import useFetch from '../hooks/useFetch';
import { useAuth } from '../context/AuthContext';
import { get } from '../services/api';
import { Card, EmptyState, ErrorState, Loader, StatCard, StatusBadge } from '../components/ui';
import { Bars, Donut, Lines, Pareto } from '../components/Charts';
import { COLORS, fmtNum, titleCase } from '../utils/format';

const Tile = ({ label, value, tone = 'primary', hint }) => <div className="col-6 col-md-4 col-xl"><StatCard label={label} value={value} tone={tone} hint={hint} /></div>;

/** Production: site-wise dashboards. Customers get the summary; internal users also see line detail. */
export function ProductionOverview() {
  const { user } = useAuth();
  const [siteId, setSiteId] = useState('');
  const { data, loading, error, reload } = useFetch('/production/overview', siteId ? { siteId } : null, { refreshMs: 30000 });
  if (loading && !data) return <Loader />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const k = data.kpis;
  return (
    <div>
      <div className="d-flex flex-wrap gap-2 align-items-center mb-3">
        <select className="form-select" style={{ maxWidth: 260 }} value={siteId} onChange={(e) => setSiteId(e.target.value)} aria-label="Site">
          <option value="">All sites</option>
          {data.sites.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
        <span className="text-muted small">Auto-refreshes every 30 s • {user.internal ? 'Internal detailed view' : 'Customer summary view'}</span>
        <button className="btn btn-outline-secondary btn-sm ms-auto no-print" onClick={() => window.print()}>Print / save as PDF</button>
      </div>
      <div className="row g-3 mb-3">
        <Tile label="Output vs plan" value={`${k.outputVsPlanPct}%`} tone={k.outputVsPlanPct >= 95 ? 'success' : k.outputVsPlanPct >= 85 ? 'warning' : 'danger'} hint={`${fmtNum(k.actual)} of ${fmtNum(k.planned)} units`} />
        <Tile label="First-pass yield" value={`${k.yieldPct}%`} tone={k.yieldPct >= 97 ? 'success' : 'warning'} />
        <Tile label="Rework" value={`${k.reworkPct}%`} tone="warning" />
        <Tile label="WIP (latest day)" value={fmtNum(k.wip)} />
        <Tile label="Capacity utilisation" value={`${data.capacity.avgUtilization}%`} hint={`${fmtNum(data.capacity.totalPerShift)} units/shift`} />
      </div>

      {!siteId && (
        <div className="row g-3 mb-3">
          {data.sites.map((s) => (
            <div className="col-md-6 col-xl-4" key={s.id}>
              <div className="card h-100 clickable" style={{ cursor: 'pointer' }} onClick={() => setSiteId(String(s.id))}>
                <div className="card-body">
                  <div className="d-flex justify-content-between"><strong>{s.name}</strong><StatusBadge value={s.status} /></div>
                  <div className="text-muted small mb-2">{s.city}</div>
                  <div className="d-flex justify-content-between small"><span>Output {fmtNum(s.actual)} / {fmtNum(s.planned)}</span><span>Yield {s.yieldPct}%</span><span>Util {s.utilization}%</span></div>
                  <div className="progress mt-2" style={{ height: 6 }}><div className="progress-bar" style={{ width: `${s.planned ? Math.min(100, (s.actual / s.planned) * 100) : 0}%` }} /></div>
                </div>
              </div>
            </div>))}
        </div>
      )}

      <div className="row g-3 mb-3">
        <div className="col-lg-7"><Card title="Output vs plan by day"><Bars data={data.daily} xKey="date" series={[{ key: 'planned', label: 'Planned', color: '#52525b' }, { key: 'actual', label: 'Actual' }]} /></Card></div>
        <div className="col-lg-5"><Card title="Yield trend (%)"><Lines data={data.daily} xKey="date" domain={[90, 100]} series={[{ key: 'yieldPct', label: 'Yield %', color: COLORS.green }]} /></Card></div>
        <div className="col-lg-6"><Card title="Defect Pareto"><Pareto data={data.pareto} /></Card></div>
        <div className="col-lg-3"><Card title="Shift performance"><Bars data={data.byShift} series={[{ key: 'planned', color: '#52525b' }, { key: 'actual' }]} /></Card></div>
        <div className="col-lg-3"><Card title="Work orders"><Donut data={data.workOrderStatus} /></Card></div>
      </div>

      <div className="row g-3">
        <div className="col-lg-6">
          <Card title="AOI / X-ray / visual inspection">
            <table className="table table-sm mb-0"><thead><tr><th>Method</th><th className="text-end">Inspected</th><th className="text-end">Defects</th><th className="text-end">Defect rate</th></tr></thead>
              <tbody>{data.byMethod.map((m) => <tr key={m.name}><td>{m.name}</td><td className="text-end">{fmtNum(m.inspected)}</td><td className="text-end">{fmtNum(m.defects)}</td><td className="text-end">{m.defectRatePct}%</td></tr>)}</tbody></table>
          </Card>
        </div>
        <div className="col-lg-6">
          <Card title="Output by line">
            <table className="table table-sm mb-0"><thead><tr><th>Line</th><th className="text-end">Planned</th><th className="text-end">Actual</th><th className="text-end">Yield</th></tr></thead>
              <tbody>{data.byLine.map((m) => <tr key={m.name}><td>{m.name}</td><td className="text-end">{fmtNum(m.planned)}</td><td className="text-end">{fmtNum(m.actual)}</td><td className="text-end">{m.yieldPct}%</td></tr>)}</tbody></table>
          </Card>
        </div>
        {user.internal && (
          <div className="col-12"><Card title="Lines, constraints & changeovers (internal)">
            <div className="table-responsive"><table className="table table-sm align-middle mb-0"><thead><tr><th>Site</th><th>Line</th><th>Capacity/shift</th><th>Utilisation</th><th>Status</th><th>Last changeover</th><th>Constraint</th></tr></thead>
              <tbody>{data.lines.map((l) => <tr key={l.id}><td>{l.site}</td><td>{l.name}</td><td>{fmtNum(l.capacityPerShift)}</td>
                <td style={{ minWidth: 120 }}><div className="progress" style={{ height: 12 }}><div className={`progress-bar ${l.utilization > 90 ? 'bg-danger' : ''}`} style={{ width: `${l.utilization}%` }}>{l.utilization}%</div></div></td>
                <td><StatusBadge value={l.status} /></td><td>{l.changeoverMins} min</td><td>{l.constraint || '-'}</td></tr>)}</tbody></table></div>
          </Card></div>)}
        <div className="col-12"><Card title="Transfer status between facilities">
          {data.transfers.length === 0 ? <EmptyState title="No transfers" /> : (
            <table className="table table-sm mb-0"><thead><tr><th>Work order</th><th>From</th><th>To</th><th>Status</th><th>Note</th></tr></thead>
              <tbody>{data.transfers.map((t) => <tr key={t.id}><td>#{t.workOrderId}</td><td>{t.from}</td><td>{t.to}</td><td><StatusBadge value={t.status} /></td><td>{t.note}</td></tr>)}</tbody></table>)}
        </Card></div>
      </div>
    </div>
  );
}

export function QualityOverview() {
  const { data, loading, error, reload } = useFetch('/quality/overview');
  if (loading) return <Loader />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const k = data.kpis;
  return (
    <div>
      <div className="row g-3 mb-3">
        <Tile label="Open NCRs" value={k.openNcr} tone={k.openNcr ? 'warning' : 'success'} />
        <Tile label="Open CAPAs" value={k.openCapa} tone="warning" />
        <Tile label="Overdue CAPAs" value={k.overdueCapa} tone={k.overdueCapa ? 'danger' : 'success'} />
        <Tile label="Escaped defects" value={k.escapedDefects} tone={k.escapedDefects ? 'danger' : 'success'} />
        <Tile label="Open audit findings" value={k.openFindings} tone="warning" />
        <Tile label="Upcoming audits" value={k.upcomingAudits} />
      </div>
      <div className="row g-3">
        <div className="col-lg-4"><Card title="NCR by severity"><Donut data={data.ncrBySeverity} /></Card></div>
        <div className="col-lg-4"><Card title="NCR by status"><Donut data={data.ncrByStatus} /></Card></div>
        <div className="col-lg-4"><Card title="CAPA by status"><Donut data={data.capaByStatus} /></Card></div>
        <div className="col-12">
          <Card title="Certification expiry & renewal (next 180 days)">
            {data.expiringCertifications.length === 0 ? <EmptyState title="No certifications expiring soon" /> : (
              <table className="table table-sm align-middle mb-0"><thead><tr><th>Certification</th><th>Standard</th><th>Expires</th><th>Days left</th><th>Status</th></tr></thead>
                <tbody>{data.expiringCertifications.map((c) => (
                  <tr key={c.id}><td>{c.name}</td><td>{c.standard}</td><td>{c.expiryDate}</td>
                    <td className={c.daysLeft < 0 ? 'text-danger fw-bold' : c.daysLeft < 60 ? 'text-warning fw-bold' : ''}>{c.daysLeft < 0 ? `${-c.daysLeft} days overdue` : c.daysLeft}</td><td><StatusBadge value={c.status} /></td></tr>))}</tbody></table>)}
          </Card>
        </div>
      </div>
    </div>
  );
}

/** SPC: individuals control chart with UCL/LCL, spec limits, Cp/Cpk and out-of-control highlighting. */
export function SpcPanel() {
  const chars = useFetch('/quality/spc/characteristics');
  const [ch, setCh] = useState('');
  const [spc, setSpc] = useState(null);
  const [err, setErr] = useState(null);
  useEffect(() => { if (!ch && chars.data?.length) setCh(chars.data[0]); }, [chars.data, ch]);
  useEffect(() => { if (ch) get('/quality/spc', { characteristic: ch }).then((d) => { setSpc(d); setErr(null); }).catch((e) => setErr(e.message)); }, [ch]);

  if (chars.loading) return <Loader />;
  if (!chars.data?.length) return <EmptyState title="No SPC measurements yet" hint="Add measurements in the SPC measurements table (internal users)." />;
  const pts = spc?.points || [];
  const ok = (v) => (v == null ? '-' : v);
  return (
    <div>
      <div className="d-flex gap-2 mb-3">
        <select className="form-select" style={{ maxWidth: 360 }} value={ch} onChange={(e) => setCh(e.target.value)} aria-label="Characteristic">
          {chars.data.map((c) => <option key={c}>{c}</option>)}
        </select>
      </div>
      {err && <ErrorState message={err} />}
      {spc && pts.length > 0 && (
        <>
          <div className={`spc-alert mb-3 ${spc.outOfControlCount ? 'border-danger bg-danger-subtle' : 'border-success bg-success-subtle'}`}>{spc.alert}</div>
          <div className="row g-3 mb-3">
            <Tile label="Samples" value={spc.n} /><Tile label="Mean" value={spc.mean} /><Tile label="Sigma (within)" value={spc.sigma} />
            <Tile label="Cp" value={ok(spc.cp)} tone={spc.cp >= 1.33 ? 'success' : 'warning'} /><Tile label="Cpk" value={ok(spc.cpk)} tone={spc.cpk >= 1.33 ? 'success' : spc.cpk >= 1 ? 'warning' : 'danger'} />
            <Tile label="Out of control" value={spc.outOfControlCount} tone={spc.outOfControlCount ? 'danger' : 'success'} />
          </div>
          <Card title="Individuals control chart">
            <ResponsiveContainer width="100%" height={340}>
              <ComposedChart data={pts}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis dataKey="n" label={{ value: 'Sample', position: 'insideBottom', offset: -2 }} />
                <YAxis domain={[(min) => Math.floor(Math.min(min, spc.lcl, spc.lsl ?? min) * 100) / 100, (max) => Math.ceil(Math.max(max, spc.ucl, spc.usl ?? max) * 100) / 100]} />
                <Tooltip />
                <ReferenceLine y={spc.ucl} stroke={COLORS.red} strokeDasharray="6 3" label={{ value: `UCL ${spc.ucl}`, fill: COLORS.red, position: 'right', fontSize: 11 }} />
                <ReferenceLine y={spc.lcl} stroke={COLORS.red} strokeDasharray="6 3" label={{ value: `LCL ${spc.lcl}`, fill: COLORS.red, position: 'right', fontSize: 11 }} />
                <ReferenceLine y={spc.mean} stroke={COLORS.green} label={{ value: 'Mean', fill: COLORS.green, position: 'right', fontSize: 11 }} />
                {spc.usl != null && <ReferenceLine y={spc.usl} stroke={COLORS.yellow} label={{ value: `USL ${spc.usl}`, fill: '#fbbf24', position: 'right', fontSize: 11 }} />}
                {spc.lsl != null && <ReferenceLine y={spc.lsl} stroke={COLORS.yellow} label={{ value: `LSL ${spc.lsl}`, fill: '#fbbf24', position: 'right', fontSize: 11 }} />}
                <Line type="monotone" dataKey="value" stroke={COLORS.blue} strokeWidth={2}
                  dot={(p) => <circle key={p.index} cx={p.cx} cy={p.cy} r={p.payload.outOfControl ? 6 : 3} fill={p.payload.outOfControl ? COLORS.red : p.payload.outOfSpec ? COLORS.yellow : COLORS.blue} />} />
              </ComposedChart>
            </ResponsiveContainer>
            <div className="small text-muted">Individuals chart; control limits use mean ± 3σ with σ = average moving range / 1.128. Red dots are out of control, amber dots are outside specification.</div>
          </Card>
        </>
      )}
    </div>
  );
}

export function SupplyOverview() {
  const { data, loading, error, reload } = useFetch('/supply/overview');
  if (loading) return <Loader />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const k = data.kpis, s = data.stock;
  return (
    <div>
      <div className="row g-3 mb-3">
        <Tile label="Open POs" value={k.openPos} /><Tile label="Late POs" value={k.latePos} tone={k.latePos ? 'danger' : 'success'} /><Tile label="Avg lead time" value={`${k.avgLeadDays} d`} />
        <Tile label="Active shipments" value={k.activeShipments} /><Tile label="Shipment exceptions" value={k.shipmentExceptions} tone={k.shipmentExceptions ? 'danger' : 'success'} />
        <Tile label="Forecast accuracy" value={k.forecastAccuracyPct == null ? '-' : `${k.forecastAccuracyPct}%`} />
      </div>
      <div className="row g-3">
        <div className="col-lg-4"><Card title="Stock position"><Bars data={[{ name: 'Global', v: s.global }, { name: 'Allocated', v: s.allocated }, { name: 'Available', v: s.available }, { name: 'Consignment', v: s.consignment }]} series={[{ key: 'v', label: 'Units' }]} /></Card></div>
        <div className="col-lg-4"><Card title="PO status"><Donut data={data.poStatus} /></Card></div>
        <div className="col-lg-4"><Card title="Lead-time trend (avg days by order month)"><Lines data={data.leadTimeTrend} xKey="month" series={[{ key: 'avgDays', label: 'Avg lead days' }]} /></Card></div>
        <div className="col-lg-7">
          <Card title="Supplier scorecards">
            <table className="table table-sm align-middle mb-0"><thead><tr><th>Supplier</th><th>Rating</th><th>On-time</th><th>Quality</th><th>Lead (d)</th><th>Status</th></tr></thead>
              <tbody>{data.supplierScorecards.map((x) => <tr key={x.id}><td>{x.name}</td><td>{x.rating}</td>
                <td><div className="progress" style={{ height: 10, minWidth: 80 }}><div className={`progress-bar ${x.onTimePct < 80 ? 'bg-danger' : ''}`} style={{ width: `${x.onTimePct}%` }} /></div></td>
                <td>{x.qualityPct}%</td><td>{x.avgLeadDays}</td><td><StatusBadge value={x.status} /></td></tr>)}</tbody></table>
          </Card>
        </div>
        <div className="col-lg-5">
          <Card title="Parts below minimum stock">
            {data.belowMinimum.length === 0 ? <EmptyState title="All parts above minimum" /> : (
              <table className="table table-sm mb-0"><thead><tr><th>Part</th><th className="text-end">Available</th><th className="text-end">Min</th></tr></thead>
                <tbody>{data.belowMinimum.map((x) => <tr key={x.id}><td>{x.partNumber}</td><td className="text-end text-danger fw-semibold">{fmtNum(x.available)}</td><td className="text-end">{fmtNum(x.min)}</td></tr>)}</tbody></table>)}
          </Card>
        </div>
        <div className="col-12">
          <Card title="Forecast accuracy (periods with actuals)">
            <div className="table-responsive"><table className="table table-sm mb-0"><thead><tr><th>Part</th><th>Period</th><th className="text-end">Forecast</th><th className="text-end">MRP</th><th className="text-end">Committed</th><th className="text-end">Actual</th><th className="text-end">Accuracy</th></tr></thead>
              <tbody>{data.forecastAccuracy.map((f, i) => <tr key={i}><td>{f.partNumber}</td><td>{f.period}</td><td className="text-end">{fmtNum(f.forecast)}</td><td className="text-end">{fmtNum(f.mrp)}</td><td className="text-end">{fmtNum(f.committed)}</td><td className="text-end">{fmtNum(f.actual)}</td><td className={`text-end ${f.accuracyPct < 90 ? 'text-warning fw-semibold' : ''}`}>{f.accuracyPct}%</td></tr>)}</tbody></table></div>
          </Card>
        </div>
      </div>
    </div>
  );
}

export function AfterSalesOverview() {
  const { data, loading, error, reload } = useFetch('/aftersales/overview');
  if (loading) return <Loader />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const k = data.kpis;
  return (
    <div>
      <div className="row g-3 mb-3">
        <Tile label="Open RMAs" value={k.openRma} tone="warning" /><Tile label="Avg turnaround" value={`${k.avgTurnaroundDays} d`} /><Tile label="Warranty claims" value={k.warrantyClaims} />
        <Tile label="Claimed amount" value={fmtNum(k.claimedAmount)} /><Tile label="Low-stock spares" value={k.lowStockSpares} tone={k.lowStockSpares ? 'danger' : 'success'} /><Tile label="Active EOL notices" value={k.activeEolNotices} />
      </div>
      <div className="row g-3">
        <div className="col-lg-4"><Card title="RMA pipeline"><Donut data={data.rmaByStatus} colorByName={false} /></Card></div>
        <div className="col-lg-4"><Card title="RMA reasons"><Bars horizontal data={data.rmaByReason.map((x) => ({ ...x, name: titleCase(x.name) }))} series={[{ key: 'value', label: 'RMAs' }]} /></Card></div>
        <div className="col-lg-4"><Card title="Warranty failure modes"><Bars horizontal data={data.failureModes} series={[{ key: 'value', label: 'Claims', color: COLORS.red }]} /></Card></div>
      </div>
    </div>
  );
}
