import { Link } from "react-router-dom";
import { cart } from "../cart";

/** Shown by the cart and checkout pages when there is nothing (left) to pay for. */
export default function CartNotice({ expired }: { expired: boolean }) {
  return (
    <div className="mt-16 text-center text-base text-body">
      <p>{expired ? "Your 10 minutes are up, so your seats were released." : "Your cart is empty."}</p>
      <Link
        to="/concerts"
        onClick={cart.clear}
        className="mt-6 inline-flex h-12 items-center rounded-xl bg-brand px-8 text-sm text-white hover:bg-[#1f2173]"
      >
        Find a concert
      </Link>
    </div>
  );
}
