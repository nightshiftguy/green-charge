import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router/internal/react-server-client';

const API_BASE_URL = import.meta.env.VITE_API_URL;

export default function HomePage() {
    async function getMix(): Promise<string> {
    if (!API_BASE_URL) {
      throw new Error('VITE_API_URL is not set in the environment variables')
    }

    const response = await fetch(`${API_BASE_URL}/energy/mix`)

    if (!response.ok) {
      throw new Error(`Request failed: ${response.status} ${response.statusText}`)
    }

    return response.text()
  }

  const {
    data: mix,
    isPending,
    isError,
    error,
  } = useQuery({
    queryKey: ['energy', 'mix'],
    queryFn: getMix,
  })

  return (
    <main>
       <Link to="/protected">protected content</Link>
      <h1>Energy mix</h1>
      {isPending && <p>Loading...</p>}
      {isError && <p role="alert">Could not load energy mix: {error.message}</p>}
      {mix !== undefined && <p>{mix}</p>}
    </main>
  )
}