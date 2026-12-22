import { useMemo, useRef, useState } from 'react';
import { Download as DownloadIcon, Package as PackageIcon, Plus as PlusIcon, Send as SendIcon, Upload as UploadIcon } from 'lucide-react';
import { download, errorMessage, get, post } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import useFetch from '../hooks/useFetch';
import useLookup from '../hooks/useLookup';
import { canWrite } from '../utils/access';
import { fmtBytes, fmtDateTime } from '../utils/format';
import ResourcePage, { FormModal } from '../components/ResourcePage';
import { Card, EmptyState, ErrorState, Loader, Modal, StatusBadge } from '../components/ui';
import { R } from '../config/resources';

const CATEGORIES = ['DRAWING', 'SPEC', 'SCHEMATIC', 'GERBER', 'CAD', 'BOM', 'TEST_PLAN', 'TEST_RESULT', 'FAI', 'PPAP', 'PHOTO', 'VIDEO', 'SIGN_OFF', 'CERTIFICATE', 'PROCEDURE', 'AUDIT_REPORT', 'TRAINING', 'OTHER'];
const VIEWERS = { CAD: '3D CAD viewer', GERBER: 'Gerber viewer', SCHEMATIC: 'Schematic viewer' };

/** Document library: upload, versions, approvals, baselines, viewers (integration points) and bulk bundles. */
export function DocumentsTab() {
  const { user } = useAuth();
  const toast = useToast();
  const [upload, setUpload] = useState(false);
  const [versionOf, setVersionOf] = useState(null);
  const [historyOf, setHistoryOf] = useState(null);
  const [viewer, setViewer] = useState(null);
  const [bundle, setBundle] = useState(false);
  const [refresh, setRefresh] = useState(0);
  const mayWrite = canWrite(user, 'documents');

  const config = useMemo(() => ({
    path: 'documents', title: 'Documents', singular: 'document', canCreate: false, canDelete: (u) => u.internal, canEdit: (u) => u.internal,
    description: 'Versioned documents with approvals and baselines',
    columns: [
      { key: 'title', label: 'Title' }, { key: 'category', label: 'Category', type: 'status' }, { key: 'version', label: 'Version' },
      { key: 'projectId', label: 'Project', lookup: 'projects', sortable: false }, { key: 'status', label: 'Status', type: 'status' },
      { key: 'baseline', label: 'Baseline', type: 'bool' }, { key: 'uploadedBy', label: 'Uploaded by' }, { key: 'sizeBytes', label: 'Size', render: (r) => fmtBytes(r.sizeBytes) }],
    fields: [{ name: 'title', label: 'Title', type: 'text', required: true }, { name: 'category', label: 'Category', type: 'select', options: CATEGORIES, required: true },
      { name: 'projectId', label: 'Project', type: 'lookup', lookup: 'projects' }, { name: 'status', label: 'Status', type: 'select', options: ['DRAFT', 'IN_REVIEW', 'APPROVED', 'REJECTED', 'BASELINE'] },
      { name: 'viewerType', label: 'Viewer', type: 'select', options: ['NONE', 'CAD', 'GERBER', 'SCHEMATIC'] }],
    filters: [{ name: 'category', label: 'Category', options: CATEGORIES }, { name: 'status', label: 'Status', options: ['DRAFT', 'IN_REVIEW', 'APPROVED', 'REJECTED', 'BASELINE'] }, { name: 'projectId', label: 'Project', lookup: 'projects' }],
    rowActions: [
      { label: 'Download', run: (r, c) => download(`/documents/${r.id}/download`, null, r.fileName || 'document').catch((e) => c.toast.error(errorMessage(e))) },
      { label: 'Viewer', show: (r) => VIEWERS[r.viewerType], run: (r) => setViewer(r) },
      { label: 'History', tone: 'secondary', run: (r) => setHistoryOf(r) },
      { label: 'New version', show: (r) => mayWrite && !r.baseline, run: (r) => setVersionOf(r) },
      { label: 'Request approval', show: (r) => mayWrite && r.status !== 'IN_REVIEW' && r.status !== 'APPROVED' && r.status !== 'BASELINE',
        run: async (r, c) => { try { await post(`/documents/${r.id}/request-approval`); c.toast.success('Approval requested'); c.reload(); } catch (e) { c.toast.error(errorMessage(e)); } } },
      { label: 'Baseline', tone: 'success', show: (r, u) => u.internal && r.status === 'APPROVED',
        run: async (r, c) => { try { await post(`/documents/${r.id}/baseline`); c.toast.success('Document baselined'); c.reload(); } catch (e) { c.toast.error(errorMessage(e)); } } },
    ],
  }), [mayWrite]);

  const getBundle = async (scope, projectId) => {
    try { await download('/documents/bundle', { scope, projectId: projectId || undefined }, `${scope}.zip`); toast.success('Bundle downloaded'); setBundle(false); }
    catch (e) { toast.error(errorMessage(e)); }
  };

  return (
    <div>
      <div className="d-flex flex-wrap gap-2 mb-3">
        {mayWrite && <button className="btn btn-primary" onClick={() => setUpload(true)}><UploadIcon className="me-1" />Upload document</button>}
        <button className="btn btn-outline-primary" onClick={() => setBundle(true)}><PackageIcon className="me-1" />Download bundle</button>
      </div>
      <ResourcePage key={refresh} config={config} embedded />
      {upload && <UploadModal onClose={() => setUpload(false)} onDone={() => { setUpload(false); setRefresh((x) => x + 1); }} />}
      {versionOf && <NewVersionModal doc={versionOf} onClose={() => setVersionOf(null)} onDone={() => { setVersionOf(null); setRefresh((x) => x + 1); }} />}
      {historyOf && <HistoryModal doc={historyOf} onClose={() => setHistoryOf(null)} />}
      {bundle && <BundleModal onClose={() => setBundle(false)} onGet={getBundle} />}
      {viewer && (
        <Modal title={`${VIEWERS[viewer.viewerType]} - ${viewer.title}`} onClose={() => setViewer(null)} size="lg"
          footer={<button className="btn btn-primary" onClick={() => download(`/documents/${viewer.id}/download`, null, viewer.fileName)}><DownloadIcon className="me-1" />Download file</button>}>
          <div className="alert alert-info mb-0">
            <strong>Integration point.</strong> An embedded {VIEWERS[viewer.viewerType].toLowerCase()} is not bundled with this demo. A real viewer service (e.g. a
            WebGL STEP/Gerber viewer) would be mounted here and receive the file through <code>/api/documents/{viewer.id}/download</code>. For now, download the file and open it in your engineering tool.
          </div>
        </Modal>)}
    </div>
  );
}

function UploadModal({ onClose, onDone }) {
  const { user } = useAuth();
  const toast = useToast();
  const projects = useLookup('projects');
  const customers = useLookup(user.internal ? 'customers' : null);
  const [f, setF] = useState({ title: '', category: 'SPEC', projectId: '', customerId: '', viewerType: 'NONE' });
  const [file, setFile] = useState(null);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState({});
  const submit = async (e) => {
    e.preventDefault();
    const er = {};
    if (!f.title.trim()) er.title = 'Required';
    if (!file) er.file = 'Choose a file';
    setErr(er);
    if (Object.keys(er).length) return;
    const form = new FormData();
    form.append('file', file); form.append('title', f.title); form.append('category', f.category); form.append('viewerType', f.viewerType);
    if (f.projectId) form.append('projectId', f.projectId);
    if (f.customerId) form.append('customerId', f.customerId);
    setBusy(true);
    try { await post('/documents/upload', form); toast.success('Document uploaded'); onDone(); } catch (x) { toast.error(errorMessage(x)); } finally { setBusy(false); }
  };
  return (
    <Modal title="Upload document" onClose={onClose} size="md" footer={<><button className="btn btn-outline-secondary" onClick={onClose}>Cancel</button><button className="btn btn-primary" form="upload-form" disabled={busy}>{busy ? 'Uploading...' : 'Upload'}</button></>}>
      <form id="upload-form" onSubmit={submit} noValidate>
        <div className="mb-3"><label className="form-label">Title *</label><input className={`form-control ${err.title ? 'is-invalid' : ''}`} value={f.title} onChange={(e) => setF({ ...f, title: e.target.value })} /><div className="invalid-feedback">{err.title}</div></div>
        <div className="row g-3 mb-3">
          <div className="col-6"><label className="form-label">Category</label><select className="form-select" value={f.category} onChange={(e) => setF({ ...f, category: e.target.value })}>{CATEGORIES.map((c) => <option key={c}>{c}</option>)}</select></div>
          <div className="col-6"><label className="form-label">Viewer type</label><select className="form-select" value={f.viewerType} onChange={(e) => setF({ ...f, viewerType: e.target.value })}>{['NONE', 'CAD', 'GERBER', 'SCHEMATIC'].map((c) => <option key={c}>{c}</option>)}</select></div>
        </div>
        <div className="mb-3"><label className="form-label">Project</label><select className="form-select" value={f.projectId} onChange={(e) => setF({ ...f, projectId: e.target.value })}><option value="">- none -</option>{projects.options.map((o) => <option key={o.id} value={o.id}>{o.label}</option>)}</select></div>
        {user.internal && <div className="mb-3"><label className="form-label">Customer</label><select className="form-select" value={f.customerId} onChange={(e) => setF({ ...f, customerId: e.target.value })}><option value="">- shared with all -</option>{customers.options.map((o) => <option key={o.id} value={o.id}>{o.label}</option>)}</select></div>}
        <div className="mb-1"><label className="form-label">File *</label><input type="file" className={`form-control ${err.file ? 'is-invalid' : ''}`} onChange={(e) => setFile(e.target.files[0])} /><div className="invalid-feedback">{err.file}</div></div>
      </form>
    </Modal>
  );
}

function NewVersionModal({ doc, onClose, onDone }) {
  const toast = useToast();
  const [file, setFile] = useState(null);
  const [summary, setSummary] = useState('');
  const [busy, setBusy] = useState(false);
  const go = async () => {
    const form = new FormData();
    form.append('file', file); form.append('changeSummary', summary || 'Updated document');
    setBusy(true);
    try { const d = await post(`/documents/${doc.id}/new-version`, form); toast.success(`Version ${d.version} saved - change notification sent`); onDone(); } catch (e) { toast.error(errorMessage(e)); } finally { setBusy(false); }
  };
  return (
    <Modal title={`New version of "${doc.title}"`} size="md" onClose={onClose} footer={<><button className="btn btn-outline-secondary" onClick={onClose}>Cancel</button><button className="btn btn-primary" disabled={!file || busy} onClick={go}>Upload version</button></>}>
      <div className="mb-3"><label className="form-label">File *</label><input type="file" className="form-control" onChange={(e) => setFile(e.target.files[0])} /></div>
      <div><label className="form-label">What changed?</label><textarea className="form-control" rows={3} value={summary} onChange={(e) => setSummary(e.target.value)} /></div>
    </Modal>
  );
}

function HistoryModal({ doc, onClose }) {
  const { data, loading, error } = useFetch('/revisions', { documentId: doc.id, size: 100, sort: 'id,desc' });
  return (
    <Modal title={`Revision history - ${doc.title}`} onClose={onClose} size="lg">
      {loading ? <Loader /> : error ? <ErrorState message={error} /> : data.content.length === 0 ? <EmptyState title="No revisions recorded" /> : (
        <table className="table table-sm"><thead><tr><th>Revision</th><th>Change summary</th><th>By</th><th>When</th></tr></thead>
          <tbody>{data.content.map((r) => <tr key={r.id}><td>{r.revisionLabel}</td><td>{r.changeSummary}</td><td>{r.createdBy}</td><td>{fmtDateTime(r.createdAt)}</td></tr>)}</tbody></table>)}
    </Modal>
  );
}

function BundleModal({ onClose, onGet }) {
  const projects = useLookup('projects');
  const [projectId, setProjectId] = useState('');
  const items = [['PROJECT_EVIDENCE', 'Project evidence pack', 'Test plans/results, FAI/PPAP, photos, videos and sign-offs'], ['AUDIT', 'Audit / compliance bundle', 'Certificates, procedures, audit reports + certification register'], ['RELEASE', 'Release-ready document set', 'All approved and baselined documents']];
  return (
    <Modal title="Download a document bundle (ZIP)" size="md" onClose={onClose}>
      <label className="form-label">Limit to project (optional)</label>
      <select className="form-select mb-3" value={projectId} onChange={(e) => setProjectId(e.target.value)}><option value="">All projects</option>{projects.options.map((o) => <option key={o.id} value={o.id}>{o.label}</option>)}</select>
      <div className="list-group">
        {items.map(([scope, title, desc]) => <button key={scope} className="list-group-item list-group-item-action" onClick={() => onGet(scope, projectId)}><div className="fw-semibold">{title}</div><div className="small text-muted">{desc}</div></button>)}
      </div>
      <div className="form-text mt-2">The ZIP contains a manifest.csv. Seeded demo records have no physical file, so they appear in the manifest only.</div>
    </Modal>
  );
}

/** Project-scoped communication threads with attachments and searchable history. */
export function ThreadsTab() {
  const { user } = useAuth();
  const toast = useToast();
  const projects = useLookup('projects');
  const [projectId, setProjectId] = useState('');
  const [q, setQ] = useState('');
  const [sel, setSel] = useState(null);
  const [newThread, setNewThread] = useState(false);
  const threads = useFetch('/communications', { size: 100, sort: 'id,desc', ...(projectId ? { projectId } : {}) });
  const hits = useFetch('/comm-messages', { size: 20, q }, { enabled: q.trim().length >= 2 });
  const mayWrite = canWrite(user, 'communications');

  return (
    <div className="row g-3">
      <div className="col-lg-4">
        <Card title="Threads" actions={mayWrite && <button className="btn btn-sm btn-primary" onClick={() => setNewThread(true)}><PlusIcon /> New</button>}>
          <input className="form-control mb-2" placeholder="Search message history..." value={q} onChange={(e) => setQ(e.target.value)} aria-label="Search messages" />
          <select className="form-select mb-3" value={projectId} onChange={(e) => setProjectId(e.target.value)} aria-label="Project filter"><option value="">All projects</option>{projects.options.map((o) => <option key={o.id} value={o.id}>{o.label}</option>)}</select>
          {q.trim().length >= 2 ? (
            hits.loading ? <Loader /> : (hits.data?.content || []).length === 0 ? <EmptyState title="No matching messages" /> : (
              <div className="list-group">{hits.data.content.map((m) => (
                <button key={m.id} className="list-group-item list-group-item-action" onClick={() => { setSel(m.threadId); setQ(''); }}>
                  <div className="small text-muted">{m.author} • {fmtDateTime(m.createdAt)}</div><div>{m.body}</div></button>))}</div>)
          ) : threads.loading ? <Loader /> : threads.error ? <ErrorState message={threads.error} onRetry={threads.reload} /> : threads.data.content.length === 0 ? <EmptyState title="No threads yet" /> : (
            <div className="list-group threads-list">
              {threads.data.content.map((t) => (
                <button key={t.id} className={`list-group-item list-group-item-action ${sel === t.id ? 'active' : ''}`} onClick={() => setSel(t.id)}>
                  <div className="d-flex justify-content-between"><strong>{t.subject}</strong><StatusBadge value={t.status} /></div>
                  <div className="small text-muted">{projects.labels?.[t.projectId] || 'No project'} • {t.createdBy}</div></button>))}
            </div>)}
        </Card>
      </div>
      <div className="col-lg-8">{sel ? <ThreadView key={sel} thread={threads.data?.content.find((t) => t.id === sel)} threadId={sel} onChanged={threads.reload} /> : <Card><EmptyState title="Select a thread" hint="Pick a conversation on the left, or start a new one." /></Card>}</div>
      {newThread && <FormModal config={{ path: 'communications', title: 'Thread', singular: 'thread', fields: [
        ...(user.internal ? [{ name: 'customerId', label: 'Customer', type: 'lookup', lookup: 'customers', required: true }] : []),
        { name: 'subject', label: 'Subject', type: 'text', required: true }, { name: 'projectId', label: 'Project', type: 'lookup', lookup: 'projects' }] }}
        initial={{ createdBy: user.fullName }} lookups={{ projects, customers: { options: [] } }} user={user} onClose={() => setNewThread(false)}
        onSaved={() => { setNewThread(false); toast.success('Thread created'); threads.reload(); }} fixed={{ createdBy: user.fullName }} />}
    </div>
  );
}

function ThreadView({ thread, threadId, onChanged }) {
  const { user } = useAuth();
  const toast = useToast();
  const msgs = useFetch('/comm-messages', { threadId, size: 200, sort: 'id,asc' });
  const [body, setBody] = useState('');
  const [busy, setBusy] = useState(false);
  const file = useRef();
  const info = useFetch(thread ? null : `/communications/${threadId}`);
  const t = thread || info.data;

  const send = async (e) => {
    e.preventDefault();
    if (!body.trim()) return;
    setBusy(true);
    try { await post('/comm-messages', { threadId, author: user.fullName, body: body.trim(), ...(user.internal ? { customerId: t?.customerId } : {}) }); setBody(''); msgs.reload(); }
    catch (x) { toast.error(errorMessage(x)); } finally { setBusy(false); }
  };
  const attach = async (f) => {
    if (!f) return;
    const form = new FormData(); form.append('file', f); form.append('ownerType', 'THREAD'); form.append('ownerId', threadId);
    try { await post('/attachments/upload', form); toast.success('File attached to thread'); await post('/comm-messages', { threadId, author: user.fullName, body: `Attached file: ${f.name}`, ...(user.internal ? { customerId: t?.customerId } : {}) }); msgs.reload(); }
    catch (x) { toast.error(errorMessage(x)); } finally { file.current.value = ''; }
  };

  return (
    <Card title={t?.subject || 'Thread'}>
      <div style={{ minHeight: 280, maxHeight: 420, overflowY: 'auto' }} className="mb-3">
        {msgs.loading ? <Loader /> : msgs.data.content.length === 0 ? <EmptyState title="No messages yet" /> : msgs.data.content.map((m) => (
          <div key={m.id} className={`mb-3 ${m.author === user.fullName ? 'text-end' : ''}`}>
            <div className="small text-muted">{m.author} • {fmtDateTime(m.createdAt)}</div>
            <div className="message-bubble d-inline-block text-start" style={{ maxWidth: '85%' }}>{m.body}</div>
          </div>))}
      </div>
      <form className="d-flex gap-2" onSubmit={send}>
        <input ref={file} type="file" hidden onChange={(e) => attach(e.target.files[0])} />
        <button type="button" className="btn btn-outline-secondary" aria-label="Attach file" onClick={() => file.current.click()}>＋</button>
        <input className="form-control" placeholder="Write a message..." value={body} onChange={(e) => setBody(e.target.value)} aria-label="Message" />
        <button className="btn btn-primary" disabled={busy || !body.trim()}><SendIcon /></button>
      </form>
    </Card>
  );
}

const KB_CATS = ['PROCESS', 'CAPABILITY', 'TEST_PROCEDURE', 'TRAINING', 'FAQ', 'CONTACT', 'SLA'];
export function KnowledgeTab() {
  const { user } = useAuth();
  const toast = useToast();
  const [q, setQ] = useState('');
  const [cat, setCat] = useState('');
  const [edit, setEdit] = useState(null);
  const { data, loading, error, reload } = useFetch('/knowledge', { size: 200, q: q || undefined, ...(cat ? { category: cat } : {}), sort: 'category,asc' });
  const cfg = { path: 'knowledge', title: 'Knowledge article', singular: 'article', fields: [
    { name: 'category', label: 'Category', type: 'select', options: KB_CATS, required: true }, { name: 'title', label: 'Title', type: 'text', required: true },
    { name: 'audience', label: 'Audience', type: 'select', options: ['EXTERNAL', 'INTERNAL'], default: 'EXTERNAL' }, { name: 'tags', label: 'Tags', type: 'text' }, { name: 'body', label: 'Content', type: 'textarea' }] };
  const staff = user.internal;
  const rows = (data?.content || []).filter((a) => staff || a.audience === 'EXTERNAL');
  return (
    <div>
      <div className="d-flex flex-wrap gap-2 mb-3">
        <input className="form-control" style={{ maxWidth: 300 }} placeholder="Search the knowledge base..." value={q} onChange={(e) => setQ(e.target.value)} aria-label="Search knowledge base" />
        <select className="form-select" style={{ maxWidth: 220 }} value={cat} onChange={(e) => setCat(e.target.value)} aria-label="Category"><option value="">All categories</option>{KB_CATS.map((c) => <option key={c} value={c}>{c.replace(/_/g, ' ')}</option>)}</select>
        {staff && <button className="btn btn-primary ms-auto" onClick={() => setEdit({})}><PlusIcon className="me-1" />New article</button>}
      </div>
      {loading ? <Loader /> : error ? <ErrorState message={error} onRetry={reload} /> : rows.length === 0 ? <EmptyState title="No articles found" /> : (
        <div className="row g-3">
          {rows.map((a) => (
            <div className="col-md-6 col-xl-4" key={a.id}>
              <div className="card kb-card"><div className="card-body">
                <div className="d-flex justify-content-between mb-1"><span className="badge text-bg-light border">{a.category.replace(/_/g, ' ')}</span>{a.audience === 'INTERNAL' && <span className="badge text-bg-secondary">Internal</span>}</div>
                <h6>{a.title}</h6><p className="small text-muted mb-2" style={{ whiteSpace: 'pre-wrap' }}>{a.body}</p>
                {staff && <button className="btn btn-sm btn-outline-primary" onClick={() => setEdit(a)}>Edit</button>}
              </div></div>
            </div>))}
        </div>)}
      {edit && <FormModal config={cfg} initial={edit} lookups={{}} user={user} onClose={() => setEdit(null)} onSaved={() => { setEdit(null); toast.success('Saved'); reload(); }} />}
    </div>
  );
}
