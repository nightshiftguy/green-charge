import { Link, useLocation } from "react-router";
import './NavBar.css';

export default function NavBar({ isLogged, loggedUserUsername, onLogout }: {
    isLogged: boolean; loggedUserUsername: string | null; onLogout: () => void }) {
    const loginPage = useLocation().pathname === '/login';
    return (
        <nav className="navbar">
            <Link to='/'>home</Link>
            <Link to="/charging-window">best window</Link>
            {!loginPage && !isLogged && <Link to='/login'>log in</Link>}
            {!loginPage && isLogged && <Link to="/" onClick={onLogout}>log out</Link>}
            {!loginPage && isLogged && <p>{loggedUserUsername}</p>}
            <Link to="/chargers">chargers</Link>
            {isLogged && <Link to="/my-reservations">my reservations</Link>}
        </nav>
    )
}