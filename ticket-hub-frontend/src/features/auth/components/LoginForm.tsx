import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link } from "react-router-dom";
import { Mail, X } from "lucide-react";
import type { z } from "zod";
import { loginSchema } from "../schema";
import { login } from "../api";
import { errorMessage } from "../../../lib/api";
import TextField, { PasswordField } from "../../../components/form/TextField";
import GoogleButton from "./GoogleButton";

type LoginValues = z.infer<typeof loginSchema>;

/** Used by the login page and by the checkout when the visitor is not logged in. */
export default function LoginForm({ onSuccess }: { onSuccess?: () => void }) {
  const [serverError, setServerError] = useState<string>();
  const [remember, setRemember] = useState(false);
  const {
    register: field,
    handleSubmit,
    resetField,
    formState: { errors, isSubmitting },
  } = useForm<LoginValues>({ resolver: zodResolver(loginSchema) });

  const onSubmit = async (values: LoginValues) => {
    setServerError(undefined);
    try {
      await login(values, remember);
      onSuccess?.();
    } catch (error) {
      setServerError(errorMessage(error));
    }
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-6">
      {/* the backend also accepts a username or phone number here */}
      <TextField
        label="Email"
        {...field("usernameOrEmailOrPhoneNumber")}
        autoComplete="username"
        placeholder="Enter your email address"
        icon={<Mail size={20} strokeWidth={1.5} className="shrink-0" />}
        trailing={
          <button
            type="button"
            onClick={() => resetField("usernameOrEmailOrPhoneNumber")}
            aria-label="Clear email"
            className="cursor-pointer"
          >
            <X size={20} strokeWidth={1.5} />
          </button>
        }
        error={errors.usernameOrEmailOrPhoneNumber?.message}
      />
      <PasswordField
        label="Password"
        {...field("password")}
        autoComplete="current-password"
        placeholder="Enter your password"
        error={errors.password?.message}
      />
      <div className="-mt-1 flex items-center justify-between">
        <label className="flex cursor-pointer items-center gap-2 text-base text-hint">
          <input
            type="checkbox"
            checked={remember}
            onChange={(event) => setRemember(event.target.checked)}
            className="size-4 accent-brand"
          />
          Remember me
        </label>
        <Link to="/forgot-password" className="text-base text-ink hover:text-brand">
          Forgot Password
        </Link>
      </div>
      {serverError && (
        <p role="alert" className="text-sm text-[#e70404]">
          {serverError}
        </p>
      )}
      <button
        disabled={isSubmitting}
        className="h-12 cursor-pointer rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173] disabled:opacity-60"
      >
        {isSubmitting ? "Logging in..." : "Log in"}
      </button>
      <GoogleButton onError={setServerError} />
      <p className="text-center text-base text-body">
        Don't have an account?{" "}
        <Link to="/register" className="text-[17px] font-medium text-ink hover:text-brand">
          Sign Up
        </Link>
      </p>
    </form>
  );
}
