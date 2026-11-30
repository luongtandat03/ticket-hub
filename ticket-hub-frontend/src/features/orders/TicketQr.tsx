import { Download } from "lucide-react";
import { errorMessage } from "../../lib/api";
import { useTicketQr } from "./api";

/** The QR code shown at the gate, with a link to save it. Only paid orders of the caller have one. */
export default function TicketQr({ orderNumber }: { orderNumber: string }) {
  const { data: src, error, isPending } = useTicketQr(orderNumber);

  if (isPending) return <p aria-live="polite" className="text-sm text-body">Loading your ticket...</p>;
  if (error) return <p role="alert" className="text-sm text-[#b70404]">{errorMessage(error)}</p>;

  return (
    <div className="flex flex-col items-center gap-3">
      <img src={src} alt={`QR code of ticket ${orderNumber}`} className="size-60 rounded-xl bg-white p-2" />
      <a
        href={src}
        download={`ticket-${orderNumber}.png`}
        className="flex h-10 items-center gap-2 rounded-xl bg-brand px-5 text-sm text-white hover:bg-[#1f2173]"
      >
        <Download size={16} /> Download Ticket
      </a>
    </div>
  );
}
