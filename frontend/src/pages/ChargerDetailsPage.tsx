import { useQuery } from '@tanstack/react-query';
import { Link, useOutletContext, useParams } from 'react-router';
import { api } from '../api';
import ReservationForm from '../components/ReservationForm';
import type { ChargerDetails, Reservation } from '../types/charger';
import { dayKey, formatDayKey, formatTime } from '../utils/time';
import './Chargers.css';

function groupByDay(items: Reservation[]) {
  const map = new Map<string, Reservation[]>();
  for (const r of items) {
    const key = dayKey(r.startDate);
    map.set(key, [...(map.get(key) ?? []), r]);
  }
  return [...map.entries()].sort(([a], [b]) => a.localeCompare(b));
}

export default function ChargerDetailsPage() {
  const { publicId } = useParams();
  const { isLogged } = useOutletContext<{ isLogged: boolean }>();

  const { data, isPending, isError, error } = useQuery({
    queryKey: ['charger', publicId],
    queryFn: () => api<ChargerDetails>(`/chargers/${publicId}`),
  });

  if (isPending) return <p>Loading...</p>;
  if (isError) return <p className="form-error" role="alert">{error.message}</p>;

  const mine = new Set(data.reservedDates.myReservations.map((r) => r.publicId));
  const days = groupByDay(data.reservedDates.allReservations);

  return (
    <section>
      <h1>{data.name} <span className="muted">({data.code})</span></h1>
      <p className="muted">{data.location}</p>

      <h2>Booked slots</h2>
      {days.length === 0 && <p>No upcoming reservations. The charger is free.</p>}
      {days.map(([day, items]) => (
        <div key={day} className="day-block">
          <h3>{formatDayKey(day)}</h3>
          <ul className="slot-list">
            {items.map((r) => (
              <li key={r.publicId} className={mine.has(r.publicId) ? 'slot mine' : 'slot'}>
                {formatTime(r.startDate)} - {formatTime(r.endDate)}
                {mine.has(r.publicId) && <span> (yours)</span>}
              </li>
            ))}
          </ul>
        </div>
      ))}

      {isLogged
        ? <ReservationForm chargerId={data.publicId} />
        : <p><Link to="/login">Log in</Link> to make a reservation.</p>}
    </section>
  );
}