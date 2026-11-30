import { useNavigate, useSearchParams } from "react-router-dom";
import AuthShell from "./components/AuthShell";
import LoginForm from "./components/LoginForm";

export default function LoginPage() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const next = params.get("next") ?? "/";

  return (
    <AuthShell title="Welcome Back" subtitle="Access your personal account by logging in">
      <LoginForm
        // only in-app paths, so a crafted ?next= link can't send the user elsewhere
        onSuccess={() => navigate(next.startsWith("/") && !next.startsWith("//") ? next : "/", { replace: true })}
      />
    </AuthShell>
  );
}
