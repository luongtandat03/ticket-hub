import { useState } from "react";
import { Link } from "react-router-dom";
import SectionHeading from "../../components/SectionHeading";
import { errorMessage } from "../../lib/api";
import { useCountDown } from "../orders/useCountDown";
import { cart, describe, useCart } from "./cart";
import BookingSteps from "./components/BookingSteps";
import CartNotice from "./components/CartNotice";
import HoldTimer from "./components/HoldTimer";
import PriceSummary from "./components/PriceSummary";
import TicketLine from "./components/TicketLine";

/** Step 3a: the held seats, with the time left before the hold runs out. */
export default function CartPage() {
  const { items, expiresAt } = useCart();
  const left = useCountDown(expiresAt);
  const [error, setError] = useState<string>();

  const remove = (id: string) => {
    setError(undefined);
    cart.remove(id).catch((err) => setError(errorMessage(err)));
  };

  return (
    <>
      <BookingSteps current={2} />
      <div className="mx-auto max-w-316 px-4 pt-[46px] pb-[86px]">
        <SectionHeading as="h1" title="Cart" subtitle="You can view and check your cart here" />
        {items.length === 0 || left === 0 ? (
          <CartNotice expired={items.length > 0} />
        ) : (
          <>
            <HoldTimer seconds={left} />
            <h2 className="mt-[70px] text-2xl text-ink">Your Tickets List</h2>
            <ul className="mt-[52px] divide-y divide-[#e6e6e6] border-b border-[#e6e6e6]">
              {items.map((item) => (
                <TicketLine
                  key={item.id}
                  item={item}
                  editTo={`/concerts/${item.concertId}/shows/${item.showId}`}
                  onRemove={() => remove(item.id)}
                />
              ))}
            </ul>
            {error && (
              <p role="alert" className="mt-4 text-sm text-[#b70404]">
                {error}
              </p>
            )}

            <h2 className="mt-[50px] text-2xl text-ink">Order Summary</h2>
            {describe(items).map((line) => (
              <p key={line} className="mt-6 text-lg text-ink">
                {line}
              </p>
            ))}
            <PriceSummary items={items} />

            <div className="mx-auto mt-[70px] flex max-w-180 flex-col gap-4 sm:flex-row">
              <Link
                to="/checkout"
                className="flex h-[50px] flex-1 items-center justify-center rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173]"
              >
                Checkout Now
              </Link>
            </div>
          </>
        )}
      </div>
    </>
  );
}
