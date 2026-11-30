import { useState, type FormEvent } from "react";
import { Pencil } from "lucide-react";
import { errorMessage } from "../../lib/api";
import { changePassword, deleteAccount, useMe } from "./api";
import { profile, useProfile } from "./profile";
import AccountShell from "./components/AccountShell";
import EditableField, { Field, pencil } from "./components/EditableField";

const input = "h-10 w-72 rounded-xl border border-line bg-white px-3 text-sm text-ink outline-none focus:border-brand";
const save = "h-10 cursor-pointer rounded-xl bg-brand px-4 text-sm text-white hover:bg-[#1f2173] disabled:opacity-60";
const cancel = "h-10 cursor-pointer px-3 text-sm text-body hover:text-ink";

export default function SettingsPage() {
  const { name } = useProfile();
  const { data: me } = useMe();

  return (
    <AccountShell title="Settings">
      <section>
        <h2 className="border-b border-[#e6e6e6] pb-2 text-2xl text-ink">Personal Details</h2>
        <EditableField
          label="Full Name"
          value={name || me?.username || ""}
          placeholder="Add your name"
          onSave={(value) => profile.update({ name: value })}
        />
        {/* the backend has no API to change the email or phone number */}
        <Field label="Email Address">{me?.email ?? "…"}</Field>
        <Field label="Phone Number">{me?.phoneNumber || "Not set"}</Field>
        <ChangePassword />
        {/* the site is only in English for now */}
        <Field label="Language">English</Field>
        <DeleteAccount />
      </section>
    </AccountShell>
  );
}

/** PUT /identity/me/password: the other devices are signed out, this one gets new tokens. */
function ChangePassword() {
  const [open, setOpen] = useState(false);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<{ ok: boolean; text: string }>();

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const next = String(form.get("next"));
    if (next !== String(form.get("again"))) {
      setMessage({ ok: false, text: "Your password doesn’t match" });
      return;
    }
    setBusy(true);
    try {
      await changePassword(String(form.get("current")), next);
      setOpen(false);
      setMessage({ ok: true, text: "Password changed. Your other devices were signed out." });
    } catch (error) {
      setMessage({ ok: false, text: errorMessage(error) });
    } finally {
      setBusy(false);
    }
  };

  return (
    <Field label="Password">
      <div className="flex flex-col gap-2">
        {open ? (
          <form onSubmit={submit} className="flex flex-col gap-2">
            <input name="current" type="password" required autoComplete="current-password" placeholder="Current password" aria-label="Current password" className={input} />
            <input name="next" type="password" required minLength={8} autoComplete="new-password" placeholder="New password (8+ characters)" aria-label="New password" className={input} />
            <input name="again" type="password" required autoComplete="new-password" placeholder="Re-enter new password" aria-label="Re-enter new password" className={input} />
            <div className="flex gap-2">
              <button disabled={busy} className={save}>
                {busy ? "Saving..." : "Save"}
              </button>
              <button type="button" onClick={() => setOpen(false)} className={cancel}>
                Cancel
              </button>
            </div>
          </form>
        ) : (
          <div className="flex items-center gap-5">
            <span aria-hidden>••••••••</span>
            <span className="sr-only">Password is set</span>
            <button type="button" onClick={() => { setMessage(undefined); setOpen(true); }} aria-label="Change password" className={pencil}>
              <Pencil size={16} strokeWidth={1.5} />
            </button>
          </div>
        )}
        {message && (
          <p role={message.ok ? "status" : "alert"} className={message.ok ? "text-sm text-[#0a7a3e]" : "text-sm text-[#b70404]"}>
            {message.text}
          </p>
        )}
      </div>
    </Field>
  );
}

/** DELETE /identity/me asks for the password again, so an open session alone cannot delete the account. */
function DeleteAccount() {
  const [open, setOpen] = useState(false);
  const [error, setError] = useState<string>();

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(undefined);
    try {
      await deleteAccount(String(new FormData(event.currentTarget).get("password")));
      // a full load: the logged-out app starts clean on the home page
      location.assign("/");
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  if (!open) {
    return (
      <button
        type="button"
        onClick={() => setOpen(true)}
        className="mt-11 inline-flex h-10 cursor-pointer items-center rounded-xl border border-brand px-6 text-sm text-brand hover:bg-lavender"
      >
        Delete My Account
      </button>
    );
  }

  return (
    <form onSubmit={submit} className="mt-11 flex flex-col gap-2">
      <p className="text-sm text-body">This removes your account for good. Enter your password to confirm.</p>
      <input name="password" type="password" required autoComplete="current-password" aria-label="Password" placeholder="Password" className={input} />
      {error && (
        <p role="alert" className="text-sm text-[#b70404]">
          {error}
        </p>
      )}
      <div className="flex gap-2">
        <button className="h-10 cursor-pointer rounded-xl bg-[#b70404] px-4 text-sm text-white hover:bg-[#8f0303]">Delete my account</button>
        <button type="button" onClick={() => setOpen(false)} className={cancel}>
          Cancel
        </button>
      </div>
    </form>
  );
}
