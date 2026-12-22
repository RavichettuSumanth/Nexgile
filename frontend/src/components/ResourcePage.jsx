import { useCallback, useEffect, useMemo, useState } from 'react';
import { Download as DownloadIcon, Pencil as PencilIcon, Eye as EyeIcon, Plus as PlusIcon, Save as SaveIcon, Trash2 as Trash2Icon, Bookmark as BookmarkIcon } from 'lucide-react';
import { del, download, errorMessage, get, post, put } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { useLookups } from '../hooks/useLookup';
import { canWrite } from '../utils/access';
import { camelToLabel, fmtDate, fmtDateTime, fmtMoney, fmtNum } from '../utils/format';
import DataTable from './DataTable';
import { Card, ConfirmDialog, EmptyState, ErrorState, HealthDot, Modal, StatusBadge } from './ui';

/**
 * ONE reusable CRUD page driven by a config object (see config/resources.js):
 * search, filters, sorting, pagination, create/edit modal with validation, delete confirmation,
 * detail view with optional drill-down, row actions, CSV export and saved views.
 */
export default function ResourcePage({ config, fixedFilters, embedded }) {
  const { user } = useAuth();
  const toast = useToast();
  const { path, title, columns, fields = [], filters = [], defaultSort = 'id,desc' } = config;

  const [rows, setRows] = useState([]);
  const [meta, setMeta] = useState({ totalElements: 0, totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [q, setQ] = useState('');
  const [debouncedQ, setDebouncedQ] = useState('');
  const [filterValues, setFilterValues] = useState({});
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [sort, setSort] = useState({ key: defaultSort.split(',')[0], dir: defaultSort.split(',')[1] || 'desc' });
  const [editing, setEditing] = useState(null);   // null | {} (new) | row
  const [viewing, setViewing] = useState(null);
  const [deleting, setDeleting] = useState(null);
  const [busy, setBusy] = useState(false);
  const [views, setViews] = useState([]);
  const [savingView, setSavingView] = useState(false);

  const lookupPaths = useMemo(() => [...new Set([...columns, ...fields, ...filters].map((x) => x.lookup).filter(Boolean))], [columns, fields, filters]);
  const lookups = useLookups(lookupPaths);

  const writable = !config.readOnly && canWrite(user, path);
  const flag = (v) => (typeof v === 'function' ? v(user) : v !== false);
  const deletable = writable && canWrite(user, path, 'DELETE') && flag(config.canDelete);
  const creatable = writable && flag(config.canCreate);
  const editable = writable && flag(config.canEdit);

  useEffect(() => { const t = setTimeout(() => { setDebouncedQ(q); setPage(0); }, 300); return () => clearTimeout(t); }, [q]);

  const params = useMemo(() => ({
    page, size, sort: `${sort.key},${sort.dir}`, q: debouncedQ || undefined, ...filterValues, ...fixedFilters,
  }), [page, size, sort, debouncedQ, filterValues, fixedFilters]);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await get(`/${path}`, params);
      setRows(res.content);
      setMeta({ totalElements: res.totalElements, totalPages: res.totalPages });
      setError(null);
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setLoading(false);
    }
  }, [path, params]);
  useEffect(() => { load(); }, [load]);

  const loadViews = useCallback(() => get('/saved-views', { scope: path }).then((v) => setViews(Array.isArray(v) ? v : [])).catch(() => {}), [path]);
  useEffect(() => { loadViews(); }, [loadViews]);

  const onSort = (key) => setSort((s) => (s.key === key ? { key, dir: s.dir === 'asc' ? 'desc' : 'asc' } : { key, dir: 'asc' }));

  const cell = (col) => (r) => {
    const v = r[col.key];
    if (col.render) return col.render(r, lookups);
    if (col.lookup) return lookups[col.lookup]?.labels[v] ?? (v ?? '-');
    switch (col.type) {
      case 'status': return <StatusBadge value={v} />;
      case 'health': return <HealthDot value={v} />;
      case 'date': return fmtDate(v);
      case 'datetime': return fmtDateTime(v);
      case 'bool': return v ? 'Yes' : 'No';
      case 'money': return fmtMoney(v);
      case 'num': return fmtNum(v);
      case 'progress': return (
        <div className="progress" style={{ minWidth: 90, height: 14 }}>
          <div className="progress-bar" style={{ width: `${v || 0}%` }}>{v || 0}%</div>
        </div>);
      default: return v === null || v === undefined || v === '' ? '-' : String(v);
    }
  };
  const tableColumns = columns.map((c) => ({ ...c, render: cell(c), sortable: c.sortable !== false && c.key !== '_computed' }));

  const exportCsv = async () => {
    try { await download('/reports/export', { resource: path, ...(debouncedQ ? { q: debouncedQ } : {}), ...filterValues, ...fixedFilters }, `${path}.csv`); }
    catch (e) { toast.error(errorMessage(e)); }
  };

  const applyView = (v) => {
    try {
      const f = JSON.parse(v.filtersJson || '{}');
      setQ(f.q || ''); const { q: _q, ...rest } = f; setFilterValues(rest); setPage(0);
    } catch { toast.error('That saved view is damaged'); }
  };
  const saveView = async (name) => {
    try {
      await post('/saved-views', { name, scopeName: path, filtersJson: JSON.stringify({ q, ...filterValues }) });
      toast.success('View saved'); setSavingView(false); loadViews();
    } catch (e) { toast.error(errorMessage(e)); }
  };

  const confirmDelete = async () => {
    setBusy(true);
    try { await del(`/${path}/${deleting.id}`); toast.success('Deleted'); setDeleting(null); load(); }
    catch (e) { toast.error(errorMessage(e)); setDeleting(null); }
    finally { setBusy(false); }
  };

  const ctx = { reload: load, toast, user, lookups };
  const actions = (config.rowActions || []).filter((a) => !a.when || a.when(user));

  return (
    <div>
      {!embedded && (
        <div className="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
          <div>
            <h5 className="mb-0">{title}</h5>
            {config.description && <div className="text-muted small">{config.description}</div>}
          </div>
        </div>
      )}
      <Card bodyClass="p-3">
        <div className="d-flex flex-wrap gap-2 mb-3 align-items-center">
          <input className="form-control" style={{ maxWidth: 260 }} placeholder={config.searchPlaceholder || `Search ${title.toLowerCase()}...`}
            value={q} onChange={(e) => setQ(e.target.value)} aria-label="Search" />
          {filters.map((f) => (
            <select key={f.name} className="form-select" style={{ maxWidth: 190 }} aria-label={f.label}
              value={filterValues[f.name] ?? ''} onChange={(e) => { setFilterValues((v) => ({ ...v, [f.name]: e.target.value || undefined })); setPage(0); }}>
              <option value="">{f.label}: all</option>
              {f.lookup
                ? (lookups[f.lookup]?.options || []).map((o) => <option key={o.id} value={o.id}>{o.label}</option>)
                : f.options.map((o) => <option key={o} value={o}>{camelToLabel(o).replace(/_/g, ' ')}</option>)}
            </select>
          ))}
          <div className="ms-auto d-flex gap-2">
            <div className="dropdown">
              <button className="btn btn-outline-secondary" data-bs-toggle="dropdown" title="Saved views" aria-label="Saved views"><BookmarkIcon /></button>
              <ul className="dropdown-menu dropdown-menu-end">
                {views.length === 0 && <li><span className="dropdown-item-text text-muted small">No saved views</span></li>}
                {views.map((v) => (
                  <li key={v.id} className="d-flex align-items-center">
                    <button className="dropdown-item" onClick={() => applyView(v)}>{v.name}</button>
                    <button className="btn btn-sm text-danger" aria-label={`Delete view ${v.name}`} onClick={() => del(`/saved-views/${v.id}`).then(loadViews)}><Trash2Icon /></button>
                  </li>
                ))}
                <li><hr className="dropdown-divider" /></li>
                <li><button className="dropdown-item" onClick={() => setSavingView(true)}><SaveIcon className="me-2" />Save current view</button></li>
              </ul>
            </div>
            <button className="btn btn-outline-secondary" onClick={exportCsv} title="Export CSV (opens in Excel)"><DownloadIcon className="me-1" />Export</button>
            {creatable && <button className="btn btn-primary" onClick={() => setEditing({})}><PlusIcon className="me-1" />New</button>}
          </div>
        </div>

        {error ? <ErrorState message={error} onRetry={load} /> : (
          <DataTable columns={tableColumns} rows={rows} loading={loading} sort={sort} onSort={onSort}
            page={page} totalPages={meta.totalPages} totalElements={meta.totalElements} onPage={setPage} size={size} onSize={(n) => { setSize(n); setPage(0); }}
            empty={<EmptyState title={`No ${title.toLowerCase()} found`} hint={q || Object.keys(filterValues).length ? 'Try clearing the search or filters.' : undefined}
              action={creatable && !q && <button className="btn btn-primary btn-sm" onClick={() => setEditing({})}>Create the first one</button>} />}
            renderActions={(r) => (
              <>
                {actions.filter((a) => !a.show || a.show(r, user)).map((a) => (
                  <button key={a.label} className={`btn btn-sm btn-outline-${a.tone || 'primary'} me-1`} onClick={() => a.run(r, ctx)}>{a.label}</button>
                ))}
                <button className="btn btn-sm btn-outline-secondary me-1" title="View" aria-label="View" onClick={() => setViewing(r)}><EyeIcon /></button>
                {editable && <button className="btn btn-sm btn-outline-primary me-1" title="Edit" aria-label="Edit" onClick={() => setEditing(r)}><PencilIcon /></button>}
                {deletable && <button className="btn btn-sm btn-outline-danger" title="Delete" aria-label="Delete" onClick={() => setDeleting(r)}><Trash2Icon /></button>}
              </>
            )} />
        )}
      </Card>

      {editing && (
        <FormModal config={config} initial={editing} lookups={lookups} user={user} fixed={fixedFilters}
          onClose={() => setEditing(null)} onSaved={() => { setEditing(null); toast.success('Saved'); load(); }} />
      )}
      {viewing && (
        <Modal title={`${config.singular || title} details`} onClose={() => setViewing(null)} size="xl">
          <dl className="row detail-grid">
            {Object.entries(viewing).filter(([k]) => !['storedName', 'createdAt', 'updatedAt'].includes(k) || k === 'createdAt').map(([k, v]) => {
              const field = fields.find((f) => f.name === k);
              const lk = field?.lookup && lookups[field.lookup]?.labels[v];
              return (
                <div className="col-md-6 mb-2" key={k}>
                  <dt className="small text-muted">{field?.label || camelToLabel(k)}</dt>
                  <dd className="mb-0" style={{ whiteSpace: 'pre-wrap' }}>{typeof v === 'boolean' ? (v ? 'Yes' : 'No') : lk ?? (v === null || v === '' ? '-' : String(v))}</dd>
                </div>
              );
            })}
          </dl>
          {config.drill && <div className="mt-3 border-top pt-3">{config.drill(viewing, ctx)}</div>}
        </Modal>
      )}
      {deleting && <ConfirmDialog title={`Delete ${config.singular || 'record'}`} danger confirmLabel="Delete" busy={busy}
        message="This cannot be undone. Records that are referenced by other data cannot be deleted." onCancel={() => setDeleting(null)} onConfirm={confirmDelete} />}
      {savingView && <SaveViewModal onClose={() => setSavingView(false)} onSave={saveView} />}
    </div>
  );
}

function SaveViewModal({ onClose, onSave }) {
  const [name, setName] = useState('');
  return (
    <Modal title="Save current view" size="md" onClose={onClose}
      footer={<><button className="btn btn-outline-secondary" onClick={onClose}>Cancel</button>
        <button className="btn btn-primary" disabled={!name.trim()} onClick={() => onSave(name.trim())}>Save</button></>}>
      <label className="form-label">View name</label>
      <input className="form-control" value={name} onChange={(e) => setName(e.target.value)} autoFocus />
      <div className="form-text">Saves the current search text and filters so you can reopen them from the bookmark menu.</div>
    </Modal>
  );
}

/** Create / edit form built from config.fields, with client-side checks and server error display. */
export function FormModal({ config, initial, lookups, user, fixed, onClose, onSaved }) {
  const isNew = !initial.id;
  const fields = (config.fields || []).filter((f) => !f.internalOnly || user.internal).filter((f) => !(f.createOnly && !isNew));
  const [values, setValues] = useState(() => {
    const v = {};
    fields.forEach((f) => {
      v[f.name] = isNew ? (initial[f.name] ?? fixed?.[f.name] ?? (typeof f.default === 'function' ? f.default(user) : f.default) ?? (f.type === 'checkbox' ? false : ''))
        : (initial[f.name] ?? (f.type === 'checkbox' ? false : ''));
    });
    return v;
  });
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState(null);

  const set = (name, val) => { setValues((v) => ({ ...v, [name]: val })); setErrors((e) => ({ ...e, [name]: undefined })); };

  const validate = () => {
    const e = {};
    fields.forEach((f) => {
      const v = values[f.name];
      if (f.required && (v === '' || v === null || v === undefined)) e[f.name] = 'Required';
      else if (f.type === 'number' && v !== '' && Number.isNaN(Number(v))) e[f.name] = 'Must be a number';
      else if (f.type === 'number' && f.min !== undefined && v !== '' && Number(v) < f.min) e[f.name] = `Must be at least ${f.min}`;
      else if (f.type === 'email' && v && !/^\S+@\S+\.\S+$/.test(v)) e[f.name] = 'Enter a valid email';
      else if (f.minLength && v && String(v).length < f.minLength) e[f.name] = `At least ${f.minLength} characters`;
    });
    setErrors(e);
    return Object.keys(e).length === 0;
  };

  const submit = async (ev) => {
    ev.preventDefault();
    if (!validate()) return;
    const body = {};
    fields.forEach((f) => {
      let v = values[f.name];
      if (v === '' || v === undefined) v = f.type === 'password' && !isNew ? undefined : null;
      else if (f.type === 'number' || (f.type === 'lookup' && v !== null)) v = Number(v);
      if (v !== undefined) body[f.name] = v;
    });
    setSaving(true); setFormError(null);
    try {
      if (config.save) await config.save(body, initial); // custom endpoint (e.g. users)
      else if (isNew) await post(`/${config.path}`, { ...fixed, ...body });
      else await put(`/${config.path}/${initial.id}`, body);
      onSaved();
    } catch (e) {
      const data = e?.response?.data?.data;
      if (data && typeof data === 'object') setErrors(data);
      setFormError(errorMessage(e));
    } finally { setSaving(false); }
  };

  return (
    <Modal title={`${isNew ? 'New' : 'Edit'} ${config.singular || config.title}`} onClose={onClose} size="lg"
      footer={<>
        <button type="button" className="btn btn-outline-secondary" onClick={onClose} disabled={saving}>Cancel</button>
        <button type="submit" form="resource-form" className="btn btn-primary" disabled={saving}>
          {saving && <span className="spinner-border spinner-border-sm me-2" />}Save
        </button></>}>
      {formError && <div className="alert alert-danger py-2">{formError}</div>}
      <form id="resource-form" onSubmit={submit} noValidate className="row g-3">
        {fields.map((f) => (
          <div key={f.name} className={f.type === 'textarea' ? 'col-12' : 'col-md-6'}>
            <label className="form-label" htmlFor={`f-${f.name}`}>{f.label}{f.required && <span className="text-danger"> *</span>}</label>
            <FieldInput field={f} value={values[f.name]} onChange={(v) => set(f.name, v)} lookups={lookups} invalid={!!errors[f.name]} />
            {errors[f.name] && <div className="invalid-feedback d-block">{errors[f.name]}</div>}
            {f.help && <div className="form-text">{f.help}</div>}
          </div>
        ))}
      </form>
    </Modal>
  );
}

function FieldInput({ field: f, value, onChange, lookups, invalid }) {
  const cls = `form-control ${invalid ? 'is-invalid' : ''}`;
  const id = `f-${f.name}`;
  switch (f.type) {
    case 'textarea': return <textarea id={id} className={cls} rows={3} value={value ?? ''} onChange={(e) => onChange(e.target.value)} />;
    case 'checkbox': return <div className="form-check form-switch"><input id={id} type="checkbox" className="form-check-input" checked={!!value} onChange={(e) => onChange(e.target.checked)} /></div>;
    case 'select': return (
      <select id={id} className={`form-select ${invalid ? 'is-invalid' : ''}`} value={value ?? ''} onChange={(e) => onChange(e.target.value)}>
        <option value="">{f.required ? 'Select...' : '- none -'}</option>
        {f.options.map((o) => <option key={o} value={o}>{o.replace(/_/g, ' ')}</option>)}
      </select>);
    case 'lookup': return (
      <select id={id} className={`form-select ${invalid ? 'is-invalid' : ''}`} value={value ?? ''} onChange={(e) => onChange(e.target.value)}>
        <option value="">{f.required ? 'Select...' : '- none -'}</option>
        {(lookups[f.lookup]?.options || []).map((o) => <option key={o.id} value={o.id}>{o.label}</option>)}
      </select>);
    case 'number': return <input id={id} type="number" step="any" className={cls} value={value ?? ''} onChange={(e) => onChange(e.target.value)} />;
    case 'date': return <input id={id} type="date" className={cls} value={value ?? ''} onChange={(e) => onChange(e.target.value)} />;
    case 'password': return <input id={id} type="password" autoComplete="new-password" className={cls} value={value ?? ''} onChange={(e) => onChange(e.target.value)} />;
    case 'email': return <input id={id} type="email" className={cls} value={value ?? ''} onChange={(e) => onChange(e.target.value)} />;
    default: return <input id={id} type="text" className={cls} value={value ?? ''} onChange={(e) => onChange(e.target.value)} />;
  }
}
