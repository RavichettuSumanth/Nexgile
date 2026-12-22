import { useEffect, useRef } from 'react';

/**
 * Animated particle network drawn on a canvas. Dots drift and connect with lines when close; they gently react to the mouse.
 * variant "dark" = bright dots for the navy login hero, "light" = soft blue dots for the app background.
 */
export default function Background({ variant = 'light', density = 0.00007 }) {
  const ref = useRef();
  useEffect(() => {
    const canvas = ref.current;
    if (!canvas || !canvas.getContext || window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return undefined;
    let ctx;
    try { ctx = canvas.getContext('2d'); } catch { return undefined; }
    if (!ctx) return undefined;
    const dark = variant === 'dark';
    const palette = dark ? ['#ff3b4a', '#39ff88', '#ffffff', '#71717a'] : ['#ff3b4a', '#39ff88', '#a1a1aa'];
    let w = 0, h = 0, dots = [], raf;
    const mouse = { x: -1000, y: -1000 };

    const resize = () => {
      const r = canvas.parentElement.getBoundingClientRect();
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      w = r.width; h = r.height;
      canvas.width = w * dpr; canvas.height = h * dpr;
      canvas.style.width = `${w}px`; canvas.style.height = `${h}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      const n = Math.min(110, Math.max(18, Math.floor(w * h * density)));
      dots = Array.from({ length: n }, () => ({ x: Math.random() * w, y: Math.random() * h, vx: (Math.random() - .5) * .35, vy: (Math.random() - .5) * .35, r: Math.random() * 1.8 + .8, c: palette[Math.floor(Math.random() * palette.length)] }));
    };
    const link = dark ? 130 : 120;
    const draw = () => {
      ctx.clearRect(0, 0, w, h);
      for (let i = 0; i < dots.length; i++) {
        const a = dots[i];
        a.x += a.vx; a.y += a.vy;
        if (a.x < 0 || a.x > w) a.vx *= -1;
        if (a.y < 0 || a.y > h) a.vy *= -1;
        const dx = a.x - mouse.x, dy = a.y - mouse.y, d = Math.hypot(dx, dy);
        if (d < 110) { a.x += (dx / d) * 1.2; a.y += (dy / d) * 1.2; }
        ctx.beginPath(); ctx.arc(a.x, a.y, a.r, 0, 6.283); ctx.fillStyle = a.c; ctx.globalAlpha = dark ? .9 : .5; ctx.fill();
        for (let j = i + 1; j < dots.length; j++) {
          const b = dots[j], dd = Math.hypot(a.x - b.x, a.y - b.y);
          if (dd < link) {
            ctx.globalAlpha = (1 - dd / link) * (dark ? .45 : .22);
            ctx.strokeStyle = a.c; ctx.lineWidth = .8;
            ctx.beginPath(); ctx.moveTo(a.x, a.y); ctx.lineTo(b.x, b.y); ctx.stroke();
          }
        }
      }
      ctx.globalAlpha = 1;
      raf = requestAnimationFrame(draw);
    };
    const move = (e) => { const r = canvas.getBoundingClientRect(); mouse.x = e.clientX - r.left; mouse.y = e.clientY - r.top; };
    resize(); draw();
    window.addEventListener('resize', resize);
    window.addEventListener('mousemove', move, { passive: true });
    return () => { cancelAnimationFrame(raf); window.removeEventListener('resize', resize); window.removeEventListener('mousemove', move); };
  }, [variant, density]);
  return <canvas ref={ref} className={`bg-canvas ${variant}`} aria-hidden="true" />;
}
