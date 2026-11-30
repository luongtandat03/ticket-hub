import { useEffect, useState } from "react";
import type { TicketListResponse } from "../../types/ticket.types.ts";
import { listTickets } from "./api.ts";
import { errorMessage } from "../../lib/api.ts";
import { Link } from "react-router-dom";

export default function TicketListPage() {
  const [tickets, setTickets] = useState<TicketListResponse>();
  const [error, setError] = useState<string>();

  useEffect(() => {
    let ignore = false;
    listTickets()
      .then((data) => !ignore && setTickets(data))
      .catch((e) => !ignore && setError(errorMessage(e)));

    return () => {
      ignore = true;
    };
  }, []);

  if (error) return <p role="alert">{error}</p>;
  if (!tickets) return <p>Loading...</p>;
  if (tickets.ticketList.length == 0) return <p>Not solding here.</p>;
  return (
    <ul>
      {tickets.ticketList.map((ticket) => (
        <li key={ticket.id}>
          <Link to={`/events/${ticket.id}`}>{ticket.name}</Link>
        </li>
      ))}
    </ul>
  );
}
