import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { api } from '../api';
import type { Charger } from '../types/charger';
import './Chargers.css';

export default function ChargersPage() {
  const { data, isPending, isError, error } = useQuery({
    queryKey: ['chargers'],
    queryFn: () => api<Charger[]>('/chargers'),
  });

  return (
    <section>
      <h1>Chargers</h1>
      {isPending && <p>Loading...</p>}
      {isError && <p className="form-error" role="alert">{error.message}</p>}
      <ul className="charger-list">
        {data?.map((c) => (
          <li key={c.publicId}>
            <Link to={`/chargers/${c.publicId}`}>
              <strong>{c.name}</strong> <span className="muted">({c.code})</span>
              <div className="muted">{c.location}</div>
            </Link>
          </li>
        ))}
      </ul>
    </section>
  );
}