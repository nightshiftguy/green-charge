import { BarChart, Bar, XAxis, YAxis, Tooltip, Legend, LabelList, ResponsiveContainer } from 'recharts';
import type { DayMix } from '../types/energy';

const COLORS: Record<string, string> = {
  wind: '#2a9d8f', solar: '#f4a261', hydro: '#457b9d', nuclear: '#8e7dbe',
  biomass: '#6a994e', gas: '#adb5bd', coal: '#495057', imports: '#e9c46a', other: '#ced4da',
};

const formatDay = (date: string) =>
  new Date(date).toLocaleDateString('en-GB', { weekday: 'short', day: 'numeric', month: 'short', timeZone: 'UTC' });

export default function EnergyMixChart({ days }: { days: DayMix[] }) {
  // Cleanest day gets a star
  const bestDate = days.reduce((a, b) => (b.cleanEnergyPercent > a.cleanEnergyPercent ? b : a)).date;

  const data = days.map((d) => ({
    label: `${formatDay(d.date)}${d.date === bestDate ? ' ★' : ''} (${d.cleanEnergyPercent.toFixed(0)}% clean)`,
    ...Object.fromEntries(d.averages.map((f) => [f.fuel, f.perc])),
  }));

  const fuels = [...new Set(days.flatMap((d) => d.averages.map((f) => f.fuel)))];

  return (
    <ResponsiveContainer width="100%" height={110 * days.length + 60}>
      <BarChart data={data} layout="vertical" stackOffset="expand" margin={{ left: 20, right: 20 }}>
        <XAxis type="number" hide domain={[0, 1]} />
        <YAxis type="category" dataKey="label" width={190} />
        <Tooltip formatter={(v) => `${Number(v).toFixed(1)}%`} />
        <Legend />
        {fuels.map((fuel) => (
          <Bar key={fuel} dataKey={fuel} stackId="a" fill={COLORS[fuel] ?? '#999'}>
            <LabelList
              dataKey={fuel}
              position="center"
              fill="white"
              fontSize={12}
              formatter={(v: unknown) => (Number(v) >= 5 ? `${Number(v).toFixed(0)}%` : '')}
            />
          </Bar>
        ))}
      </BarChart>
    </ResponsiveContainer>
  );
}