import { LoadingScreen } from "@/components/loading-screen";
import { useRoles } from "@/hooks/use-roles";
import { useEffect } from "react";
import { useNavigate } from "react-router";

const DashboardPage: React.FC = () => {
  const { isLoading, isOrganizer, isStaff, isAdmin, isCustomer } = useRoles();
  const navigate = useNavigate();

  useEffect(() => {
    if (isLoading) {
      return;
    }

    if (isAdmin) {
      navigate("/admin/organizer-applications", { replace: true });
      return;
    }

    if (isOrganizer) {
      navigate("/dashboard/analytics", { replace: true });
      return;
    }

    if (isStaff) {
      navigate("/dashboard/validate-qr", { replace: true });
      return;
    }

    if (isCustomer) {
      navigate("/dashboard/tickets", { replace: true });
      return;
    }

    navigate("/dashboard/tickets", { replace: true });
  }, [isLoading, isOrganizer, isStaff, isAdmin, isCustomer, navigate]);

  return <LoadingScreen label="Opening your dashboard..." />;
};

export default DashboardPage;
