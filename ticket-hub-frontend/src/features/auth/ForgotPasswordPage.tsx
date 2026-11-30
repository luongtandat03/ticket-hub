import { useState } from "react";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link } from "react-router-dom";
import { Mail, X } from "lucide-react";
import { z } from "zod";
import { forgotPassword } from "./api";
import { errorMessage } from "../../lib/api";
import TextField from "../../components/form/TextField";
import AuthCard, { primaryButton, textLink } from "./components/AuthCard";

const emailSchema = z.object({ email: z.email("Enter a valid email address") });
type EmailValues = z.infer<typeof emailSchema>;

export default function ForgotPasswordPage() {
  const [sentTo, setSentTo] = useState<string>();
  const [note, setNote] = useState<string>();
  const [error, setError] = useState<string>();
  const {
    register: field,
    handleSubmit,
    resetField,
    control,
    formState: { errors, isSubmitting },
  } = useForm<EmailValues>({ resolver: zodResolver(emailSchema), defaultValues: { email: "" } });
  const email = useWatch({ control, name: "email" });

  const send = async ({ email }: EmailValues) => {
    setError(undefined);
    setNote(undefined);
    try {
      await forgotPassword(email);
      if (sentTo) setNote("We sent the email again.");
      setSentTo(email);
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  if (sentTo) {
    return (
      <AuthCard
        title="Forgot Password"
        text={
          <>
            A link to reset your password has been sent to:
            <br />
            {sentTo}
            <br />
            If you don’t receive it in a few minutes, check your junk mail folder, or try another email to reset.
          </>
        }
      >
        {(error || note) && (
          <p role="status" className={`mb-4 text-center text-sm ${error ? "text-[#b70404]" : "text-brand"}`}>
            {error ?? note}
          </p>
        )}
        <button
          type="button"
          onClick={() => send({ email: sentTo })}
          disabled={isSubmitting}
          className="h-12 w-full cursor-pointer rounded-xl border border-brand text-sm text-brand hover:bg-lavender"
        >
          Resend email
        </button>
        <Link to="/login" className={`${textLink} mt-10 text-brand`}>
          Return to sign in
        </Link>
        <button
          type="button"
          onClick={() => {
            setSentTo(undefined);
            setNote(undefined);
          }}
          className={`${textLink} mt-10 text-brand`}
        >
          Try another email
        </button>
      </AuthCard>
    );
  }

  return (
    <AuthCard
      title="Forgot Password"
      text="Please enter your email address associated with your account. We’ll send you a link to reset your password."
    >
      <form onSubmit={handleSubmit(send)} noValidate>
        <TextField
          label="Email"
          type="email"
          {...field("email")}
          autoComplete="email"
          placeholder="Enter your email address"
          icon={<Mail size={20} strokeWidth={1.5} className="shrink-0" />}
          trailing={
            email && (
              <button type="button" onClick={() => resetField("email")} aria-label="Clear email" className="cursor-pointer">
                <X size={20} strokeWidth={1.5} />
              </button>
            )
          }
          error={errors.email?.message}
          className="[&>div]:mt-0 [&>label]:sr-only"
        />
        {error && (
          <p role="alert" className="mt-2 text-sm text-[#b70404]">
            {error}
          </p>
        )}
        <button disabled={!email || isSubmitting} className={`${primaryButton} mt-6`}>
          {isSubmitting ? "Sending..." : "Send"}
        </button>
        <Link to="/login" className={`${textLink} mt-10 text-ink`}>
          Return to sign in
        </Link>
      </form>
    </AuthCard>
  );
}
