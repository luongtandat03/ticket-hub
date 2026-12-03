import { useRef } from "react";
import { Link } from "react-router-dom";
import { Pencil, Star } from "lucide-react";
import { useReviews, type ReviewItem } from "../features/reviews/api";
import ReviewCard from "./ReviewCard";
import ReviewDialog from "./ReviewDialog";
import SectionHeading from "./SectionHeading";
import { useCarousel } from "./useCarousel";

function ReviewRow({ reviews }: { reviews: ReviewItem[] }) {
  const { ref } = useCarousel(reviews.length);

  return (
    <div
      ref={ref}
      className="hide-scrollbar overflow-x-auto md:mask-[linear-gradient(to_right,transparent,#000_120px,#000_calc(100%-120px),transparent)]"
    >
      <div className="mx-auto flex w-max gap-4 px-4">
        {reviews.map((review) => (
          <ReviewCard key={review.id} review={review} />
        ))}
      </div>
    </div>
  );
}

export default function Testimonials() {
  const reviewDialog = useRef<HTMLDialogElement>(null);
  // the 9 newest approved reviews, in two rows like the design
  const reviews = useReviews(9).data?.pages[0]?.content ?? [];
  const rows = [reviews.slice(0, 5), reviews.slice(5)].filter((row) => row.length > 0);

  return (
    <section className="pt-[95px]">
      <SectionHeading
        title="What People Think About Us"
        subtitle={
          <>
            Words of praise from others about our presence.
            <br />
            You can read and also write about us here.
          </>
        }
      />
      <div className="mt-[42px] flex flex-col gap-8">
        {rows.map((row) => (
          <ReviewRow key={row[0].id} reviews={row} />
        ))}
      </div>
      <div className="mt-10 flex justify-center gap-4 px-4">
        <Link
          to="/reviews"
          className="flex h-12 w-[192px] items-center justify-center gap-2 rounded-xl border border-brand text-[15px] text-brand hover:bg-lavender"
        >
          <Star size={16} strokeWidth={1.5} />
          Read All Review
        </Link>
        <button
          type="button"
          onClick={() => reviewDialog.current?.showModal()}
          className="flex h-12 w-[192px] cursor-pointer items-center justify-center gap-2 rounded-xl bg-brand text-[15px] text-white hover:bg-[#2a2ea6]"
        >
          <Pencil size={16} strokeWidth={1.5} />
          Leave a comment
        </button>
      </div>
      <ReviewDialog ref={reviewDialog} />
    </section>
  );
}
