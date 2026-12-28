import { ReactNode } from "react";
import { useAuth } from "react-oidc-context";
import { Navigate, useLocation } from "react-router";
import { LoadingScreen } from "./loading-screen";
import { useRoles } from "@/hooks/use-roles";

interface ProtectedRouteProperties {
  children: ReactNode;
  allowedRoles?: string[];
}

const ProtectedRoute: React.FC<ProtectedRouteProperties> = ({ children, allowedRoles }) => {
  const { isLoading, isAuthenticated } = useAuth();
  const location = useLocation();
  const { isLoading: rolesLoading, roles } = useRoles();

  if (isLoading || (allowedRoles && rolesLoading)) {
    return <LoadingScreen label="Checking your session..." />;
  }

  if (!isAuthenticated) {
    localStorage.setItem("redirectPath", globalThis.location.pathname + globalThis.location.search);
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (allowedRoles && !allowedRoles.some((role) => roles.includes(role))) {
    return <Navigate to="/dashboard" replace />;
  }

  return children;
};

export default ProtectedRoute;
