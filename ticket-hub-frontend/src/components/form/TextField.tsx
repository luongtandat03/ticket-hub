import { useState, type ComponentProps, type ReactNode } from "react";
import { Eye, EyeOff, LockKeyhole } from "lucide-react";

type Props = ComponentProps<"input"> & {
  label: string;
  icon?: ReactNode;
  /** button at the right end, e.g. clear or show password */
  trailing?: ReactNode;
  hint?: string;
  error?: string;
};

/** Label, bordered input with icons, then a hint or the error (login, register, checkout). */
export default function TextField({ label, icon, trailing, hint, error, className = "", ...input }: Props) {
  const id = input.id ?? input.name;
  return (
    <div className={className}>
      <label htmlFor={id} className="text-base text-ink">
        {label}
      </label>
      {/* an error colours the border, the typed text and the icons red */}
      <div
        className={`mt-2.5 flex h-14 items-center gap-2.5 rounded-xl border bg-white px-4 ${
          error ? "border-[#b70404] text-[#b70404]" : "border-line text-ink focus-within:border-brand"
        }`}
      >
        {icon}
        <input
          id={id}
          aria-invalid={!!error}
          aria-describedby={error || hint ? `${id}-note` : undefined}
          className="min-w-0 flex-1 bg-transparent text-sm outline-none placeholder:text-body"
          {...input}
        />
        {trailing}
      </div>
      {(error || hint) && (
        <p id={`${id}-note`} className={`mt-2 text-sm ${error ? "text-[#b70404]" : "text-body"}`}>
          {error ?? hint}
        </p>
      )}
    </div>
  );
}

/** TextField with a lock icon and a show / hide button. */
export function PasswordField(props: Omit<Props, "type" | "icon" | "trailing">) {
  const [shown, setShown] = useState(false);
  return (
    <TextField
      {...props}
      type={shown ? "text" : "password"}
      icon={<LockKeyhole size={20} strokeWidth={1.5} className="shrink-0" />}
      trailing={
        <button
          type="button"
          onClick={() => setShown(!shown)}
          aria-label={shown ? "Hide password" : "Show password"}
          className="cursor-pointer"
        >
          {shown ? <Eye size={22} strokeWidth={1.5} /> : <EyeOff size={22} strokeWidth={1.5} />}
        </button>
      }
    />
  );
}
