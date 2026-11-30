import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { PageResponse } from "../../types";
import { errorMessage } from "../../lib/api";
import { approveReview, getWaitingReviews, type WaitingReview } from "./api";

const KEY = ["admin-reviews"];

/** Admin: reviews stay hidden on the site until approved here. */
export default function ReviewQueue({ id }: { id?: string }) {
  const queryClient = useQueryClient();
  const reviews = useQuery({ queryKey: KEY, queryFn: getWaitingReviews });
  const approve = useMutation({
    mutationFn: approveReview,
    onSuccess: (_, reviewId) =>
      queryClient.setQueryData<PageResponse<WaitingReview>>(
        KEY,
        (page) =>
          page && {
            ...page,
            content: page.content.filter((review) => review.id !== reviewId),
          },
      ),
  });

  const items = reviews.data?.content ?? [];
  const empty = reviews.isPending
    ? "Loading reviews"
    : reviews.isError
      ? errorMessage(reviews.error)
      : "No reviews waiting";

  return (
    <section
      id={id}
      className="scroll-mt-6 rounded-2xl border border-neutral-900/8 bg-white p-5 sm:p-6"
    >
      <div className="flex items-baseline justify-between">
        <h2 className="text-base font-medium text-neutral-900">
          Reviews to approve
        </h2>
        {items.length > 0 && (
          <p className="text-[13px] text-neutral-500 tabular-nums">
            {items.length}
            {reviews.data?.hasMore ? "+" : ""} waiting
          </p>
        )}
      </div>

      {approve.isError && (
        <p role="alert" className="mt-3 text-[13px] text-red-600">
          {errorMessage(approve.error)}
        </p>
      )}

      {items.length === 0 ? (
        <p className="py-10 text-center text-sm text-neutral-500">{empty}</p>
      ) : (
        <ul className="mt-2">
          {items.map((review) => (
            <li
              key={review.id}
              className="flex flex-col gap-3 border-t border-neutral-900/8 py-4 first:border-t-0 sm:flex-row sm:items-start sm:gap-6"
            >
              <div className="sm:w-44 sm:shrink-0">
                <p className="text-sm font-medium text-neutral-900">
                  {review.name}
                </p>
                <p className="mt-0.5 text-[13px] text-neutral-500 tabular-nums">
                  {review.rating}/5 ·{" "}
                  {new Date(review.createdAt).toLocaleDateString("en-GB", {
                    day: "numeric",
                    month: "short",
                  })}
                </p>
              </div>
              <p className="flex-1 text-sm leading-[22px] text-neutral-600">
                {review.comment}
              </p>
              <button
                type="button"
                onClick={() => approve.mutate(review.id)}
                disabled={approve.isPending && approve.variables === review.id}
                className="h-8 shrink-0 cursor-pointer self-start rounded-lg border border-neutral-900/8 bg-neutral-100 px-3 text-[13px] text-neutral-900 transition-colors duration-150 hover:bg-neutral-200/70 disabled:cursor-default disabled:text-neutral-500"
              >
                {approve.isPending && approve.variables === review.id
                  ? "Approving"
                  : "Approve"}
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
