import { useEffect, useRef } from 'react';
import { animate, useInView } from 'framer-motion';

/** Animated counter. Accepts numbers or strings such as "92%", "1,234" or "12 d" and counts up the first number once on screen. */
export default function CountUp({ value, duration = 1.1 }) {
  const ref = useRef();
  const inView = useInView(ref, { once: true });
  const m = (typeof value === 'number' || typeof value === 'string') ? String(value).match(/^(\D*?)(-?\d[\d,]*\.?\d*)(.*)$/) : null;

  useEffect(() => {
    if (!m || !inView || !ref.current) return undefined;
    const target = parseFloat(m[2].replace(/,/g, ''));
    const dec = (m[2].split('.')[1] || '').length;
    const comma = m[2].includes(',');
    const fmt = (v) => (comma ? v.toLocaleString('en-US', { minimumFractionDigits: dec, maximumFractionDigits: dec }) : v.toFixed(dec));
    const c = animate(0, target, { duration, ease: [0.16, 1, 0.3, 1], onUpdate: (v) => { if (ref.current) ref.current.textContent = m[1] + fmt(v) + m[3]; } });
    return () => c.stop();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [value, inView]);

  if (!m) return <span ref={ref}>{value ?? '-'}</span>;
  return <span ref={ref}>{m[1]}{m[2]}{m[3]}</span>;
}
