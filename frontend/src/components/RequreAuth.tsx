import { Navigate, Outlet, useOutletContext } from 'react-router';

// Layout route: renders child routes only for logged-in users
export default function RequireAuth() {
  const context = useOutletContext<{ isLogged: boolean }>();
  if (!context.isLogged) return <Navigate to="/login" replace />;
  // pass the context down so child pages can still use useOutletContext
  return <Outlet context={context} />;
}