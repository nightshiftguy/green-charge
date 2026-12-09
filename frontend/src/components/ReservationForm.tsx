import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '../api';
import { warsawToIso } from '../utils/time';

export default function ReservationForm({ chargerId }: { chargerId: string }) {
  const queryClient = useQueryClient();
  const [date, setDate] = useState('');
  const [hour, setHour] = useState(12);
  const [duration, setDuration] = useState(1);
  const [validationError, setValidationError] = useState<string | null>(null);

  const mutation = useMutation({
    mutationFn: () => {
      const start = warsawToIso(date, hour);
      const end = new Date(new Date(start).getTime() + duration * 3600_000).toISOString();
      return api(`/chargers/${chargerId}/reservations`, {
        method: 'POST',
        body: JSON.stringify({ startDate: start, endDate: end }),
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['charger', chargerId] });
      queryClient.invalidateQueries({ queryKey: ['my-reservations'] });
    },
  });

  // Client-side checks for quick feedback; the backend remains the source of truth
  function validate(): string | null {
    if (!date) return 'Please choose a date.';
    const start = new Date(warsawToIso(date, hour));
    if (start.getTime() <= Date.now()) return 'Reservation cannot start in the past.';
    return null;
  }

  function handleSubmit(e: React.SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    const error = validate();
    setValidationError(error);
    if (error) return;
    mutation.mutate();
  }

  function clearMessages() {
    setValidationError(null);
    mutation.reset();
  }

  return (
    <form className="reserve-form" onSubmit={handleSubmit} noValidate>
      <h2>Reserve</h2>

      <label htmlFor="date">Date</label>
      <input
        id="date"
        type="date"
        value={date}
        min={new Date().toLocaleDateString('en-CA', { timeZone: 'Europe/Warsaw' })}
        onChange={(e) => { setDate(e.target.value); clearMessages(); }}
      />

      <label htmlFor="hour">Start hour</label>
      <select
        id="hour"
        value={hour}
        onChange={(e) => { setHour(Number(e.target.value)); clearMessages(); }}
      >
        {Array.from({ length: 24 }, (_, h) => (
          <option key={h} value={h}>{String(h).padStart(2, '0')}:00</option>
        ))}
      </select>

      <label htmlFor="duration">Duration</label>
      <select
        id="duration"
        value={duration}
        onChange={(e) => { setDuration(Number(e.target.value)); clearMessages(); }}
      >
        {[1, 2, 3, 4, 5, 6].map((h) => (
          <option key={h} value={h}>{h} {h === 1 ? 'hour' : 'hours'}</option>
        ))}
      </select>

      {/* Disabled only while the request is in flight */}
      <button type="submit" disabled={mutation.isPending}>
        {mutation.isPending ? 'Reserving...' : 'Reserve'}
      </button>

      {validationError && <p className="form-error" role="alert">{validationError}</p>}
      {mutation.isError && <p className="form-error" role="alert">{mutation.error.message}</p>}
      {mutation.isSuccess && <p className="form-success" role="status">Reservation created.</p>}
      <p className="muted">Times are in Polish time (Europe/Warsaw).</p>
    </form>
  );
}