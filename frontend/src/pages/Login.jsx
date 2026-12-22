import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { ArrowRight, Eye, EyeOff, Lock, User } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { errorMessage } from '../services/api';
import AuthShell from '../components/AuthShell';
import Logo from '../components/Logo';

const DEMO = [
  ['admin', 'Administrator (internal)'], ['priya.account', 'Account team (internal)'], ['aero.customer', 'Customer - Aerotech'],
  ['auto.pm', 'Program manager - AutoDrive'], ['medv.quality', 'Quality - MedVita'], ['nova.aftersales', 'After-sales - NovaCom'],
];

export default function Login() {
  const { auth, login } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [show, setShow] = useState(false);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [touched, setTouched] = useState(false);

  if (auth) return <Navigate to="/" replace />;

  const submit = async (e) => {
    e.preventDefault();
    setTouched(true);
    if (!username.trim() || !password) return;
    setBusy(true); setError('');
    try { await login(username.trim(), password); navigate('/'); } catch (err) { setError(errorMessage(err)); } finally { setBusy(false); }
  };

  return (
    <AuthShell>
      <form onSubmit={submit} noValidate>
        <div className="d-lg-none mb-3"><Logo size={40} /></div>
        <h3 className="auth-title">Sign in</h3>
        <p className="auth-sub">Welcome back. Use your portal account.</p>
        {error && <motion.div className="alert alert-danger py-2" role="alert" initial={{ opacity: 0, x: -8 }} animate={{ opacity: 1, x: [0, -6, 6, -4, 4, 0] }} transition={{ duration: .45 }}>{error}</motion.div>}
        <div className="mb-3">
          <label className="form-label" htmlFor="username">Username or email</label>
          <div className="input-icon"><User size={17} />
            <input id="username" className={`form-control ${touched && !username.trim() ? 'is-invalid' : ''}`} value={username} onChange={(e) => setUsername(e.target.value)} autoFocus autoComplete="username" />
          </div>
          {touched && !username.trim() && <div className="field-error">Enter your username</div>}
        </div>
        <div className="mb-4">
          <label className="form-label" htmlFor="password">Password</label>
          <div className="input-icon"><Lock size={17} />
            <input id="password" type={show ? 'text' : 'password'} className={`form-control ${touched && !password ? 'is-invalid' : ''}`} value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" />
            <button type="button" className="eye" title="Toggle visibility" aria-label="Toggle visibility" onClick={() => setShow(!show)}>{show ? <EyeOff size={17} /> : <Eye size={17} />}</button>
          </div>
          {touched && !password && <div className="field-error">Enter your password</div>}
        </div>
        <button className="btn btn-primary btn-lg w-100 btn-glow" disabled={busy}>
          {busy ? <span className="spinner-border spinner-border-sm me-2" /> : null}Sign in {!busy && <ArrowRight size={18} className="ms-1 arrow" />}
        </button>
        <div className="text-center mt-3 small">New customer user? <Link to="/register">Create an account</Link></div>
        <div className="demo-box mt-4">
          <div className="demo-title">Demo accounts <span>password <code>Password@123</code></span></div>
          <div className="demo-grid">
            {DEMO.map(([u, label]) => (
              <a key={u} href="#fill" className="demo-chip" onClick={(e) => { e.preventDefault(); setUsername(u); setPassword('Password@123'); }}><strong>{u}</strong><span>{label}</span></a>
            ))}
          </div>
        </div>
      </form>
    </AuthShell>
  );
}
