import { useState } from "react";
import SectionHeading from "../../components/SectionHeading";
import { errorMessage } from "../../lib/api";
import { useLoggedIn } from "../../lib/auth";
import AuthShell from "../auth/components/AuthShell";
import LoginForm from "../auth/components/LoginForm";
import { useCountDown } from "../orders/useCountDown";
import { bookHold, createPayment } from "./api";
import { cart, totals, useCart } from "./cart";
import BookingSteps from "./components/BookingSteps";
import CartNotice from "./components/CartNotice";
import HoldTimer from "./components/HoldTimer";
import PaymentForm from "./components/PaymentForm";
import PriceSummary from "./components/PriceSummary";
import TicketLine from "./components/TicketLine";

/** Step 3b: log in if needed, then turn the hold into an order and pay it on VNPay. */
export default function CheckoutPage() {
  const loggedIn = useLoggedIn();
  const { holdId, items, expiresAt, orderNumber } = useCart();
  const left = useCountDown(expiresAt);
  const [error, setError] = useState<string>();

  if (!loggedIn) {
    return (
      <>
        <BookingSteps current={2} />
        <div className="mx-auto max-w-316 px-4 pt-[46px] pb-[70px]">
          <SectionHeading as="h1" title="Log In" subtitle="Log in to continue your reservation." />
          <p className="mt-[54px] mb-[42px] text-xl text-ink">You need to log in in order to complete your reservation.</p>
          <AuthShell title="Welcome Back" subtitle="Access your personal account by logging in" muted>
            {/* useLoggedIn re-renders this page (and the header) once the login succeeds */}
            <LoginForm />
          </AuthShell>
        </div>
      </>
    );
  }

  const pay = async (discountCode?: string) => {
    setError(undefined);
    try {
      // the hold becomes an order once; paying again after an error reuses that order
      const number = orderNumber ?? (await bookHold(holdId)).orderNumber;
      cart.setOrder(number);
      const url = await createPayment(number, discountCode);
      // the payment result page reads it when VNPay sends the buyer back
      sessionStorage.setItem("paying-order", number);
      cart.clear();
      location.assign(url);
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <>
      <BookingSteps current={2} />
      <div className="mx-auto max-w-316 px-4 pt-[46px] pb-[90px]">
        <SectionHeading as="h1" title="Checkout" subtitle="Fill Out Necessary Information here." />
        {items.length === 0 || left === 0 ? (
          <CartNotice expired={items.length > 0} />
        ) : (
          <>
            <HoldTimer seconds={left} />
            <div className="mt-[90px] grid gap-16 lg:grid-cols-[minmax(0,566px)_minmax(0,469px)] lg:justify-between">
              <section>
                <h2 className="text-2xl text-ink">Your Ticket List</h2>
                <ul className="mt-9 divide-y divide-[#e6e6e6] border-b border-[#e6e6e6]">
                  {items.map((item) => (
                    <TicketLine key={item.id} item={item} />
                  ))}
                </ul>
                <PriceSummary items={items} />
              </section>
              <section>
                <h2 className="text-2xl text-ink">Payment Details</h2>
                <PaymentForm total={totals(items).total} onPay={pay} error={error} />
              </section>
            </div>
          </>
        )}
      </div>
    </>
  );
}
