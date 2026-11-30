import { Link } from "react-router-dom";
import { Trash2 } from "lucide-react";
import { showLabel } from "../../../data/events";
import { money, type CartItem } from "../cart";

interface Props {
  item: CartItem;
  onRemove?: () => void;
  /** shows an "Edit" link (cart page) */
  editTo?: string;
}

/** One seat in the seat page, cart and checkout lists. */
export default function TicketLine({ item, onRemove, editTo }: Props) {
  return (
    <li className="flex gap-3.5 py-9 first:pt-0">
      <img src={item.image} alt="" className="h-[141px] w-[150px] shrink-0 rounded-lg object-cover" />
      <div className="min-w-0 flex-1">
        <h3 className="text-[22px] leading-7 text-ink">{item.title}</h3>
        <p className="mt-3 text-[15px] text-body">
          {showLabel(item.date)} . {item.ticketClass} Ticket
        </p>
        <p className="mt-2.5 text-[15px] text-ink">
          Section {item.section}, Row {item.row}, Seat {item.seat}
        </p>
        <p className="mt-2.5 text-[15px] text-ink">Price {money(item.price)}</p>
      </div>
      <div className="flex shrink-0 items-start gap-9">
        {editTo && (
          <Link to={editTo} className="text-[15px] text-navy hover:text-brand">
            Edit
          </Link>
        )}
        {onRemove && (
          <button
            type="button"
            onClick={onRemove}
            aria-label={`Remove seat ${item.seat}`}
            className="cursor-pointer text-ink hover:text-[#e70404]"
          >
            <Trash2 size={20} strokeWidth={1.5} />
          </button>
        )}
      </div>
    </li>
  );
}
