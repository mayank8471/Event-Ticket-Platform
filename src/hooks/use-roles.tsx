import { useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { jwtDecode } from "jwt-decode";

interface UseRolesReturn {
  isLoading: boolean;
  roles: string[];
  isOrganizer: boolean;
  isAttendee: boolean;
  isStaff: boolean;
  isCustomer: boolean;
  isAdmin: boolean;
}

interface JwtPayload {
  realm_access?: {
    roles?: string[];
  };
}

export const useRoles = (): UseRolesReturn => {
  const { isLoading: isAuthLoading, user } = useAuth();
  const [isLoading, setIsLoading] = useState(true);
  const [roles, setRoles] = useState<string[]>([]);
  const [isOrganizer, setIsOrganizer] = useState(false);
  const [isAttendee, setIsAttendee] = useState(false);
  const [isStaff, setIsStaff] = useState(false);
  const [isCustomer, setIsCustomer] = useState(false);
  const [isAdmin, setIsAdmin] = useState(false);

  useEffect(() => {
    setIsLoading(true);

    if (isAuthLoading || !user?.access_token) {
      setRoles([]);
      setIsOrganizer(false);
      setIsAttendee(false);
      setIsStaff(false);
      setIsCustomer(false);
      setIsAdmin(false);
      setIsLoading(isAuthLoading);
      return;
    }

    try {
      const payload = jwtDecode<JwtPayload>(user?.access_token);
      const allRoles = payload.realm_access?.roles || [];
      const normalizedRoles = allRoles
        .map((role) => role.startsWith("ROLE_") ? role : `ROLE_${role.toUpperCase()}`);
      const roleSet = new Set(normalizedRoles);
      setRoles(normalizedRoles);
      setIsOrganizer(roleSet.has("ROLE_ORGANIZER"));
      setIsAttendee(roleSet.has("ROLE_CUSTOMER") || roleSet.has("ROLE_ATTENDEE"));
      setIsStaff(roleSet.has("ROLE_STAFF"));
      setIsCustomer(roleSet.has("ROLE_CUSTOMER") || roleSet.has("ROLE_ATTENDEE"));
      setIsAdmin(roleSet.has("ROLE_ADMIN"));
    } catch (error) {
      console.error("Error parsing JWT: " + error);
      setRoles([]);
      setIsOrganizer(false);
      setIsAttendee(false);
      setIsStaff(false);
      setIsCustomer(false);
      setIsAdmin(false);
    } finally {
      setIsLoading(false);
    }
  }, [isAuthLoading, user?.access_token]);

  return {
    isLoading,
    roles,
    isOrganizer,
    isAttendee,
    isStaff,
    isCustomer,
    isAdmin,
  };
};
