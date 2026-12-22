export const fmtDate = (v) => (v ? String(v).slice(0, 10) : '-');
export const fmtDateTime = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '-');
export const fmtNum = (v) => (v === null || v === undefined || v === '' ? '-' : Number(v).toLocaleString());
export const fmtMoney = (v) => (v === null || v === undefined || v === '' ? '-' : Number(v).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }));
export const fmtBytes = (n) => {
  if (!n) return '-';
  if (n < 1024) return `${n} B`;
  if (n < 1048576) return `${(n / 1024).toFixed(1)} KB`;
  return `${(n / 1048576).toFixed(1)} MB`;
};
export const titleCase = (s) => String(s ?? '').replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, (c) => c.toUpperCase());
export const camelToLabel = (s) => s.replace(/([A-Z])/g, ' $1').replace(/^./, (c) => c.toUpperCase());

/** Palette used by every chart (blue primary, green/yellow/red status colours). */
export const COLORS = { blue: '#39ff88', green: '#39ff88', yellow: '#fbbf24', red: '#ff3b4a', slate: '#71717a', teal: '#1fbf6a', violet: '#a1a1aa', light: '#3f3f46' };
export const SERIES = ['#39ff88', '#ff3b4a', '#a1a1aa', '#1fbf6a', '#ff7a85', '#71717a'];
export const HEALTH_COLORS = { GREEN: COLORS.green, YELLOW: COLORS.yellow, RED: COLORS.red };
