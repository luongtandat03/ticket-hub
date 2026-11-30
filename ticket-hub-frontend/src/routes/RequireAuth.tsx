import { Navigate, Outlet, useLocation } from "react-router-dom";
import { auth, useLoggedIn } from "../lib/auth.ts";

export function RequireAuth({ admin = false }: { admin?: boolean }) {
  const location = useLocation();
  // an expired access token is fine while the refresh token still works
  const loggedIn = useLoggedIn();
  if (!loggedIn) {
    return (
      <Navigate
        to={`/login?next=${encodeURIComponent(location.pathname + location.search)}`}
        replace
      />
    );
  }

  if (admin && !auth.isAdmin()) {
    return <Navigate to={`/`} replace />;
  }

  return <Outlet />;
}
