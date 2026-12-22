import { useEffect, useRef, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { AnimatePresence, motion, useScroll, useTransform } from 'framer-motion';
import { ChartColumn as ChartColumnIcon, Bell as BellIcon, Boxes as BoxesIcon, FolderKanban as FolderKanbanIcon, LayoutGrid as LayoutGridIcon, LogOut as LogOutIcon, Menu as MenuIcon, Search as SearchIcon, Settings as SettingsIcon, ShieldCheck as ShieldCheckIcon, Wrench as WrenchIcon, Truck as TruckIcon, Users as UsersIcon, Cpu as CpuIcon } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { get } from '../services/api';
import useFetch from '../hooks/useFetch';
import { fmtDateTime } from '../utils/format';
import Background from '../components/Background';
import Logo from '../components/Logo';

export const NAV = [
  { to: '/', label: 'Dashboard', icon: <LayoutGridIcon />, module: 'dashboard', end: true },
  { to: '/projects', label: 'Programs & Projects', icon: <FolderKanbanIcon />, module: 'projects' },
  { to: '/production', label: 'Production', icon: <CpuIcon />, module: 'production' },
  { to: '/quality', label: 'Quality & Compliance', icon: <ShieldCheckIcon />, module: 'quality' },
  { to: '/supply', label: 'Supply Chain', icon: <TruckIcon />, module: 'supply' },
  { to: '/aftersales', label: 'After-Sales Service', icon: <WrenchIcon />, module: 'aftersales' },
  { to: '/collaboration', label: 'Collaboration & Documents', icon: <BoxesIcon />, module: 'collab' },
  { to: '/analytics', label: 'Analytics & Reports', icon: <ChartColumnIcon />, module: 'analytics' },
  { to: '/notifications', label: 'Notifications', icon: <BellIcon />, module: 'notifications' },
  { to: '/users', label: 'User Management', icon: <UsersIcon />, module: 'users' },
  { to: '/settings', label: 'Settings', icon: <SettingsIcon />, module: 'settings' },
];

export default function MainLayout() {
  const { auth, user, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const location = useLocation();
  const nav = NAV.filter((n) => auth.modules.includes(n.module));
  const { scrollY } = useScroll();
  const y1 = useTransform(scrollY, [0, 1400], [0, -140]);
  const y2 = useTransform(scrollY, [0, 1400], [0, 110]);

  return (
    <div className="app-shell">
      <aside className={`sidebar ${open ? 'open' : ''}`}>
        <div className="brand"><Logo size={38} /><div><div className="brand-name">Nexgile</div><div className="brand-sub">FactoryIQ Portal</div></div></div>
        <nav className="nav flex-column mt-4">
          {nav.map((n, i) => (
            <motion.div key={n.to} initial={{ opacity: 0, x: -16 }} animate={{ opacity: 1, x: 0 }} transition={{ delay: .05 + i * .035, duration: .4 }}>
              <NavLink to={n.to} end={n.end} className="nav-link" onClick={() => setOpen(false)}>
                {({ isActive }) => (<>
                  {isActive && <motion.span layoutId="nav-pill" className="nav-pill" transition={{ type: 'spring', stiffness: 440, damping: 36 }} />}
                  <span className="nav-ico">{n.icon}</span><span className="nav-label">{n.label}</span>
                </>)}
              </NavLink>
            </motion.div>
          ))}
        </nav>
        <div className="sidebar-foot">
          <div className="avatar lg">{user.fullName.split(' ').map((p) => p[0]).slice(0, 2).join('')}</div>
          <div className="min-w-0"><div className="fw-semibold text-truncate">{user.fullName}</div><div className="small opacity-75 text-truncate">{user.roleName}{user.customerName ? ` · ${user.customerName}` : ''}</div></div>
        </div>
      </aside>
      <AnimatePresence>{open && <motion.div className="sidebar-backdrop" initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }} onClick={() => setOpen(false)} />}</AnimatePresence>
      <div className="main">
        <div className="app-backdrop" aria-hidden="true">
          <motion.i className="orb orb-a" style={{ y: y1 }} /><motion.i className="orb orb-b" style={{ y: y2 }} />
          <Background variant="light" density={0.00003} />
        </div>
        <Topbar onMenu={() => setOpen(true)} onLogout={logout} />
        <main className="content">
          <motion.div key={location.pathname} initial={{ opacity: 0, y: 14 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .45, ease: [0.16, 1, 0.3, 1] }}><Outlet /></motion.div>
        </main>
      </div>
    </div>
  );
}

function Topbar({ onMenu, onLogout }) {
  const { user } = useAuth();
  const navigate = useNavigate();
  return (
    <header className="topbar">
      <button className="btn btn-light d-lg-none" onClick={onMenu} aria-label="Open menu"><MenuIcon /></button>
      <GlobalSearch />
      <div className="ms-auto d-flex align-items-center gap-3">
        <NotificationBell />
        <div className="dropdown">
          <button className="btn btn-light d-flex align-items-center gap-2" data-bs-toggle="dropdown" aria-label="User menu">
            <span className="avatar">{user.fullName.split(' ').map((p) => p[0]).slice(0, 2).join('')}</span>
            <span className="d-none d-md-inline">{user.fullName}</span>
          </button>
          <ul className="dropdown-menu dropdown-menu-end">
            <li><span className="dropdown-item-text small text-muted">{user.email}<br />{user.roleName}{user.internal ? ' (internal)' : ''}</span></li>
            <li><hr className="dropdown-divider" /></li>
            <li><button className="dropdown-item" onClick={() => navigate('/settings')}><SettingsIcon className="me-2" />Settings</button></li>
            <li><button className="dropdown-item text-danger" onClick={onLogout}><LogOutIcon className="me-2" />Log out</button></li>
          </ul>
        </div>
      </div>
    </header>
  );
}

/** Search projects, documents, issues and parts in one box. */
function GlobalSearch() {
  const [q, setQ] = useState('');
  const [res, setRes] = useState(null);
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();
  const box = useRef();

  useEffect(() => {
    if (q.trim().length < 2) { setRes(null); return undefined; }
    const t = setTimeout(() => get('/search', { q }).then((r) => { setRes(r); setOpen(true); }).catch(() => setRes({})), 300);
    return () => clearTimeout(t);
  }, [q]);
  useEffect(() => {
    const h = (e) => { if (box.current && !box.current.contains(e.target)) setOpen(false); };
    document.addEventListener('mousedown', h);
    return () => document.removeEventListener('mousedown', h);
  }, []);

  const groups = res ? Object.entries(res).filter(([, items]) => items.length) : [];
  return (
    <div className="search-box position-relative" ref={box}>
      <SearchIcon className="search-icon" />
      <input className="form-control ps-5" placeholder="Search projects, documents, issues, parts..." value={q} onChange={(e) => setQ(e.target.value)} onFocus={() => res && setOpen(true)} aria-label="Global search" />
      {open && res && (
        <div className="search-results shadow">
          {groups.length === 0 && <div className="p-3 text-muted">No results for "{q}"</div>}
          {groups.map(([group, items]) => (
            <div key={group}>
              <div className="px-3 pt-2 small text-uppercase text-muted fw-semibold">{group}</div>
              {items.map((i) => (
                <button key={group + i.id} className="search-item" onClick={() => { setOpen(false); setQ(''); navigate(i.link); }}>
                  <div>{i.label}</div><div className="small text-muted">{i.sub}</div>
                </button>))}
            </div>))}
        </div>
      )}
    </div>
  );
}

function NotificationBell() {
  const navigate = useNavigate();
  const count = useFetch('/notifications/unread-count', null, { refreshMs: 30000 });   // simple polling; WebSocket-ready
  const latest = useFetch('/notifications', { size: 5, sort: 'id,desc' }, { refreshMs: 30000 });
  const n = count.data?.count ?? 0;
  return (
    <div className="dropdown">
      <button className="btn btn-light position-relative" data-bs-toggle="dropdown" aria-label="Notifications">
        <BellIcon />
        {n > 0 && <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">{n}</span>}
      </button>
      <div className="dropdown-menu dropdown-menu-end p-0" style={{ width: 340 }}>
        <div className="p-2 border-bottom fw-semibold">Notifications</div>
        {(latest.data?.content || []).length === 0 && <div className="p-3 text-muted small">You are all caught up.</div>}
        {(latest.data?.content || []).map((x) => (
          <button key={x.id} className={`dropdown-item py-2 ${x.readFlag ? '' : 'fw-semibold'}`} style={{ whiteSpace: 'normal' }} onClick={() => navigate('/notifications')}>
            <div className="small">{x.title}</div><div className="small text-muted fw-normal">{fmtDateTime(x.createdAt)}</div>
          </button>))}
        <button className="dropdown-item text-center text-primary border-top" onClick={() => navigate('/notifications')}>View all</button>
      </div>
    </div>
  );
}
