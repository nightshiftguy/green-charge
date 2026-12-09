import { useState, type SubmitEvent } from 'react'
import { useMutation } from '@tanstack/react-query'
import './LoginPage.css'
import { useNavigate, useOutletContext } from 'react-router'
import { getValidUsername } from '../utils/token'

const API_BASE_URL = import.meta.env.VITE_API_URL

type Credentials = { username: string; password: string }
type TokenResponse = { token: string }

async function login(credentials: Credentials): Promise<TokenResponse> {
  if (!API_BASE_URL) {
    throw new Error('Login is unavailable because the API URL is not configured.')
  }

  let response: Response
  try {
    response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials),
    })
  } catch {
    throw new Error('Unable to connect to the server. Please try again.')
  }

  if (response.status === 401 || response.status === 403) {
    throw new Error('Invalid username or password.')
  }

  if (!response.ok) {
    throw new Error('Unable to log in right now. Please try again.')
  }

  return response.json()
}

type AppContext = { setLoggedUserUsername: (username: string | null) => void }

function LoginPage() {
  const { setLoggedUserUsername } = useOutletContext<AppContext>()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')

const { mutate, isPending, error } = useMutation({
    mutationFn: login,
    onSuccess: ({ token }) => {
      localStorage.setItem('token', token)
      // Update App state so the navbar re-renders
      setLoggedUserUsername(getValidUsername(token))
      navigate('/', { replace: true })
    },
  })

  function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    mutate({ username, password })
  }

  return (
    <section className="login-card" aria-labelledby="login-title">
      <h2 id="login-title">Log in</h2>
      <form className="login-form" onSubmit={submit}>
        <label htmlFor="username">Username</label>
        <input
          id="username"
          name="username"
          value={username}
          onChange={(event) => setUsername(event.target.value)}
          required
        />

        <label htmlFor="password">Password</label>
        <input
          id="password"
          name="password"
          type="password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          required
        />

        <button type="submit" disabled={isPending}>
          {isPending ? 'Logging in...' : 'Log in'}
        </button>
        {error && <p className="login-error" role="alert">{error.message}</p>}
      </form>
    </section>
  )
}

export default LoginPage