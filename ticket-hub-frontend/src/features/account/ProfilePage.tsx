import { useEffect, useState, type ReactNode } from "react";
import { Link, useLocation } from "react-router-dom";
import { money } from "../booking/cart";
import { isPaid, orderLabel, useMyOrders, type MyOrderResponse } from "../orders/api";
import TicketQr from "../orders/TicketQr";
import { OrderStatus } from "../../types/order.types";
import { useMe } from "./api";
import AccountShell from "./components/AccountShell";

const STATUS = {
  [OrderStatus.PENDING]: "waiting for payment",
  [OrderStatus.PAID]: "paid",
  [OrderStatus.CANCELLED]: "cancelled",
};

const day = (iso: string) => new Date(iso).toLocaleDateString("en-GB", { day: "numeric", month: "long", year: "numeric" });

/** A paid order in the wallet; its QR code is loaded when it is opened. */
function WalletLine({ order }: { order: MyOrderResponse }) {
  const [open, setOpen] = useState(false);
  return (
    <div>
      <p className="flex flex-wrap items-baseline justify-between gap-2">
        <span>{orderLabel(order)}.</span>
        <button
          type="button"
          onClick={() => setOpen(!open)}
          aria-expanded={open}
          className="cursor-pointer text-brand hover:underline"
        >
          {open ? "Hide ticket" : "Show ticket"}
        </button>
      </p>
      {open && (
        <div className="mt-3 mb-2">
          <TicketQr orderNumber={order.orderNumber} />
        </div>
      )}
    </div>
  );
}

interface CardProps {
  id: string;
  title: string;
  /** newest first; the card shows the first line until "View all" is clicked */
  lines: ReactNode[];
  empty: string;
  more: string;
}

function SummaryCard({ id, title, lines, empty, more }: CardProps) {
  const [all, setAll] = useState(false);
  return (
    <section id={id} className="scroll-mt-6 rounded-2xl bg-paper px-6 pt-6 pb-7">
      <div className="flex items-baseline justify-between gap-4 border-b border-[#e6e6e6] pb-3">
        <h2 className="text-2xl text-ink">{title}</h2>
        {lines.length > 1 && (
          <button type="button" onClick={() => setAll(!all)} className="cursor-pointer text-sm text-ink hover:text-brand">
            {all ? "Show less" : more}
          </button>
        )}
      </div>
      <ul className="mt-3.5 space-y-1.5 text-sm text-body">
        {lines.length === 0 && <li>{empty}</li>}
        {(all ? lines : lines.slice(0, 1)).map((line, i) => (
          <li key={i}>{line}</li>
        ))}
      </ul>
    </section>
  );
}

/** "My Hub": what the user bought, paid and holds. */
export default function ProfilePage() {
  const { data: me } = useMe();
  const email = me?.email;
  const { hash } = useLocation();
  const { data: mine = [], isPending, isError } = useMyOrders();
  const paid = mine.filter(isPaid);
  // "no orders" only once the list is known
  const status = isPending ? "Loading..." : isError ? "Could not load your orders, please try again." : undefined;

  // the menu links to cards on this page; the router does not scroll to #hash by itself
  useEffect(() => {
    if (hash) document.getElementById(hash.slice(1))?.scrollIntoView({ behavior: "smooth" });
  }, [hash]);

  return (
    <AccountShell title="Profile">
      <div className="flex flex-col gap-10">
        <SummaryCard
          id="orders"
          title="Orders"
          lines={mine.map((order) => `${orderLabel(order)}: ${STATUS[order.status]}.`)}
          empty={status ?? "You have no orders yet."}
          more="View all orders"
        />
        <SummaryCard
          id="payments"
          title="Payments"
          lines={paid.map(
            (order) => `${money(order.totalAmount)} paid for ${order.eventName ?? order.orderNumber} on ${day(order.orderDate)}.`,
          )}
          empty={status ?? "No payments yet."}
          more="View payments"
        />
        <SummaryCard
          id="wallet"
          title="Ticketer Wallet"
          lines={paid.map((order) => <WalletLine key={order.orderNumber} order={order} />)}
          empty={status ?? "Your wallet is empty."}
          more="View Wallet"
        />
        <section className="rounded-2xl bg-paper px-6 pt-6 pb-7">
          <div className="flex items-baseline justify-between gap-4 border-b border-[#e6e6e6] pb-3">
            <h2 className="text-2xl text-ink">Contact Info</h2>
            <Link to="/account/settings" className="text-sm text-ink hover:text-brand">
              Change Password
            </Link>
          </div>
          <p className="mt-3.5 text-sm text-body">
            {email || (
              <>
                No email yet. <Link to="/account/settings" className="text-brand hover:underline">Add it in Settings</Link>
              </>
            )}
          </p>
        </section>
      </div>
    </AccountShell>
  );
}
