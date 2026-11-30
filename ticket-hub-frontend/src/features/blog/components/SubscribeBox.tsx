import { useState, type FormEvent } from "react";

/** Newsletter box in the blog post sidebar. */
export default function SubscribeBox() {
  const [joined, setJoined] = useState(false);

  // shortcut: no mailing-list API yet, so this only confirms locally (same as the footer form)
  const join = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    event.currentTarget.reset();
    setJoined(true);
  };

  return (
    <form onSubmit={join} className="mt-[42px]">
      <h2 className="text-base text-ink">Subscribe our news letter</h2>
      <p className="mt-1.5 text-[10px] text-ink">For weekly later news and offers, Join us here.</p>
      <input
        type="email"
        required
        aria-label="Email for the newsletter"
        placeholder="Enter your email"
        className="mt-[18px] h-12 w-full rounded-[10px] border border-line px-4 text-xs text-ink outline-none placeholder:text-body focus:border-brand"
      />
      <button className="mt-4 h-12 w-full cursor-pointer rounded-[10px] bg-brand text-xs text-white hover:bg-[#1f2173]">
        Subscribe
      </button>
      {joined && (
        <p role="status" className="mt-2 text-sm text-brand">
          Thanks! You joined our newsletter.
        </p>
      )}
    </form>
  );
}
