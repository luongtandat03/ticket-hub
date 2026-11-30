// Show time labels for the booking pages; the shows themselves come from the backend (GET /ticket/{id}/shows).
const fmt = (iso: string, options: Intl.DateTimeFormatOptions) => new Date(iso).toLocaleString("en-US", options);

/** Pieces of a show time for the date block: 03 / June / SUN / 08:00 / PM */
export function showParts(iso: string) {
  // newer browsers put a narrow no-break space before AM/PM, so split on any space
  const [time, period] = fmt(iso, { hour: "2-digit", minute: "2-digit" }).split(/\s/);
  return {
    day: fmt(iso, { day: "2-digit" }),
    month: fmt(iso, { month: "long" }),
    weekday: fmt(iso, { weekday: "short" }).toUpperCase(),
    time,
    period,
  };
}

/** "June 04, Mon. 08:00 pm" */
export function showLabel(iso: string) {
  const { day, month, time, period } = showParts(iso);
  return `${month} ${day}, ${fmt(iso, { weekday: "short" })}. ${time} ${period.toLowerCase()}`;
}
