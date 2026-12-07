import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router";

export default function ProtectedPage(){
    const token = localStorage.getItem('token')

    const {
        data: mix,
        isPending,
        isError,
        error,
    } = useQuery({
        queryKey: ['energy', 'mix-secure'],
        enabled: Boolean(token),
        queryFn: async (): Promise<string> => {
            const API_BASE_URL = import.meta.env.VITE_API_URL
            if (!API_BASE_URL) {
                throw new Error('VITE_API_URL is not set in the environment variables')
            }
            if (!token) {
                throw new Error('Log in to view the protected energy mix.')
            }

            const response = await fetch(`${API_BASE_URL}/energy/mix-secure`, {
                headers: { Authorization: `Bearer ${token}` },
            })

            if (response.status === 401) {
                throw new Error('Your login session is invalid or expired. Please log in again.')
            }
            if (response.status === 403) {
                throw new Error('You are not authorized to view this energy mix.')
            }
            if (!response.ok) {
                throw new Error(`Request failed: ${response.status} ${response.statusText}`)
            }

            return response.text()
        },
    })
    
    return <div>
        <div>protected content</div>
        {!token && <p role="alert">Log in to view the protected energy mix.</p>}
        {token && isPending && <p>Loading...</p>}
        {token && isError && <p role="alert">Could not load energy mix: {error.message} <Link to="/login">Log in</Link></p>}
        {token && mix !== undefined && <p>{mix}</p>}
        <Link to="/">back to home</Link>
    </div>
}