import { useQuery } from '@tanstack/react-query';
import EnergyMixChart from '../components/EnergyMixChart';
import type { DayMix } from '../types/energy';

const API_BASE_URL = import.meta.env.VITE_API_URL;

async function getMix(): Promise<DayMix[]> {
  const res = await fetch(`${API_BASE_URL}/energy/mix`);
  if (!res.ok) throw new Error(`Request failed: ${res.status}`);
  return res.json();
}

export default function HomePage() {
  const { data, isPending, isError, error } = useQuery({
    queryKey: ['energy', 'mix'],
    queryFn: getMix,
  });

  return (
    <>
      <h1>Energy mix</h1>
      {isPending && <p>Loading...</p>}
      {isError && <p role="alert">Could not load energy mix: {error.message}</p>}
      {data && data.length > 0 && <EnergyMixChart days={data} />}
      {data && data.length === 0 && <p>No forecast data available.</p>}
    </>
  );
}