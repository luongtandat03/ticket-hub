import { useState, type Ref } from "react";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Star, X } from "lucide-react";
import { z } from "zod";
import { submitReview } from "../features/reviews/api";
import { errorMessage } from "../lib/api";
import TextField from "./form/TextField";

const reviewSchema = z.object({
  rating: z.number().min(1, "Please choose a rating"),
  name: z.string().trim().min(1, "Please enter your name"),
  email: z.email("Enter a valid email address"),
  comment: z.string().trim().min(5, "Tell us a little more"),
});
type ReviewValues = z.infer<typeof reviewSchema>;

const error = "mt-2 text-sm text-[#b70404]";

/** "Leave a comment for us!" modal (home page); open it with `ref.current.showModal()`. */
export default function ReviewDialog({ ref }: { ref: Ref<HTMLDialogElement> }) {
  const [sent, setSent] = useState(false);
  const [serverError, setServerError] = useState<string>();
  const {
    register: field,
    handleSubmit,
    setValue,
    reset,
    control,
    formState: { errors, isSubmitting },
  } = useForm<ReviewValues>({
    resolver: zodResolver(reviewSchema),
    defaultValues: { rating: 0, name: "", email: "", comment: "" },
  });
  const rating = useWatch({ control, name: "rating" });

  const send = async (values: ReviewValues) => {
    setServerError(undefined);
    try {
      await submitReview(values);
      setSent(true);
    } catch (err) {
      setServerError(errorMessage(err));
    }
  };

  return (
    <dialog
      ref={ref}
      onClose={() => {
        setSent(false);
        setServerError(undefined);
        reset();
      }}
      onClick={(event) => {
        // a click on the dark backdrop lands on the dialog element itself
        if (event.target === event.currentTarget) event.currentTarget.close();
      }}
      className="m-auto max-w-[calc(100%-2rem)] bg-transparent p-0 backdrop:bg-[#0b0d2c]/70"
    >
      <div className={`relative bg-white px-6 ${sent ? "grid h-51.5 w-100 max-w-full place-items-center" : "w-134 max-w-full pt-18 pb-15"}`}>
        <button
          type="button"
          onClick={(event) => event.currentTarget.closest("dialog")?.close()}
          aria-label="Close"
          className="absolute top-4 right-4 cursor-pointer text-body hover:text-ink"
        >
          <X size={20} strokeWidth={1.5} />
        </button>

        {sent ? (
          <div role="status" className="text-center">
            <Star size={36} strokeWidth={1.25} className="mx-auto fill-[#1abd8c] text-ink" />
            <p className="mt-3 w-58 text-base text-ink">Thank you for submitting your review</p>
            <p className="mt-1 w-58 text-sm text-body">It shows here once we have read it.</p>
          </div>
        ) : (
          <form onSubmit={handleSubmit(send)} noValidate className="mx-auto max-w-74">
            <h2 className="text-center text-2xl text-ink">Leave a comment for us!</h2>
            <p className="mt-5 text-center text-base text-body">How would you rate us?</p>
            <div role="radiogroup" aria-label="Rating" className="mt-3 flex justify-center gap-0.5">
              {[1, 2, 3, 4, 5].map((n) => (
                <button
                  key={n}
                  type="button"
                  role="radio"
                  aria-checked={rating === n}
                  aria-label={`${n} star${n > 1 ? "s" : ""}`}
                  onClick={() => setValue("rating", n, { shouldValidate: true })}
                  className="cursor-pointer"
                >
                  <Star size={26} strokeWidth={1.25} className={`text-ink ${n <= rating ? "fill-[#ffe81a]" : ""}`} />
                </button>
              ))}
            </div>
            {errors.rating && <p className={`${error} text-center`}>{errors.rating.message}</p>}

            <TextField label="Full Name" {...field("name")} autoComplete="name" error={errors.name?.message} className="mt-6" />
            <TextField label="Email" type="email" {...field("email")} autoComplete="email" error={errors.email?.message} className="mt-6" />
            <label htmlFor="review-comment" className="mt-6 block text-base text-ink">
              Leave a comment
            </label>
            <textarea
              id="review-comment"
              {...field("comment")}
              rows={5}
              aria-invalid={!!errors.comment}
              className={`mt-2.5 w-full resize-none rounded-xl border bg-white px-4 py-3 text-sm text-ink outline-none focus:border-brand ${
                errors.comment ? "border-[#b70404]" : "border-line"
              }`}
            />
            {errors.comment && <p className={error}>{errors.comment.message}</p>}
            {serverError && (
              <p role="alert" className={error}>
                {serverError}
              </p>
            )}
            <button
              disabled={isSubmitting}
              className="mt-6 h-10 w-full cursor-pointer rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173] disabled:opacity-60"
            >
              {isSubmitting ? "Sending..." : "Send"}
            </button>
          </form>
        )}
      </div>
    </dialog>
  );
}
