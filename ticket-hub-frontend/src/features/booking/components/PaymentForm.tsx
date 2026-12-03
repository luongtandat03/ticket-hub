import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link } from "react-router-dom";
import { z } from "zod";
import TextField from "../../../components/form/TextField";
import { errorMessage } from "../../../lib/api";
import { checkDiscount, type DiscountQuote } from "../api";
import { money } from "../cart";

const paymentSchema = z
  .object({
    discountCode: z.string(),
    agree: z.boolean(),
  })
  .superRefine((values, ctx) => {
    if (!values.agree) ctx.addIssue({ code: "custom", path: ["agree"], message: "Please accept the Privacy Policy" });
  });

type PaymentValues = z.infer<typeof paymentSchema>;

interface Props {
  total: number;
  /** books the seats and leaves for VNPay with the discount code, if any; the button stays disabled until it settles */
  onPay: (discountCode?: string) => Promise<void>;
  error?: string;
}

/** "Payment Details" column of the checkout. The card is entered on VNPay's page, never here. */
export default function PaymentForm({ total, onPay, error }: Props) {
  const [quote, setQuote] = useState<DiscountQuote>();
  const {
    register: field,
    handleSubmit,
    getValues,
    setError,
    clearErrors,
    formState: { errors, isSubmitting },
  } = useForm<PaymentValues>({
    resolver: zodResolver(paymentSchema),
    defaultValues: { discountCode: "", agree: false },
  });

  /** asks the backend what the code takes off; a refused code becomes the field's error */
  const checkCode = async () => {
    const code = getValues("discountCode").trim();
    setQuote(undefined);
    clearErrors("discountCode");
    if (!code) return true;
    try {
      setQuote(await checkDiscount(code, total));
      return true;
    } catch (err) {
      setError("discountCode", { message: errorMessage(err) });
      return false;
    }
  };

  const pay = async ({ discountCode }: PaymentValues) => {
    // checked again on Pay: the code may have changed, or run out, since it was typed
    if (await checkCode()) await onPay(discountCode.trim() || undefined);
  };

  return (
    <form onSubmit={handleSubmit(pay)} noValidate className="mt-[42px]">
      <p className="border-b border-[#e6e6e6] pb-[38px] text-base text-ink">
        Payment method: <span className="font-medium">VNPay</span>
        <span className="mt-2 block text-sm text-body">
          You will enter your card or bank details on VNPay’s secure page.
        </span>
      </p>

      <div className="mt-[52px] flex flex-col gap-[30px]">
        <TextField
          label="Discount Code"
          {...field("discountCode", { onBlur: checkCode })}
          placeholder="Enter discount code"
          error={errors.discountCode?.message}
        />
      </div>
      {quote && (
        <p role="status" className="mt-2 text-sm text-brand">
          {quote.code}: {quote.percentOff}% off, you save {money(quote.discount)}
        </p>
      )}

      <label className="mt-[70px] flex cursor-pointer items-center gap-2.5 text-base text-ink">
        <input type="checkbox" {...field("agree")} className="size-5 accent-brand" />
        <span>
          By clicking this, I agree to Ticketer{" "}
          <Link to="/privacy" className="text-brand hover:underline">
            Privacy Policy
          </Link>
        </span>
      </label>
      {errors.agree && (
        <p role="alert" className="mt-2 text-sm text-[#e70404]">
          {errors.agree.message}
        </p>
      )}
      {error && (
        <p role="alert" className="mt-2 text-sm text-[#e70404]">
          {error}
        </p>
      )}

      <button
        disabled={isSubmitting}
        className="mt-[18px] h-[52px] w-full cursor-pointer rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173] disabled:opacity-60"
      >
        {isSubmitting ? "Opening VNPay..." : `Pay ${money(quote?.total ?? total)}`}
      </button>
    </form>
  );
}
