import { useState, type FormEvent } from "react";
import { ArrowRight, Mail } from "lucide-react";
import Blog from "./Blog";

export default function Newsletter() {
  const [email, setEmail] = useState("");
  const [subscribed, setSubscribed] = useState(false);

  // shortcut: no subscribe API yet, so this only confirms locally; post to the backend when it exists
  const subscribe = (event: FormEvent) => {
    event.preventDefault();
    setSubscribed(true);
    setEmail("");
  };

  return (
    <section className="mt-24 bg-paper">
      <div className="mx-auto flex max-w-[1264px] flex-col gap-12 px-4 pt-[76px] pb-[70px] lg:flex-row lg:gap-4">
        <form onSubmit={subscribe} className="lg:w-[296px] lg:shrink-0">
          <h2 className="text-2xl leading-[29px] text-ink">Subscribe our news letter</h2>
          <p className="mt-1 text-xs leading-4 text-body">For weekly later news and offers about music world, Join us here.</p>
          <label className="mt-[19px] flex h-12 items-center gap-2.5 rounded-xl border border-line px-4 focus-within:border-brand">
            <Mail size={18} strokeWidth={1.5} className="shrink-0 text-ink" />
            <input
              type="email"
              required
              value={email}
              onChange={(event) => {
                setEmail(event.target.value);
                setSubscribed(false);
              }}
              placeholder="Enter your email"
              aria-label="Email for the newsletter"
              className="min-w-0 flex-1 bg-transparent text-sm text-ink outline-none placeholder:text-body"
            />
          </label>
          <button
            type="submit"
            className="mt-3 inline-flex h-10 w-[140px] cursor-pointer items-center justify-center gap-2 rounded-[10px] bg-brand text-[15px] text-white hover:bg-[#2a2ea6]"
          >
            Subscribe
            <ArrowRight size={14} strokeWidth={1.75} />
          </button>
          {subscribed && (
            <p role="status" className="mt-3 text-sm text-brand">
              Thanks! You are subscribed.
            </p>
          )}
        </form>
        <Blog />
      </div>
    </section>
  );
}
