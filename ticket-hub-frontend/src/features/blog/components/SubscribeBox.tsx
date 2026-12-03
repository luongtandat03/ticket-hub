import { useNewsletter } from "../../../lib/newsletter";

/** Newsletter box in the blog post sidebar. */
export default function SubscribeBox() {
  const newsletter = useNewsletter();

  return (
    <form onSubmit={newsletter.submit} className="mt-[42px]">
      <h2 className="text-base text-ink">Subscribe our news letter</h2>
      <p className="mt-1.5 text-[10px] text-ink">For weekly later news and offers, Join us here.</p>
      <input
        type="email"
        required
        value={newsletter.email}
        onChange={(event) => newsletter.change(event.target.value)}
        aria-label="Email for the newsletter"
        placeholder="Enter your email"
        className="mt-[18px] h-12 w-full rounded-[10px] border border-line px-4 text-xs text-ink outline-none placeholder:text-body focus:border-brand"
      />
      <button
        disabled={newsletter.sending}
        className="mt-4 h-12 w-full cursor-pointer rounded-[10px] bg-brand text-xs text-white hover:bg-[#1f2173] disabled:opacity-60"
      >
        Subscribe
      </button>
      {newsletter.joined && (
        <p role="status" className="mt-2 text-sm text-brand">
          Thanks! You joined our newsletter.
        </p>
      )}
      {newsletter.error && (
        <p role="alert" className="mt-2 text-sm text-[#b70404]">
          {newsletter.error}
        </p>
      )}
    </form>
  );
}
