import { useState } from "react";
import { Link } from "react-router-dom";
import { ArrowUpRight, ChevronLeft, ChevronRight } from "lucide-react";
import { news, type NewsItem } from "../data/landing";
import PostCard from "./PostCard";
import { useCarousel } from "./useCarousel";

const VISIBLE = 3;
const arrow = "grid size-[22px] cursor-pointer place-items-center rounded-full border disabled:cursor-default";

/** News cards with prev/next and a scroll indicator (home page, "Popular Posts"). */
export default function Blog({ posts = news }: { posts?: NewsItem[] }) {
  const { ref, prev, next } = useCarousel(posts.length, false);
  const [progress, setProgress] = useState(0);

  const onScroll = () => {
    const el = ref.current;
    if (el) setProgress(el.scrollLeft / Math.max(1, el.scrollWidth - el.clientWidth));
  };

  const thumb = Math.min(1, VISIBLE / posts.length);

  return (
    <div className="min-w-0 flex-1">
      <div ref={ref} onScroll={onScroll} className="hide-scrollbar overflow-x-auto">
        <div className="flex w-max gap-4">
          {posts.map((post) => (
            <PostCard key={post.id} post={post} />
          ))}
        </div>
      </div>

      <div className="mt-[26px] flex items-center">
        <button type="button" onClick={prev} disabled={progress <= 0} aria-label="Previous news" className={`${arrow} border-ink text-ink disabled:border-hint disabled:text-hint`}>
          <ChevronLeft size={14} />
        </button>
        <button type="button" onClick={next} disabled={progress >= 0.99} aria-label="Next news" className={`${arrow} ml-1.5 border-ink text-ink disabled:border-hint disabled:text-hint`}>
          <ChevronRight size={14} />
        </button>
        <div className="relative ml-[18px] h-0.5 w-[228px] min-w-0 shrink bg-[#e2e2e2]">
          <div
            className="absolute inset-y-0 bg-[#b0b0b0]"
            style={{ width: `${thumb * 100}%`, left: `${progress * (1 - thumb) * 100}%` }}
          />
        </div>
        <Link to="/blog" className="mr-1 ml-auto flex shrink-0 items-center gap-2 pl-4 text-base whitespace-nowrap text-ink hover:text-brand">
          All News
          <ArrowUpRight size={18} strokeWidth={1.5} />
        </Link>
      </div>
    </div>
  );
}
