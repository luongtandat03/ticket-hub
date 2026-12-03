import { Star } from "lucide-react";
import type { ReviewItem } from "../features/reviews/api";

/** "02 July 2024" */
const day = (iso: string) => new Date(iso).toLocaleDateString("en-GB", { day: "2-digit", month: "long", year: "numeric" });

export default function ReviewCard({ review }: { review: ReviewItem }) {
  return (
    <article className="flex min-h-[308px] w-[min(400px,calc(100vw-48px))] shrink-0 flex-col rounded-2xl border border-[#efefef] bg-white pt-[30px] pr-5 pb-2 pl-6">
      <img src="/images/landing/icons/quote.png" alt="" className="h-[29px] w-[33px]" />
      <p className="mt-[22px] text-base leading-6 text-ink">
        {review.comment}
        <br />
        Date of experience: {day(review.createdAt)}
      </p>
      <div className="mt-auto flex items-center gap-2 pt-8 pb-4">
        {/* reviews have no photo: the first letter of the name */}
        <div className="grid size-10 place-items-center rounded-full bg-lavender text-base text-brand uppercase">
          {review.name.charAt(0)}
        </div>
        <div className="text-xs leading-[15px]">
          <p className="font-medium text-[#252525]">{review.name}</p>
          <p className="mt-1 flex gap-0.5" aria-label={`${review.rating} of 5 stars`}>
            {[1, 2, 3, 4, 5].map((n) => (
              <Star key={n} size={12} strokeWidth={1.25} className={`text-ink ${n <= review.rating ? "fill-[#ffe81a]" : ""}`} />
            ))}
          </p>
        </div>
      </div>
    </article>
  );
}
