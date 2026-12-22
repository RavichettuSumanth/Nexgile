import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import { Activity, Boxes, ShieldCheck } from 'lucide-react';
import Background from './Background';
import Logo from './Logo';

const FEATURES = [
  [ShieldCheck, 'Customer-isolated workspaces', 'Every customer sees only their own programs, quality records and documents.'],
  [Activity, 'Live production intelligence', 'Output, yield, SPC and supply risk across all sites in one view.'],
  [Boxes, 'End-to-end traceability', 'From NPI and BOMs to NCR/CAPA, shipments and RMA.'],
];

/** Hand-drawn SVG hero: gradient strokes that draw themselves, glowing nodes, mouse parallax. */
function HeroArt() {
  const paths = ['M60 420 C140 300 220 360 300 240 S460 160 540 90', 'M40 300 C120 340 200 220 290 280 S430 380 560 250', 'M80 520 C170 460 250 520 340 430 S470 330 560 380'];
  return (
    <svg viewBox="0 0 600 600" className="hero-art" aria-hidden="true">
      <defs>
        <linearGradient id="hg1" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stopColor="#ff3b4a" stopOpacity="0" /><stop offset=".5" stopColor="#ff3b4a" /><stop offset="1" stopColor="#39ff88" /></linearGradient>
        <radialGradient id="hg2"><stop offset="0" stopColor="#ff3b4a" stopOpacity=".32" /><stop offset="1" stopColor="#ff3b4a" stopOpacity="0" /></radialGradient>
        <filter id="glow"><feGaussianBlur stdDeviation="3.5" result="b" /><feMerge><feMergeNode in="b" /><feMergeNode in="SourceGraphic" /></feMerge></filter>
      </defs>
      <circle cx="300" cy="300" r="250" fill="url(#hg2)" />
      {[120, 180, 240].map((r, i) => (
        <motion.circle key={r} cx="300" cy="300" r={r} fill="none" stroke="rgba(255,255,255,.13)" strokeDasharray="4 10" animate={{ rotate: i % 2 ? -360 : 360 }} transition={{ duration: 60 + i * 20, repeat: Infinity, ease: 'linear' }} style={{ transformOrigin: '300px 300px' }} />
      ))}
      {paths.map((d, i) => (
        <motion.path key={d} d={d} fill="none" stroke="url(#hg1)" strokeWidth="2.5" strokeLinecap="round" filter="url(#glow)"
          initial={{ pathLength: 0, opacity: 0 }} animate={{ pathLength: [0, 1, 1], opacity: [0, 1, 0] }} transition={{ duration: 6, delay: i * 1.6, repeat: Infinity, ease: 'easeInOut' }} />
      ))}
      {[[300, 240], [540, 90], [290, 280], [340, 430], [60, 420], [560, 250]].map(([x, y], i) => (
        <motion.circle key={i} cx={x} cy={y} r="5" fill={i % 2 ? '#ff3b4a' : '#39ff88'} filter="url(#glow)" animate={{ r: [4, 8, 4], opacity: [.6, 1, .6] }} transition={{ duration: 3, delay: i * .4, repeat: Infinity }} />
      ))}
    </svg>
  );
}

export default function AuthShell({ children }) {
  const mx = useMotionValue(0), my = useMotionValue(0);
  const sx = useSpring(mx, { stiffness: 60, damping: 20 }), sy = useSpring(my, { stiffness: 60, damping: 20 });
  const artX = useTransform(sx, [-1, 1], [-22, 22]), artY = useTransform(sy, [-1, 1], [-16, 16]);
  const textX = useTransform(sx, [-1, 1], [6, -6]);
  const onMove = (e) => { const r = e.currentTarget.getBoundingClientRect(); mx.set(((e.clientX - r.left) / r.width) * 2 - 1); my.set(((e.clientY - r.top) / r.height) * 2 - 1); };

  return (
    <div className="auth-page">
      <div className="auth-hero" onMouseMove={onMove}>
        <Background variant="dark" />
        <motion.div className="hero-art-wrap" style={{ x: artX, y: artY }}><HeroArt /></motion.div>
        <motion.div className="hero-copy" style={{ x: textX }} initial={{ opacity: 0, y: 24 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .8, ease: [0.16, 1, 0.3, 1] }}>
          <div className="d-flex align-items-center gap-3 mb-4"><Logo size={44} /><div><div className="hero-brand">Nexgile</div><div className="hero-sub">FactoryIQ</div></div></div>
          <h1 className="hero-title">Manufacturing excellence,<br />in one place.</h1>
          <p className="hero-lead">Programs, production, quality, supply chain and after-sales — shared securely between your teams and your customers.</p>
          <ul className="hero-features">
            {FEATURES.map(([Icon, t, d], i) => (
              <motion.li key={t} initial={{ opacity: 0, x: -18 }} animate={{ opacity: 1, x: 0 }} transition={{ delay: .5 + i * .15, duration: .6 }}>
                <span className="hero-ico"><Icon size={18} /></span><div><strong>{t}</strong><div>{d}</div></div>
              </motion.li>))}
          </ul>
        </motion.div>
      </div>
      <div className="auth-form">
        <motion.div className="auth-card" initial={{ opacity: 0, y: 30, scale: .98 }} animate={{ opacity: 1, y: 0, scale: 1 }} transition={{ duration: .7, ease: [0.16, 1, 0.3, 1] }}>
          {children}
        </motion.div>
      </div>
    </div>
  );
}
