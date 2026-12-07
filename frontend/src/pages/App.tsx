import { useState } from 'react';
import { Outlet } from 'react-router';
import NavBar from '../components/NavBar';
import extractUsernameFromJWT from '../utils/extractUsernameFromJWT.ts';
import './App.css';

function App() {
  const [isLogged, setIsLogged] = useState(!!localStorage.getItem('token'));
  const [loggedUserUsername, setLoggedUserUsername] = useState(localStorage.token ? extractUsernameFromJWT(localStorage.token) : null);

  function logout() {
  localStorage.removeItem('token');
  setIsLogged(false);
  setLoggedUserUsername(null);
}

  return (
    <>
      <NavBar isLogged={isLogged} loggedUserUsername={loggedUserUsername} onLogout={logout} />
      <main className="app-container">
        <div className="app-content">
          <Outlet context={{ isLogged, setIsLogged, loggedUserUsername, setLoggedUserUsername }}/>
        </div>
      </main>
    </>
  )
}

export default App
