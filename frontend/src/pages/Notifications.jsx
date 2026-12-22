import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { TriangleAlert as TriangleAlertIcon, Check as CheckIcon, Package as PackageIcon, ShieldCheck as ShieldCheckIcon, Truck as TruckIcon, PenLine as PenLineIcon, Bell as BellIcon } from 'lucide-react';
import { errorMessage, get, post, put } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { EmptyState, ErrorState, Loader, PageHeader } from '../components/ui';
import { fmtDateTime } from '../utils/format';

const ICON = { QUALITY: <TriangleAlertIcon className="text-danger" />, SHIPMENT: <TruckIcon className="text-warning" />, CERTIFICATION: <ShieldCheckIcon className="text-warning" />, ECO: <PenLineIcon className="text-primary" />, DELAY: <TriangleAlertIcon className="text-warning" />, SUPPLY: <PackageIcon className="text-warning" />, DOCUMENT: <PenLineIcon className="text-primary" /> };

/** Notification history with read / unread filter and mark-all-read. */
export default function Notifications() {
  const { user } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const [rows, setRows] = useState([]);
  const [meta, setMeta] = useState({ page: 0, totalPages: 0, totalElements: 0 });
  const [unreadOnly, setUnreadOnly] = useState(false);
  const [kind, setKind] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(0);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const r = await get('/notifications', { page, size: 15, sort: 'id,desc', ...(unreadOnly ? { unread: true } : {}), ...(kind ? { kind } : {}) });
      setRows(r.content); setMeta(r); setError(null);
    } catch (e) { setError(errorMessage(e)); } finally { setLoading(false); }
  }, [page, unreadOnly, kind]);
  useEffect(() => { load(); }, [load]);

  const toggle = async (n) => { try { await put(`/notifications/${n.id}/read?read=${!n.readFlag}`); load(); } catch (e) { toast.error(errorMessage(e)); } };
  const readAll = async () => { try { await post('/notifications/read-all'); toast.success('All marked as read'); load(); } catch (e) { toast.error(errorMessage(e)); } };
  const scan = async () => { try { await post('/notifications/scan'); toast.success('Risk scan complete'); load(); } catch (e) { toast.error(errorMessage(e)); } };

  return (
    <div>
      <PageHeader title="Notifications" subtitle="Delivery delays, quality issues, certification expiry, shipment exceptions and ECO changes"
        actions={<>{user.internal && <button className="btn btn-outline-secondary btn-sm" onClick={scan}>Run risk scan</button>}<button className="btn btn-outline-primary btn-sm" onClick={readAll}><CheckIcon className="me-1" />Mark all read</button></>} />
      <div className="d-flex gap-2 mb-3">
        <select className="form-select" style={{ maxWidth: 220 }} value={kind} onChange={(e) => { setKind(e.target.value); setPage(0); }} aria-label="Type">
          <option value="">All types</option>{['QUALITY', 'DELAY', 'CERTIFICATION', 'SHIPMENT', 'ECO', 'SUPPLY', 'DOCUMENT'].map((k) => <option key={k}>{k}</option>)}</select>
        <div className="form-check form-switch align-self-center ms-2"><input className="form-check-input" id="unread" type="checkbox" checked={unreadOnly} onChange={(e) => { setUnreadOnly(e.target.checked); setPage(0); }} /><label className="form-check-label" htmlFor="unread">Unread only</label></div>
      </div>
      {error ? <ErrorState message={error} onRetry={load} /> : loading && !rows.length ? <Loader /> : rows.length === 0 ? <EmptyState title="No notifications" hint="You are all caught up." /> : (
        <div className="card">
          <ul className="list-group list-group-flush">
            {rows.map((n) => (
              <li key={n.id} className={`list-group-item d-flex gap-3 align-items-start ${n.readFlag ? '' : 'bg-primary-subtle bg-opacity-25'}`}>
                <div className="fs-5">{ICON[n.kind] || <BellIcon />}</div>
                <div className="flex-grow-1" style={{ cursor: n.link ? 'pointer' : 'default' }} onClick={() => { if (!n.readFlag) toggle(n); if (n.link) navigate(n.link); }}>
                  <div className={n.readFlag ? '' : 'fw-semibold'}>{n.title}</div>
                  <div className="small text-muted">{n.message}</div>
                  <div className="small text-muted">{fmtDateTime(n.createdAt)}</div>
                </div>
                <button className="btn btn-sm btn-outline-secondary" onClick={() => toggle(n)}>{n.readFlag ? 'Mark unread' : 'Mark read'}</button>
              </li>))}
          </ul>
          <div className="card-footer bg-white d-flex justify-content-between align-items-center">
            <span className="small text-muted">{meta.totalElements} notification{meta.totalElements === 1 ? '' : 's'}</span>
            <div className="d-flex gap-2 align-items-center">
              <button className="btn btn-sm btn-outline-secondary" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
              <span className="small">Page {page + 1} of {Math.max(meta.totalPages, 1)}</span>
              <button className="btn btn-sm btn-outline-secondary" disabled={page + 1 >= meta.totalPages} onClick={() => setPage(page + 1)}>Next</button>
            </div>
          </div>
        </div>)}
    </div>
  );
}
