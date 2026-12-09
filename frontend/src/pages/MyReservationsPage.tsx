import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api.ts';
import type { UserReservations } from '../types/charger';
import { formatDateTime } from '../utils/time';
import './Chargers.css';

export default function MyReservationsPage() {
  const queryClient = useQueryClient();

  const { data, isPending, isError, error } = useQuery({
    queryKey: ['my-reservations'],
    queryFn: () => api<UserReservations>('/user/reservations'),
  });

  const cancel = useMutation({
    mutationFn: (id: string) => api(`/user/reservations/${id}`, { method: 'DELETE' }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['my-reservations'] });
      queryClient.invalidateQueries({ queryKey: ['charger'] });
    },
  });

  return (
    <section>
      <h1>My reservations</h1>
      {isPending && <p>Loading...</p>}
      {isError && <p className="form-error" role="alert">{error.message}</p>}
      {cancel.isError && <p className="form-error" role="alert">{cancel.error.message}</p>}
      {data?.reservations.length === 0 && <p>You have no upcoming reservations.</p>}
      <ul className="charger-list">
        {data?.reservations.map((r) => (
          <li key={r.publicId} className="reservation-row">
            <div>
              <strong>{r.chargerName}</strong> <span className="muted">({r.chargerCode})</span>
              <div>{formatDateTime(r.startDate)} - {formatDateTime(r.endDate)}</div>
            </div>
            <button disabled={cancel.isPending} onClick={() => cancel.mutate(r.publicId)}>
              Cancel
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}