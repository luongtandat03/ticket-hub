import { Share2 } from "lucide-react";
import { useMe } from "../account/api";
import { useMyOrders } from "../orders/api";
import TicketQr from "../orders/TicketQr";
import { money } from "./cart";
import BookingSteps from "./components/BookingSteps";
import TicketPass from "./components/TicketPass";

function Detail({ label, value }: { label: string; value: string }) {
  return (
    <p>
      <span className="text-xl text-ink">{label}: </span>
      <span className="text-base text-body">{value}</span>
    </p>
  );
}

const button = "flex h-14 cursor-pointer items-center gap-2 rounded-xl bg-brand px-8 text-sm text-white hover:bg-[#1f2173]";

/** Step 4, once VNPay confirmed the payment: what was bought, and the ticket with the QR code shown at the gate. */
export default function PaymentSuccessPage({ orderNumber }: { orderNumber: string }) {
  const { data: orders, isPending } = useMyOrders();
  const { data: me } = useMe();
  const order = orders?.find((o) => o.orderNumber === orderNumber);
  const concert = order?.eventName ?? "your concert";

  const share = () => {
    const text = `I'm going to ${concert}!`;
    // the share sheet on phones, otherwise copy the text
    (navigator.share ? navigator.share({ title: concert, text }) : navigator.clipboard.writeText(text)).catch(() => undefined);
  };

  return (
    <>
      <BookingSteps current={3} />
      <div className="mx-auto max-w-316 px-4 pt-[46px] pb-[110px]">
        <div className="text-center">
          <h1 className="text-[32px] leading-10 text-[#12825f]">Payment Successful!</h1>
          <p className="mt-1 text-sm text-body">You got your ticket. Download it here.</p>
        </div>

        <div className="mt-[90px] flex flex-col gap-16 lg:flex-row lg:justify-between">
          <div className="lg:w-[485px]">
            <section className="border-b border-[#e6e6e6] pb-10">
              <h2 className="text-2xl text-ink">Congratulations!</h2>
              <p className="mt-2.5 text-xl text-body">You've Successfully purchased the ticket for:</p>
              <p className="mt-[18px] text-xl text-ink">{isPending ? "Loading your order..." : `${concert}.`}</p>
            </section>
            {order && (
              <section className="space-y-3.5 border-b border-[#e6e6e6] py-10">
                <h2 className="mb-5 text-2xl text-ink">Item Details</h2>
                <Detail label="Item" value={`${concert}.`} />
                {order.ticketClass && <Detail label="Ticket class" value={order.ticketClass} />}
                <Detail label="Quantity" value={`${order.quantity} Ticket${order.quantity > 1 ? "s" : ""}`} />
                <Detail label="Amount" value={money(order.totalAmount)} />
                <Detail label="Order" value={order.orderNumber} />
              </section>
            )}
            {me && (
              <section className="space-y-3.5 border-b border-[#e6e6e6] py-10">
                <h2 className="mb-5 text-2xl text-ink">Customer details</h2>
                <Detail label="Account" value={me.username} />
                {me.email && <Detail label="Email" value={me.email} />}
              </section>
            )}
            <section className="pt-10">
              <p className="text-base text-ink">Thank you for choosing to buy from Ticketer!</p>
              <p className="mt-3 text-base text-body">Your tickets stay in your account, under Ticketer Wallet.</p>
            </section>
          </div>

          <div className="lg:w-[442px]">
            {order && (
              <TicketPass
                title={concert}
                image={order.imageUrl ?? ""}
                count={order.quantity}
                seats={order.seats}
                start={order.eventStart}
              />
            )}
            <div className="mt-[46px] flex flex-col items-center gap-4">
              <TicketQr orderNumber={orderNumber} />
              <button type="button" onClick={share} className={button}>
                <Share2 size={16} /> Share Ticket
              </button>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
