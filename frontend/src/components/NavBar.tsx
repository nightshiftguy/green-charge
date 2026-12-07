import { Link } from "react-router";

export default function NavBar({ isLogged, loggedUserUsername, onLogout }: { isLogged: boolean; loggedUserUsername: string | null; onLogout: () => void }) {
    const loginPage = window.location.pathname === '/login';
    return (
        <nav className="navbar">
            <Link to='/'>home</Link>
            {!loginPage && !isLogged && <Link to='/login'>log in</Link>}
            {!loginPage && isLogged && <Link to="/" onClick={onLogout}>log out</Link>}
            {!loginPage && isLogged && <p>{loggedUserUsername}</p>}
        </nav>
    )
}