import { useState } from 'react';
import { Outlet } from 'react-router';
import NavBar from '../components/NavBar';
import extractUsernameFromJWT from '../utils/extractUsernameFromJWT.ts';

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
      <main className='container'>
        <div>
          <Outlet context={{ isLogged, setIsLogged, loggedUserUsername, setLoggedUserUsername }}/>
        </div>
      </main>
    </>
  )
}

export default App
