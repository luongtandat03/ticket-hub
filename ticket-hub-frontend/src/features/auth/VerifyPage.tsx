import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Navigate, useLocation, useNavigate } from "react-router-dom";
import { KeyRound } from "lucide-react";
import type { z } from "zod";
import { otpSchema } from "./schema";
import { confirm, resend } from "./api";
import { errorMessage } from "../../lib/api";
import TextField from "../../components/form/TextField";
import AuthShell from "./components/AuthShell";

type OtpValues = z.infer<typeof otpSchema>;

/** Not in the design: register sends a code by email and the account is active once it is confirmed here. */
export default function VerifyPage() {
  const email = (useLocation().state as { email?: string } | null)?.email;
  const navigate = useNavigate();
  const [message, setMessage] = useState<string>();
  const {
    register: field,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<OtpValues>({ resolver: zodResolver(otpSchema) });

  if (!email) return <Navigate to="/register" replace />;

  const onSubmit = async ({ code }: OtpValues) => {
    try {
      await confirm({ email, code });
      navigate("/", { replace: true });
    } catch (error) {
      setMessage(errorMessage(error));
    }
  };

  const sendAgain = () =>
    resend(email)
      .then(() => setMessage("We sent a new code."))
      .catch((error) => setMessage(errorMessage(error)));

  return (
    <AuthShell title="Check your email" subtitle={`We sent a 6-character code to ${email}`}>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-6">
        <TextField
          label="Verification code"
          {...field("code")}
          autoComplete="one-time-code"
          placeholder="Enter the code"
          icon={<KeyRound size={20} strokeWidth={1.5} className="shrink-0" />}
          error={errors.code?.message}
        />
        {message && (
          <p role="status" className="text-sm text-body">
            {message}
          </p>
        )}
        <button
          disabled={isSubmitting}
          className="h-12 cursor-pointer rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173] disabled:opacity-60"
        >
          {isSubmitting ? "Checking..." : "Confirm"}
        </button>
        <button type="button" onClick={sendAgain} className="cursor-pointer text-base text-ink hover:text-brand">
          Send the code again
        </button>
      </form>
    </AuthShell>
  );
}
