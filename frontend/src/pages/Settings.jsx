import { useRef, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import useFetch from '../hooks/useFetch';
import { API_URL, errorMessage, post } from '../services/api';
import { Card, ErrorState, Loader, PageHeader, StatusBadge } from '../components/ui';

/** Profile, the modules this role can open, and the integration-ready systems (honestly marked as demo adapters). */
export default function Settings() {
  const { user, auth } = useAuth();
  const toast = useToast();
  const integrations = useFetch('/integrations');
  const fileRef = useRef();
  const [target, setTarget] = useState(null);   // {system, resource}
  const [result, setResult] = useState(null);

  const doImport = async (file) => {
    if (!file || !target) return;
    const form = new FormData();
    form.append('file', file); form.append('system', target.system); form.append('resource', target.resource);
    try { const r = await post('/integrations/import', form); setResult({ ...target, ...r }); toast.success(`Imported ${r.created} row(s)`); }
    catch (e) { toast.error(errorMessage(e)); } finally { fileRef.current.value = ''; }
  };

  return (
    <div>
      <PageHeader title="Settings" subtitle="Your profile, access and data integrations" />
      <div className="row g-3">
        <div className="col-lg-5">
          <Card title="Profile">
            <dl className="row mb-0">
              {[['Name', user.fullName], ['Username', user.username], ['Email', user.email], ['Role', user.roleName], ['User type', user.internal ? 'Internal staff' : 'Customer-side'], ['Customer account', user.customerName || 'All customers (internal)']]
                .map(([k, v]) => <div className="row mb-1" key={k}><dt className="col-5 text-muted fw-normal">{k}</dt><dd className="col-7 mb-0">{v}</dd></div>)}
            </dl>
            <hr />
            <div className="small text-muted mb-1">Modules you can open</div>
            <div className="d-flex flex-wrap gap-1">{auth.modules.map((m) => <span key={m} className="badge text-bg-light border">{m}</span>)}</div>
            <hr />
            <div className="small text-muted">API: <code>{API_URL}</code></div>
          </Card>
        </div>
        <div className="col-lg-7">
          <Card title="Integrations (ERP, MES, PLM, QMS, WMS)">
            <div className="alert alert-warning py-2 small">These are <strong>demo adapters</strong> - there is no live connection to any ERP, MES, PLM, QMS or WMS. Data comes from the sample database; you can import CSV files
              to simulate a feed. The Java interfaces in <code>backend/.../integration</code> are where real connectors plug in.</div>
            {integrations.loading ? <Loader /> : integrations.error ? <ErrorState message={integrations.error} onRetry={integrations.reload} /> : (
              <div className="list-group">
                {integrations.data.map((g) => (
                  <div className="list-group-item" key={g.system}>
                    <div className="d-flex justify-content-between"><strong>{g.system}</strong><span><StatusBadge value={g.connected ? 'ACTIVE' : 'PENDING'} /> <span className="badge text-bg-secondary">{g.mode}</span></span></div>
                    <div className="small text-muted mb-2">{g.description}</div>
                    {user.internal && <div className="d-flex flex-wrap gap-1">{g.resources.map((r) => (
                      <button key={r} className="btn btn-sm btn-outline-secondary" onClick={() => { setTarget({ system: g.system, resource: r }); fileRef.current.click(); }}>Import CSV: {r}</button>))}</div>}
                  </div>))}
              </div>)}
            <input ref={fileRef} type="file" accept=".csv" hidden onChange={(e) => doImport(e.target.files[0])} />
            {result && <div className="alert alert-info mt-3 py-2 small">Import into <strong>{result.resource}</strong>: {result.created} created, {result.failed} failed.{result.errors?.length > 0 && <ul className="mb-0">{result.errors.map((e, i) => <li key={i}>{e}</li>)}</ul>}</div>}
            <div className="form-text mt-2">CSV header = field names (e.g. <code>name,code,country</code> for suppliers). Exporting any table is available from the Export button on its page.</div>
          </Card>
        </div>
      </div>
    </div>
  );
}
