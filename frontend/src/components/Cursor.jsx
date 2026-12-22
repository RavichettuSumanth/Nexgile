import { useEffect, useRef } from 'react';

/**
 * Custom Nexgile "N" logo cursor + trailing ring, and a global 3D tilt effect for any element with [data-tilt] or .card.
 * Disabled on touch devices and when the user prefers reduced motion.
 */
export default function Cursor() {
  const logo = useRef();
  const ring = useRef();

  useEffect(() => {
    if (typeof window.matchMedia !== 'function') return undefined;
    const fine = window.matchMedia('(pointer: fine)').matches;
    const calm = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (!fine || calm) return undefined;

    document.body.classList.add('has-cursor');
    let x = -100, y = -100, rx = -100, ry = -100, raf;
    let tilted = null;

    const move = (e) => {
      x = e.clientX; y = e.clientY;
      const t = e.target;
      const hot = t.closest && t.closest('a,button,[role=button],select,summary,.dropdown-item,.nav-link,.search-item,tr[role=button],label');
      const text = t.closest && t.closest('input:not([type=checkbox]):not([type=radio]):not([type=file]),textarea');
      logo.current?.classList.toggle('hot', !!hot);
      logo.current?.classList.toggle('text', !!text);
      ring.current?.classList.toggle('hot', !!hot);
      ring.current?.classList.toggle('text', !!text);

      // 3D tilt
      const card = t.closest && t.closest('[data-tilt], .stat-card, .kb-card');
      if (tilted && tilted !== card) { tilted.style.transform = ''; }
      if (card) {
        const r = card.getBoundingClientRect();
        const px = (e.clientX - r.left) / r.width - 0.5;
        const py = (e.clientY - r.top) / r.height - 0.5;
        card.style.transform = `perspective(700px) rotateX(${(-py * 10).toFixed(2)}deg) rotateY(${(px * 12).toFixed(2)}deg) translateZ(8px)`;
        card.style.setProperty('--gx', `${(px + 0.5) * 100}%`);
        card.style.setProperty('--gy', `${(py + 0.5) * 100}%`);
      }
      tilted = card || null;
    };
    const down = () => { logo.current?.classList.add('down'); ring.current?.classList.add('down'); };
    const up = () => { logo.current?.classList.remove('down'); ring.current?.classList.remove('down'); };
    const leave = () => { if (tilted) tilted.style.transform = ''; tilted = null; };

    const loop = () => {
      rx += (x - rx) * 0.16; ry += (y - ry) * 0.16;
      if (logo.current) logo.current.style.transform = `translate3d(${x}px, ${y}px, 0)`;
      if (ring.current) ring.current.style.transform = `translate3d(${rx}px, ${ry}px, 0)`;
      raf = requestAnimationFrame(loop);
    };
    raf = requestAnimationFrame(loop);

    window.addEventListener('mousemove', move, { passive: true });
    window.addEventListener('mousedown', down);
    window.addEventListener('mouseup', up);
    document.addEventListener('mouseleave', leave);
    return () => {
      cancelAnimationFrame(raf);
      document.body.classList.remove('has-cursor');
      window.removeEventListener('mousemove', move);
      window.removeEventListener('mousedown', down);
      window.removeEventListener('mouseup', up);
      document.removeEventListener('mouseleave', leave);
    };
  }, []);

  return (
    <>
      <div ref={ring} className="cursor-ring" aria-hidden="true" />
      <div ref={logo} className="cursor-logo" aria-hidden="true"><span>N</span></div>
    </>
  );
}
