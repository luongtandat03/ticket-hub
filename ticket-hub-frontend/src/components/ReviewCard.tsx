import type { Review } from "../data/landing";

export default function ReviewCard({ review }: { review: Review }) {
  return (
    <article className="flex min-h-[308px] w-[min(400px,calc(100vw-48px))] shrink-0 flex-col rounded-2xl border border-[#efefef] bg-white pt-[30px] pr-5 pb-2 pl-6">
      <img src="/images/landing/icons/quote.png" alt="" className="h-[29px] w-[33px]" />
      <p className="mt-[22px] text-base leading-6 text-ink">
        {review.text}
        <br />
        Date of experience: {review.experienced}
      </p>
      <div className="mt-8 flex items-center gap-2">
        <img src={review.avatar} alt="" className="size-10 rounded-full object-cover" />
        <div className="text-xs leading-[15px]">
          <p className="font-medium text-[#252525]">{review.name}</p>
          <p className="text-line">{review.location}</p>
        </div>
      </div>
    </article>
  );
}
