import { Button } from "@/components/ui/button";
import { ArrowLeft, LogIn, Mail } from "lucide-react";
import { useEffect } from "react";
import { useAuth } from "react-oidc-context";
import { useNavigate } from "react-router";

const LoginPage: React.FC = () => {
  const { isLoading, isAuthenticated, signinRedirect } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    if (!isLoading && isAuthenticated) {
      const redirectPath = localStorage.getItem("redirectPath") || "/dashboard";
      localStorage.removeItem("redirectPath");
      navigate(redirectPath, { replace: true });
    }
  }, [isLoading, isAuthenticated, navigate]);

  const openKeycloakLogin = async () => {
    try {
      await signinRedirect({
        redirect_uri: "http://localhost:5173/callback",
      });
    } catch (error) {
      globalThis.alert(
        `Unable to open login: ${
          error instanceof Error ? error.message : String(error)
        }`
      );
    }
  };

  return (
    <main className="relative min-h-screen overflow-hidden bg-zinc-950 text-zinc-100">
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_top_left,_rgba(147,51,234,0.16),_transparent_32%),radial-gradient(circle_at_bottom_right,_rgba(59,130,246,0.10),_transparent_28%)]" />

      <button
        type="button"
        onClick={() => navigate("/")}
        className="absolute left-5 top-5 z-10 inline-flex items-center gap-2 text-sm text-zinc-400 transition-colors hover:text-white"
      >
        <ArrowLeft className="size-4" />
        Back to events
      </button>

      <div className="relative flex min-h-screen items-center justify-center px-4 py-16">
        <section className="w-full max-w-md rounded-3xl border border-zinc-800 bg-zinc-900/85 p-6 shadow-2xl shadow-black/50 backdrop-blur sm:p-8">
          <div className="mb-7 text-center">
            <div className="mx-auto mb-5 flex size-12 items-center justify-center rounded-2xl bg-purple-600 shadow-lg shadow-purple-950/40">
              <LogIn className="size-6 text-white" />
            </div>
            <h1 className="text-2xl font-bold tracking-tight text-white">
              Welcome back
            </h1>
            <p className="mt-2 text-sm text-zinc-400">
              Sign in with your email and password
            </p>
          </div>

          <Button
            type="button"
            size="lg"
            onClick={openKeycloakLogin}
            disabled={isLoading}
            className="h-12 w-full cursor-pointer bg-purple-600 text-white hover:bg-purple-500"
          >
            <Mail className="size-5" />
            Continue with email
          </Button>

          <p className="mt-6 text-center text-sm text-zinc-400">
            New here?{" "}
            <button
              type="button"
              onClick={() => navigate("/signup")}
              className="cursor-pointer font-medium text-purple-400 hover:text-purple-300"
            >
              Create an account
            </button>
          </p>
        </section>
      </div>
    </main>
  );
};

export default LoginPage;
