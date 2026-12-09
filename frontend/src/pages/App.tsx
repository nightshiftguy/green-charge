import { useCallback, useEffect, useState } from 'react';
import { Outlet } from 'react-router';
import NavBar from '../components/NavBar';
import { getValidUsername } from '../utils/token';
import './App.css';

function readUsername(): string | null {
  const username = getValidUsername(localStorage.getItem('token'));
  if (!username) localStorage.removeItem('token'); // clean up an invalid token
  return username;
}

function App() {
  const [loggedUserUsername, setLoggedUserUsername] = useState<string | null>(readUsername);
  const isLogged = loggedUserUsername !== null;

  const logout = useCallback(() => {
    localStorage.removeItem('token');
    setLoggedUserUsername(null);
  }, []);

  // The API client dispatches this event on a 401 response
  useEffect(() => {
    window.addEventListener('auth:expired', logout);
    return () => window.removeEventListener('auth:expired', logout);
  }, [logout]);

  // Log out when the token expires while the tab is open
  useEffect(() => {
    const id = setInterval(() => {
      if (localStorage.getItem('token') && !readUsername()) logout();
    }, 30_000);
    return () => clearInterval(id);
  }, [logout]);

  return (
    <>
      <NavBar isLogged={isLogged} loggedUserUsername={loggedUserUsername} onLogout={logout} />
      <main className="app-container">
        <div className="app-content">
          <Outlet context={{ isLogged, loggedUserUsername, setLoggedUserUsername }} />
        </div>
      </main>
    </>
  );
}

export default App;
