import { Button } from "@/components/ui/button";
import { ArrowLeft, UserPlus } from "lucide-react";
import { FormEvent, useState } from "react";
import { useNavigate } from "react-router";

const SignupPage: React.FC = () => {
  const navigate = useNavigate();
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [error, setError] = useState("");

  const submit = (event: FormEvent) => {
    event.preventDefault();

    if (!firstName.trim() || !lastName.trim() || !email.trim()) {
      setError("First name, last name, and email are required.");
      return;
    }

    sessionStorage.setItem("signupDetails", JSON.stringify({
      firstName: firstName.trim(),
      lastName: lastName.trim(),
      email: email.trim(),
      phone: phone.trim(),
    }));

    const params = new URLSearchParams({
      client_id: "event-ticket-platform-app",
      redirect_uri: "http://localhost:5173/callback",
      response_type: "code",
      scope: "openid profile email",
      login_hint: email.trim(),
    });

    globalThis.location.href = `http://localhost:9090/realms/event-ticket-app/protocol/openid-connect/registrations?${params.toString()}`;
  };

  return (
    <main className="relative min-h-screen overflow-hidden bg-zinc-950 text-zinc-100">
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_top_left,_rgba(147,51,234,0.16),_transparent_32%),radial-gradient(circle_at_bottom_right,_rgba(59,130,246,0.10),_transparent_28%)]" />

      <button
        type="button"
        onClick={() => navigate("/login")}
        className="absolute left-5 top-5 z-10 inline-flex items-center gap-2 text-sm text-zinc-400 transition-colors hover:text-white"
      >
        <ArrowLeft className="size-4" />
        Back to login
      </button>

      <div className="relative flex min-h-screen items-center justify-center px-4 py-16">
        <section className="w-full max-w-md rounded-3xl border border-zinc-800 bg-zinc-900/85 p-6 shadow-2xl shadow-black/50 backdrop-blur sm:p-8">
          <div className="mb-7 text-center">
            <div className="mx-auto mb-5 flex size-12 items-center justify-center rounded-2xl bg-purple-600 shadow-lg shadow-purple-950/40">
              <UserPlus className="size-6 text-white" />
            </div>
            <h1 className="text-2xl font-bold tracking-tight text-white">Create account</h1>
            <p className="mt-2 text-sm text-zinc-400">Enter your details to register</p>
          </div>

          <form onSubmit={submit} className="space-y-4">
            <div className="grid grid-cols-2 gap-3">
              <label className="space-y-1.5 text-sm text-zinc-300">
                First name
                <input
                  value={firstName}
                  onChange={(event) => setFirstName(event.target.value)}
                  autoComplete="given-name"
                  required
                  className="h-11 w-full rounded-md border border-zinc-700 bg-zinc-950 px-3 text-zinc-100 outline-none focus:border-purple-500"
                />
              </label>
              <label className="space-y-1.5 text-sm text-zinc-300">
                Last name
                <input
                  value={lastName}
                  onChange={(event) => setLastName(event.target.value)}
                  autoComplete="family-name"
                  required
                  className="h-11 w-full rounded-md border border-zinc-700 bg-zinc-950 px-3 text-zinc-100 outline-none focus:border-purple-500"
                />
              </label>
            </div>

            <label className="block space-y-1.5 text-sm text-zinc-300">
              Email address
              <input
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                autoComplete="email"
                required
                className="h-11 w-full rounded-md border border-zinc-700 bg-zinc-950 px-3 text-zinc-100 outline-none focus:border-purple-500"
              />
            </label>

            <label className="block space-y-1.5 text-sm text-zinc-300">
              Phone number <span className="text-zinc-500">(optional)</span>
              <input
                type="tel"
                value={phone}
                onChange={(event) => setPhone(event.target.value)}
                autoComplete="tel"
                className="h-11 w-full rounded-md border border-zinc-700 bg-zinc-950 px-3 text-zinc-100 outline-none focus:border-purple-500"
              />
            </label>

            {error && <p className="text-sm text-red-400">{error}</p>}

            <Button
              type="submit"
              size="lg"
              className="h-12 w-full cursor-pointer bg-purple-600 text-white hover:bg-purple-500"
            >
              Continue to registration
            </Button>
          </form>

          <p className="mt-6 text-center text-sm text-zinc-400">
            Already have an account?{" "}
            <button
              type="button"
              onClick={() => navigate("/login")}
              className="cursor-pointer font-medium text-purple-400 hover:text-purple-300"
            >
              Sign in
            </button>
          </p>
        </section>
      </div>
    </main>
  );
};

export default SignupPage;
