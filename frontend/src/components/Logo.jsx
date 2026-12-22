import { motion } from 'framer-motion';

/** Nexgile mark: black tile, red-to-green "N" that draws itself, and a live green node. */
export default function Logo({ size = 38 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 48 48" role="img" aria-label="Nexgile" className="logo-mark">
      <defs>
        <linearGradient id="logoG" x1="0" y1="1" x2="1" y2="0"><stop offset="0" stopColor="#ff3b4a" /><stop offset="1" stopColor="#39ff88" /></linearGradient>
        <linearGradient id="logoBg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stopColor="#1c1c1c" /><stop offset="1" stopColor="#070707" /></linearGradient>
      </defs>
      <rect width="48" height="48" rx="13" fill="url(#logoBg)" />
      <rect x=".75" y=".75" width="46.5" height="46.5" rx="12.3" fill="none" stroke="rgba(255,59,74,.45)" strokeWidth="1.5" />
      <motion.path d="M15 34V14l18 20V14" fill="none" stroke="url(#logoG)" strokeWidth="4.2" strokeLinecap="round" strokeLinejoin="round"
        initial={{ pathLength: 0 }} animate={{ pathLength: 1 }} transition={{ duration: 1.1, ease: 'easeInOut' }} />
      <motion.circle cx="36" cy="12" r="2.6" fill="#39ff88" animate={{ opacity: [1, .35, 1] }} transition={{ duration: 2, repeat: Infinity }} />
    </svg>
  );
}
