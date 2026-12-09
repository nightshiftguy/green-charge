import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import type { BestWindow } from '../types/energy';
import './BestChargingWindow.css';

const API_BASE_URL = import.meta.env.VITE_API_URL; // already ends with /api/v1

async function fetchBestWindow(hours: number): Promise<BestWindow> {
  const res = await fetch(`${API_BASE_URL}/energy/best-charging-window?hours=${hours}`);
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    if (res.status === 400) throw new Error('Charging time must be between 1 and 6 hours.');
    throw new Error(body.message ?? `Request failed: ${res.status}`);
  }
  return res.json();
}

// Show Polish time to match the backend's day boundaries
const formatDateTime = (iso: string) =>
  new Date(iso).toLocaleString('en-GB', {
    weekday: 'short',
    day: 'numeric',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
    timeZone: 'Europe/Warsaw',
  });

export default function BestChargingWindow() {
  const [hours, setHours] = useState(3);
  const mutation = useMutation({ mutationFn: fetchBestWindow });

  function handleSubmit(e: React.SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    mutation.mutate(hours);
  }

  return (
    <section className="window-card">
      <h1>Best charging window</h1>
      <p className="window-hint">
        Choose how long you need to charge and we will find the cleanest slot in the next two days.
      </p>

      <form className="window-form" onSubmit={handleSubmit}>
        <label htmlFor="hours">Charging time</label>
        <select id="hours" value={hours} onChange={(e) => setHours(Number(e.target.value))}>
          {[1, 2, 3, 4, 5, 6].map((h) => (
            <option key={h} value={h}>
              {h} {h === 1 ? 'hour' : 'hours'}
            </option>
          ))}
        </select>
        <button type="submit" disabled={mutation.isPending}>
          {mutation.isPending ? 'Searching...' : 'Find best window'}
        </button>
      </form>

      {mutation.isError && (
        <p className="window-error" role="alert">
          {mutation.error.message}
        </p>
      )}

      {mutation.data && (
        <dl className="window-result" aria-live="polite">
          <div>
            <dt>Start</dt>
            <dd>{formatDateTime(mutation.data.window.from)}</dd>
          </div>
          <div>
            <dt>End</dt>
            <dd>{formatDateTime(mutation.data.window.to)}</dd>
          </div>
          <div className="window-result-clean">
            <dt>Clean energy</dt>
            <dd>{mutation.data.cleanEnergyPercent.toFixed(1)}%</dd>
          </div>
        </dl>
      )}
      <p className="window-note">Times are shown in Polish time (Europe/Warsaw).</p>
    </section>
  );
}