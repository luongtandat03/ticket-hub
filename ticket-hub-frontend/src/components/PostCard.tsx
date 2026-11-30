import { Link } from "react-router-dom";
import type { NewsItem } from "../data/landing";

/** Photo, title, excerpt and author of a blog post (home news row, blog grid, popular posts). */
export default function PostCard({ post, className = "w-[296px]" }: { post: NewsItem; className?: string }) {
  return (
    <article className={`relative shrink-0 ${className}`}>
      <img src={post.image} alt="" className="aspect-[296/170] w-full rounded-[10px] object-cover" />
      <h3 className="mt-3 truncate text-base leading-5 text-[#242b35]">
        {/* the link covers the whole card */}
        <Link to={`/blog/${post.id}`} className="after:absolute after:inset-0 hover:text-brand">
          {post.title}
        </Link>
      </h3>
      <p className="mt-0.5 line-clamp-3 text-sm leading-[17px] text-body">{post.excerpt}</p>
      <div className="mt-5 flex items-center gap-2">
        <img src={post.avatar} alt="" className="size-8 rounded-full object-cover" />
        <div>
          <p className="text-[11px] leading-4 text-ink">{post.author}</p>
          <p className="text-[10px] leading-3 text-body">
            {post.date}. {post.readMinutes} min
          </p>
        </div>
      </div>
    </article>
  );
}
