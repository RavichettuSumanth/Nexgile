import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { useAuth } from '../context/AuthContext';
import { errorMessage } from '../services/api';
import AuthShell from '../components/AuthShell';

export default function Register() {
  const { auth, register } = useAuth();
  const navigate = useNavigate();
  const [f, setF] = useState({ fullName: '', username: '', email: '', password: '', customerCode: '' });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  if (auth) return <Navigate to="/" replace />;

  const set = (k) => (e) => { setF({ ...f, [k]: e.target.value }); setErrors({ ...errors, [k]: undefined }); };
  const validate = () => {
    const e = {};
    if (!f.fullName.trim()) e.fullName = 'Required';
    if (f.username.trim().length < 3) e.username = 'At least 3 characters';
    if (!/^\S+@\S+\.\S+$/.test(f.email)) e.email = 'Enter a valid email';
    if (f.password.length < 8) e.password = 'At least 8 characters';
    if (!f.customerCode.trim()) e.customerCode = 'Required (ask your account manager)';
    setErrors(e);
    return !Object.keys(e).length;
  };
  const submit = async (ev) => {
    ev.preventDefault();
    if (!validate()) return;
    setBusy(true); setError('');
    try { await register({ ...f, customerCode: f.customerCode.trim() }); navigate('/'); }
    catch (err) { setError(errorMessage(err)); setErrors(err?.response?.data?.data && typeof err.response.data.data === 'object' ? err.response.data.data : {}); }
    finally { setBusy(false); }
  };
  const field = (k, label, type = 'text', hint) => (
    <div className="mb-3">
      <label className="form-label" htmlFor={k}>{label}</label>
      <input id={k} type={type} className={`form-control ${errors[k] ? 'is-invalid' : ''}`} value={f[k]} onChange={set(k)} />
      {errors[k] && <div className="field-error">{errors[k]}</div>}
      {hint && !errors[k] && <div className="form-text">{hint}</div>}
    </div>
  );
  return (
    <AuthShell>
      <form onSubmit={submit} noValidate>
        <h3 className="auth-title">Create customer account</h3>
        <p className="auth-sub">You will only see the programs, projects and documents of your own company.</p>
        {error && <motion.div className="alert alert-danger py-2" initial={{ opacity: 0, x: -8 }} animate={{ opacity: 1, x: 0 }}>{error}</motion.div>}
        {field('fullName', 'Full name')}
        <div className="row g-3">
          <div className="col-sm-6">{field('username', 'Username')}</div>
          <div className="col-sm-6">{field('customerCode', 'Customer code')}</div>
        </div>
        {field('email', 'Email', 'email')}
        {field('password', 'Password', 'password', 'At least 8 characters')}
        <div className="form-text mb-3">Demo customer codes: AERO, MEDV, AUTO, VOLT, NOVA, ORIO</div>
        <button className="btn btn-primary btn-lg w-100 btn-glow" disabled={busy}>{busy && <span className="spinner-border spinner-border-sm me-2" />}Register</button>
        <div className="text-center mt-3 small">Already registered? <Link to="/login">Sign in</Link></div>
      </form>
    </AuthShell>
  );
}
