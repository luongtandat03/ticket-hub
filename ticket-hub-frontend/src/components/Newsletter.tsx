import { ArrowRight, Mail } from "lucide-react";
import { usePosts } from "../features/blog/api";
import { useNewsletter } from "../lib/newsletter";
import Blog from "./Blog";

export default function Newsletter() {
  const newsletter = useNewsletter();
  // the news row shows the latest posts of the blog
  const latest = usePosts("", "", 6);
  const posts = latest.data?.pages[0]?.content ?? [];

  return (
    <section className="mt-24 bg-paper">
      <div className="mx-auto flex max-w-[1264px] flex-col gap-12 px-4 pt-[76px] pb-[70px] lg:flex-row lg:gap-4">
        <form onSubmit={newsletter.submit} className="lg:w-[296px] lg:shrink-0">
          <h2 className="text-2xl leading-[29px] text-ink">Subscribe our news letter</h2>
          <p className="mt-1 text-xs leading-4 text-body">For weekly later news and offers about music world, Join us here.</p>
          <label className="mt-[19px] flex h-12 items-center gap-2.5 rounded-xl border border-line px-4 focus-within:border-brand">
            <Mail size={18} strokeWidth={1.5} className="shrink-0 text-ink" />
            <input
              type="email"
              required
              value={newsletter.email}
              onChange={(event) => newsletter.change(event.target.value)}
              placeholder="Enter your email"
              aria-label="Email for the newsletter"
              className="min-w-0 flex-1 bg-transparent text-sm text-ink outline-none placeholder:text-body"
            />
          </label>
          <button
            type="submit"
            disabled={newsletter.sending}
            className="mt-3 inline-flex h-10 w-[140px] cursor-pointer items-center justify-center gap-2 rounded-[10px] bg-brand text-[15px] text-white hover:bg-[#2a2ea6] disabled:opacity-60"
          >
            Subscribe
            <ArrowRight size={14} strokeWidth={1.75} />
          </button>
          {newsletter.joined && (
            <p role="status" className="mt-3 text-sm text-brand">
              Thanks! You are subscribed.
            </p>
          )}
          {newsletter.error && (
            <p role="alert" className="mt-3 text-sm text-[#b70404]">
              {newsletter.error}
            </p>
          )}
        </form>
        {posts.length > 0 && <Blog posts={posts} />}
      </div>
    </section>
  );
}
