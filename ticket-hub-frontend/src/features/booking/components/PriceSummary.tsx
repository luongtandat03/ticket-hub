import { money, totals, type CartItem } from "../cart";

/** Subtotal, service fees and total under a ticket list. */
export default function PriceSummary({ items }: { items: CartItem[] }) {
  const { subtotal, fees, total } = totals(items);
  return (
    <div className="text-ink">
      <dl className="space-y-2 border-b border-[#e6e6e6] py-9 text-lg">
        <div className="flex justify-between">
          <dt>Subtotal</dt>
          <dd>{money(subtotal)}</dd>
        </div>
        {/* the backend charges no fee today; the row comes back if it does */}
        {fees > 0 && (
          <div className="flex justify-between">
            <dt>Service Fees</dt>
            <dd>{money(fees)}</dd>
          </div>
        )}
      </dl>
      <p className="flex justify-between pt-9 text-xl">
        <span>
          Total{" "}
          <span className="text-body">
            ({items.length} item{items.length > 1 ? "s" : ""})
          </span>
        </span>
        <span>{money(total)}</span>
      </p>
    </div>
  );
}
