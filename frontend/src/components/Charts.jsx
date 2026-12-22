import { Bar, BarChart, CartesianGrid, Cell, ComposedChart, Legend, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { COLORS, HEALTH_COLORS, SERIES, titleCase } from '../utils/format';
import { EmptyState } from './ui';

/** Thin wrappers over Recharts so every chart in the app looks the same. */
const H = 260;
const empty = <EmptyState title="No data yet" />;

const STATUS_COLORS = { ...HEALTH_COLORS, COMPLETED: COLORS.green, DELIVERED: COLORS.green, CLOSED: COLORS.green, IN_PROGRESS: '#d4d4d8', IN_TRANSIT: '#d4d4d8', PLANNED: COLORS.slate, PENDING: '#ff8a93', DELAYED: COLORS.red, EXCEPTION: COLORS.red, ON_HOLD: '#ff8a93', CRITICAL: COLORS.red, MAJOR: '#ff8a93', MINOR: COLORS.green, OPEN: '#ff8a93' };

export function Donut({ data, colorByName = true }) {
  if (!data?.length) return empty;
  return (
    <ResponsiveContainer width="100%" height={H}>
      <PieChart>
        <Pie data={data} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90} paddingAngle={2}>
          {data.map((d, i) => <Cell key={d.name} fill={(colorByName && STATUS_COLORS[d.name]) || SERIES[i % SERIES.length]} />)}
        </Pie>
        <Tooltip formatter={(v, n) => [v, titleCase(n)]} />
        <Legend formatter={(v) => titleCase(v)} />
      </PieChart>
    </ResponsiveContainer>
  );
}

export function Bars({ data, xKey = 'name', series, stacked, horizontal, colors }) {
  if (!data?.length) return empty;
  return (
    <ResponsiveContainer width="100%" height={H}>
      <BarChart data={data} layout={horizontal ? 'vertical' : 'horizontal'}>
        <CartesianGrid strokeDasharray="3 3" vertical={false} />
        {horizontal ? <><XAxis type="number" /><YAxis type="category" dataKey={xKey} width={110} tick={{ fontSize: 12 }} /></> : <><XAxis dataKey={xKey} tick={{ fontSize: 12 }} /><YAxis /></>}
        <Tooltip />
        {series.length > 1 && <Legend />}
        {series.map((s, i) => <Bar key={s.key} dataKey={s.key} name={s.label || s.key} stackId={stacked ? 'a' : undefined} fill={colors?.[i] || s.color || SERIES[i]} radius={[3, 3, 0, 0]} />)}
      </BarChart>
    </ResponsiveContainer>
  );
}

export function Lines({ data, xKey, series, domain }) {
  if (!data?.length) return empty;
  return (
    <ResponsiveContainer width="100%" height={H}>
      <LineChart data={data}>
        <CartesianGrid strokeDasharray="3 3" vertical={false} />
        <XAxis dataKey={xKey} tick={{ fontSize: 11 }} />
        <YAxis domain={domain} />
        <Tooltip />
        {series.length > 1 && <Legend />}
        {series.map((s, i) => <Line key={s.key} type="monotone" dataKey={s.key} name={s.label || s.key} stroke={s.color || SERIES[i]} strokeWidth={2} dot={false} />)}
      </LineChart>
    </ResponsiveContainer>
  );
}

/** Pareto: bars for defect counts + cumulative % line. */
export function Pareto({ data }) {
  if (!data?.length) return empty;
  return (
    <ResponsiveContainer width="100%" height={H}>
      <ComposedChart data={data}>
        <CartesianGrid strokeDasharray="3 3" vertical={false} />
        <XAxis dataKey="name" tick={{ fontSize: 11 }} interval={0} angle={-15} textAnchor="end" height={55} />
        <YAxis yAxisId="l" />
        <YAxis yAxisId="r" orientation="right" domain={[0, 100]} unit="%" />
        <Tooltip />
        <Bar yAxisId="l" dataKey="value" name="Defects" fill={COLORS.blue} radius={[3, 3, 0, 0]} />
        <Line yAxisId="r" type="monotone" dataKey="cumulativePct" name="Cumulative %" stroke={COLORS.red} strokeWidth={2} />
      </ComposedChart>
    </ResponsiveContainer>
  );
}
