import { useEffect, useId, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { TriangleAlert as TriangleAlertIcon } from 'lucide-react';
import { titleCase } from '../utils/format';
import CountUp from './CountUp';

/** Shared design-system pieces: skeleton loader, empty/error states, status badge, stat card, card, modal, tabs, page header. */

export function Skeleton({ className = '', style }) {
  return <div className={`skeleton ${className}`} style={style} />;
}

export function Loader({ text = 'Loading...' }) {
  return (
    <div className="loader-skeleton py-3" role="status">
      <span className="visually-hidden">{text}</span>
      <Skeleton style={{ height: 18, width: '38%' }} />
      <Skeleton style={{ height: 14, width: '92%' }} />
      <Skeleton style={{ height: 14, width: '84%' }} />
      <Skeleton style={{ height: 14, width: '66%' }} />
    </div>
  );
}

/** Small animated SVG illustration used by empty states. */
function EmptyArt() {
  return (
    <svg width="132" height="96" viewBox="0 0 132 96" aria-hidden="true" className="empty-art">
      <defs><linearGradient id="eg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stopColor="#ff3b4a" /><stop offset="1" stopColor="#39ff88" /></linearGradient></defs>
      <motion.rect x="22" y="22" width="88" height="56" rx="12" fill="none" stroke="url(#eg)" strokeWidth="2" initial={{ pathLength: 0 }} animate={{ pathLength: 1 }} transition={{ duration: 1.2 }} />
      <motion.path d="M38 44h56M38 56h36" stroke="#3f3f46" strokeWidth="3" strokeLinecap="round" initial={{ pathLength: 0 }} animate={{ pathLength: 1 }} transition={{ duration: 1, delay: .3 }} />
      <motion.circle cx="104" cy="22" r="8" fill="url(#eg)" animate={{ y: [0, -5, 0] }} transition={{ duration: 3, repeat: Infinity, ease: 'easeInOut' }} />
      <motion.circle cx="20" cy="74" r="4" fill="#39ff88" animate={{ y: [0, 4, 0] }} transition={{ duration: 2.4, repeat: Infinity, ease: 'easeInOut' }} />
    </svg>
  );
}

export function EmptyState({ title = 'Nothing here yet', hint, action }) {
  return (
    <motion.div className="empty-state text-center py-5" initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .4 }}>
      <EmptyArt />
      <div className="fw-semibold mt-2">{title}</div>
      {hint && <div className="small text-muted">{hint}</div>}
      {action && <div className="mt-3">{action}</div>}
    </motion.div>
  );
}

export function ErrorState({ message, onRetry }) {
  return (
    <motion.div className="alert alert-danger d-flex align-items-center justify-content-between" role="alert" initial={{ opacity: 0, x: -10 }} animate={{ opacity: 1, x: 0 }}>
      <span><TriangleAlertIcon size={18} className="me-2" />{message}</span>
      {onRetry && <button className="btn btn-sm btn-outline-danger" onClick={onRetry}>Retry</button>}
    </motion.div>
  );
}

const GOOD = ['GREEN', 'COMPLETED', 'PASSED', 'APPROVED', 'VALID', 'CLOSED', 'DELIVERED', 'RECEIVED', 'PASS', 'VERIFIED', 'RUNNING', 'ACTIVE', 'RELEASED', 'IMPLEMENTED', 'RESOLVED', 'IN_CONTROL', 'FROZEN', 'SHIPPED_BACK', 'MINOR', 'BASELINE', 'LOW'];
const BAD = ['RED', 'FAILED', 'FAIL', 'REJECTED', 'EXPIRED', 'CRITICAL', 'EXCEPTION', 'OVERDUE', 'DELAYED', 'DECLINED', 'EOL', 'HIGH'];
const WARN = ['YELLOW', 'PENDING', 'IN_REVIEW', 'EXPIRING', 'MAJOR', 'AWAITING_APPROVAL', 'ON_HOLD', 'DUE_SOON', 'MARGINAL', 'ON_WATCH', 'NRND', 'REQUESTED', 'OPEN', 'MEDIUM', 'HELD_AT_CUSTOMS', 'IN_CUSTOMS', 'CHANGEOVER', 'DRAFT', 'PLANNED', 'RAMPING'];

export function StatusBadge({ value }) {
  if (value === null || value === undefined || value === '') return <span className="text-muted">-</span>;
  const v = String(value);
  const kind = GOOD.includes(v) ? 'success' : BAD.includes(v) ? 'danger' : WARN.includes(v) ? 'warning' : 'primary';
  return <span className={`badge status-badge status-${kind}`}><i />{titleCase(v)}</span>;
}

/** Green/Yellow/Red dot used for project health. */
export function HealthDot({ value }) {
  const color = { GREEN: '#39ff88', YELLOW: '#fbbf24', RED: '#ff3b4a' }[value] || '#94a3b8';
  return (
    <span className="d-inline-flex align-items-center gap-2">
      <span className="health-dot" style={{ background: color, color }} />
      {titleCase(value)}
    </span>
  );
}

export function StatCard({ label, value, icon, tone = 'primary', hint, onClick }) {
  return (
    <motion.div className="h-100" initial={{ opacity: 0, y: 18 }} whileInView={{ opacity: 1, y: 0 }} viewport={{ once: true, margin: '-30px' }} transition={{ duration: .5, ease: [0.16, 1, 0.3, 1] }}>
      <div className={`card stat-card tone-${tone} h-100 ${onClick ? 'clickable' : ''}`} onClick={onClick} role={onClick ? 'button' : undefined}>
        <div className="card-body d-flex align-items-center gap-3">
          {icon && <div className="stat-icon">{icon}</div>}
          <div className="min-w-0">
            <div className="stat-label">{label}</div>
            <div className="stat-value"><CountUp value={value} /></div>
            {hint && <div className="small text-muted mt-1">{hint}</div>}
          </div>
        </div>
      </div>
    </motion.div>
  );
}

export function Card({ title, actions, children, className = '', bodyClass = '' }) {
  return (
    <motion.div className="h-100" initial={{ opacity: 0, y: 22 }} whileInView={{ opacity: 1, y: 0 }} viewport={{ once: true, margin: '-40px' }} transition={{ duration: .55, ease: [0.16, 1, 0.3, 1] }}>
      <div className={`card h-100 ${className}`}>
        {(title || actions) && (
          <div className="card-header d-flex justify-content-between align-items-center">
            <span className="card-title-text">{title}</span>
            <div className="d-flex gap-2">{actions}</div>
          </div>
        )}
        <div className={`card-body ${bodyClass}`}>{children}</div>
      </div>
    </motion.div>
  );
}

export function Modal({ title, onClose, children, footer, size = 'lg' }) {
  const [open, setOpen] = useState(true);
  const close = () => setOpen(false);          // play the exit animation, then tell the parent (onExitComplete)
  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && setOpen(false);
    document.addEventListener('keydown', onKey);
    document.body.classList.add('modal-open');
    return () => { document.removeEventListener('keydown', onKey); document.body.classList.remove('modal-open'); };
  }, []);
  return (
    <AnimatePresence onExitComplete={onClose}>
      {open && (
        <motion.div key="backdrop" className="modal-backdrop show" initial={{ opacity: 0 }} animate={{ opacity: .55 }} exit={{ opacity: 0 }} transition={{ duration: .2 }} />
      )}
      {open && (
        <motion.div key="modal" className="modal show d-block" tabIndex="-1" role="dialog" aria-modal="true" aria-label={title}
          initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }} transition={{ duration: .18 }}
          onMouseDown={(e) => e.target === e.currentTarget && close()}>
          <motion.div className={`modal-dialog modal-${size} modal-dialog-scrollable`} initial={{ opacity: 0, y: 28, scale: .96 }} animate={{ opacity: 1, y: 0, scale: 1 }} exit={{ opacity: 0, y: 16, scale: .98 }} transition={{ type: 'spring', stiffness: 380, damping: 32 }}>
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">{title}</h5>
                <button type="button" className="btn-close" aria-label="Close" onClick={close} />
              </div>
              <div className="modal-body">{children}</div>
              {footer && <div className="modal-footer">{footer}</div>}
            </div>
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  );
}

export function ConfirmDialog({ title = 'Please confirm', message, confirmLabel = 'Confirm', danger, onConfirm, onCancel, busy }) {
  return (
    <Modal title={title} size="md" onClose={onCancel}
      footer={<>
        <button className="btn btn-outline-secondary" onClick={onCancel} disabled={busy}>Cancel</button>
        <button className={`btn btn-${danger ? 'danger' : 'primary'}`} onClick={onConfirm} disabled={busy}>
          {busy && <span className="spinner-border spinner-border-sm me-2" />}{confirmLabel}
        </button>
      </>}>
      <p className="mb-0">{message}</p>
    </Modal>
  );
}

/** Tabs with a gliding underline (shared layout animation). */
export function Tabs({ tabs, active, onChange }) {
  const id = useId();
  return (
    <div className="tabs mb-3" role="tablist">
      {tabs.map((t) => (
        <button key={t.key} role="tab" aria-selected={active === t.key} className={`tab ${active === t.key ? 'active' : ''}`} onClick={() => onChange(t.key)}>
          {t.label}
          {active === t.key && <motion.span layoutId={`tab-${id}`} className="tab-ind" transition={{ type: 'spring', stiffness: 500, damping: 38 }} />}
        </button>
      ))}
    </div>
  );
}

export function PageHeader({ title, subtitle, actions }) {
  return (
    <motion.div className="page-header d-flex flex-wrap justify-content-between align-items-start mb-4 gap-3" initial={{ opacity: 0, y: -10 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .45, ease: [0.16, 1, 0.3, 1] }}>
      <div>
        <h3 className="mb-1 page-title">{title}</h3>
        {subtitle && <div className="page-sub">{subtitle}</div>}
      </div>
      <div className="d-flex flex-wrap gap-2">{actions}</div>
    </motion.div>
  );
}
