import { useState } from "react";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useSearchParams } from "react-router-dom";
import { X } from "lucide-react";
import { z } from "zod";
import { resetPassword } from "./api";
import { errorMessage } from "../../lib/api";
import TextField, { PasswordField } from "../../components/form/TextField";
import AuthCard, { primaryButton, textLink } from "./components/AuthCard";

const resetSchema = z
  .object({
    // not trimmed: login sends the password exactly as typed
    password: z.string().min(8, "Minimum 8 characters"),
    confirm: z.string(),
  })
  .refine((values) => values.password === values.confirm, { path: ["confirm"], message: "Your password doesn’t match" });
type ResetValues = z.infer<typeof resetSchema>;

/** Opened from the link in the reset email: /reset-password?email=...&code=... */
export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const email = params.get("email") ?? "";
  const code = params.get("code") ?? "";
  const [done, setDone] = useState(false);
  const [error, setError] = useState<string>();
  const {
    register: field,
    handleSubmit,
    resetField,
    control,
    formState: { errors, isSubmitting },
  } = useForm<ResetValues>({ resolver: zodResolver(resetSchema), defaultValues: { password: "", confirm: "" } });
  const [password, confirm] = useWatch({ control, name: ["password", "confirm"] });

  if (!email || !code) {
    return (
      <AuthCard title="Reset Password" text="This reset link is incomplete or broken. Please ask for a new one.">
        <Link to="/forgot-password" className={primaryButton}>
          Send me a new link
        </Link>
      </AuthCard>
    );
  }

  if (done) {
    return (
      <AuthCard title="Password Changed" text="Your password has been reset. You can sign in with the new one now.">
        <Link to="/login" className={primaryButton}>
          Return to sign in
        </Link>
      </AuthCard>
    );
  }

  const submit = async ({ password }: ResetValues) => {
    setError(undefined);
    try {
      await resetPassword({ email, code, newPassword: password });
      setDone(true);
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <AuthCard
      title="Reset Password"
      text={
        errors.confirm
          ? "Please enter your new password. It seems you entered a wrong password."
          : "Please enter your new password."
      }
    >
      <form onSubmit={handleSubmit(submit)} noValidate className="flex flex-col gap-6">
        <PasswordField
          label="New Password"
          {...field("password")}
          autoComplete="new-password"
          placeholder="Enter new password"
          error={errors.password?.message}
        />
        <TextField
          label="Re-enter Password"
          type="password"
          {...field("confirm")}
          autoComplete="new-password"
          placeholder="Re-enter new password"
          trailing={
            confirm && (
              <button type="button" onClick={() => resetField("confirm")} aria-label="Clear the second password" className="cursor-pointer">
                <X size={20} strokeWidth={1.5} />
              </button>
            )
          }
          error={errors.confirm?.message}
        />
        {error && (
          <p role="alert" className="text-sm text-[#b70404]">
            {error}
          </p>
        )}
        <button disabled={!password || !confirm || isSubmitting} className={primaryButton}>
          {isSubmitting ? "Saving..." : "Reset password"}
        </button>
        <Link to="/login" className={`${textLink} text-ink`}>
          Return to sign in
        </Link>
      </form>
    </AuthCard>
  );
}
