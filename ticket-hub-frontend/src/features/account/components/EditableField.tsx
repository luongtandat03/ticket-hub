import { useState, type FormEvent, type ReactNode } from "react";
import { Pencil } from "lucide-react";

export const pencil = "grid size-8 shrink-0 cursor-pointer place-items-center rounded-full bg-lavender text-ink hover:text-brand";

interface Props {
  label: string;
  value: string;
  /** shown when the value is empty */
  placeholder: string;
  type?: "text" | "email";
  onSave: (value: string) => void;
}

/** "Full Name  value ✎": the pencil swaps the value for an input with Save / Cancel. */
export default function EditableField({ label, value, placeholder, type = "text", onSave }: Props) {
  const [editing, setEditing] = useState(false);

  const save = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSave(String(new FormData(event.currentTarget).get("value")).trim());
    setEditing(false);
  };

  return (
    <Field label={label}>
      {editing ? (
        <form onSubmit={save} className="flex flex-wrap items-center gap-2">
          <input
            name="value"
            type={type}
            required
            defaultValue={value}
            aria-label={label}
            autoFocus
            className="h-10 w-72 rounded-xl border border-line bg-white px-3 text-sm text-ink outline-none focus:border-brand"
          />
          <button className="h-10 cursor-pointer rounded-xl bg-brand px-4 text-sm text-white hover:bg-[#1f2173]">Save</button>
          <button type="button" onClick={() => setEditing(false)} className="h-10 cursor-pointer px-3 text-sm text-body hover:text-ink">
            Cancel
          </button>
        </form>
      ) : (
        <>
          <span className={value ? "" : "text-hint"}>{value || placeholder}</span>
          <button type="button" onClick={() => setEditing(true)} aria-label={`Edit ${label.toLowerCase()}`} className={pencil}>
            <Pencil size={16} strokeWidth={1.5} />
          </button>
        </>
      )}
    </Field>
  );
}

export function Field({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className="mt-9">
      <h3 className="text-2xl text-ink">{label}</h3>
      <div className="mt-3.5 flex items-center gap-5 text-sm text-body">{children}</div>
    </div>
  );
}
