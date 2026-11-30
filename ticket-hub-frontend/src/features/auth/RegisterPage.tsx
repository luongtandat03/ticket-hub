import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate } from "react-router-dom";
import { Mail, Phone, UserRoundPen } from "lucide-react";
import type { z } from "zod";
import { registerSchema } from "./schema";
import { register } from "./api";
import { errorMessage } from "../../lib/api";
import TextField, { PasswordField } from "../../components/form/TextField";
import AuthShell from "./components/AuthShell";
import GoogleButton from "./components/GoogleButton";

type RegisterValues = z.infer<typeof registerSchema>;

const icon = "shrink-0";

export default function RegisterPage() {
  const navigate = useNavigate();
  const [serverError, setServerError] = useState<string>();
  const {
    register: field,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<RegisterValues>({ resolver: zodResolver(registerSchema) });

  const onSubmit = async ({ username, email, phoneNumber, password }: RegisterValues) => {
    setServerError(undefined);
    try {
      await register({ username, email, phoneNumber, password });
      navigate("/verify", { state: { email } });
    } catch (error) {
      setServerError(errorMessage(error));
    }
  };

  return (
    <AuthShell title="Welcome Here" subtitle="Create an account to make reservations">
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-5">
        <GoogleButton onError={setServerError} />
        <p className="flex items-center gap-2 text-sm text-ink before:h-px before:flex-1 before:bg-[#d9d9d9] after:h-px after:flex-1 after:bg-[#d9d9d9]">
          or
        </p>
        {/* the design asks for a name; the backend needs a username and a phone number */}
        <TextField
          label="Username"
          {...field("username")}
          autoComplete="username"
          placeholder="Enter your username"
          icon={<UserRoundPen size={20} strokeWidth={1.5} className={icon} />}
          error={errors.username?.message}
        />
        <TextField
          label="Email"
          type="email"
          {...field("email")}
          autoComplete="email"
          placeholder="Enter your email"
          icon={<Mail size={20} strokeWidth={1.5} className={icon} />}
          error={errors.email?.message}
        />
        <TextField
          label="Phone Number"
          type="tel"
          {...field("phoneNumber")}
          autoComplete="tel"
          placeholder="0xxxxxxxxx"
          icon={<Phone size={20} strokeWidth={1.5} className={icon} />}
          error={errors.phoneNumber?.message}
        />
        <PasswordField
          label="Password"
          {...field("password")}
          autoComplete="new-password"
          placeholder="Create a password"
          hint="Must be at least 8 characters."
          error={errors.password?.message}
        />
        <PasswordField
          label="Confirm Password"
          {...field("confirmPassword")}
          autoComplete="new-password"
          placeholder="Confirm your password"
          error={errors.confirmPassword?.message}
        />
        {serverError && (
          <p role="alert" className="text-sm text-[#e70404]">
            {serverError}
          </p>
        )}
        <button
          disabled={isSubmitting}
          className="mt-3 h-12 cursor-pointer rounded-xl bg-brand text-base text-white hover:bg-[#1f2173] disabled:opacity-60"
        >
          {isSubmitting ? "Creating..." : "Create an account"}
        </button>
        <p className="text-center text-base text-body">
          Already have an account?{" "}
          <Link to="/login" className="ml-2 text-[17px] font-medium text-ink hover:text-brand">
            Log In
          </Link>
        </p>
      </form>
    </AuthShell>
  );
}
