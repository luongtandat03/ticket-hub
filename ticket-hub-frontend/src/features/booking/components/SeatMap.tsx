import { useState } from "react";
import { Minus, Plus } from "lucide-react";
import type { SeatResponse } from "../api";
import { money } from "../cart";

const COLOR = {
  available: "text-[#c2c3ec] hover:text-frame",
  reserved: "text-dash",
  selected: "text-[#fb4f4f]",
};

export function SeatIcon({ className }: { className: string }) {
  return (
    <svg viewBox="0 0 30 21" aria-hidden className={`h-[21px] w-[30px] ${className}`}>
      <path
        fill="currentColor"
        d="M5 0h20a3 3 0 0 1 3 3v5.5a2.5 2.5 0 0 1 2 2.45V18a3 3 0 0 1-3 3H3a3 3 0 0 1-3-3v-7.05A2.5 2.5 0 0 1 2 8.5V3a3 3 0 0 1 3-3Z"
      />
      <path fill="none" stroke="#fff" strokeOpacity=".8" strokeWidth="1.5" d="M6 11v5.5h18V11" />
    </svg>
  );
}

/** Seats of each section, row by row; the backend sends them sorted by section, row and number. */
function bySection(seats: SeatResponse[]) {
  const sections = new Map<string, Map<string, SeatResponse[]>>();
  for (const seat of seats) {
    const rows = sections.get(seat.section) ?? new Map<string, SeatResponse[]>();
    rows.set(seat.row, [...(rows.get(seat.row) ?? []), seat]);
    sections.set(seat.section, rows);
  }
  return [...sections].map(([section, rows]) => ({ section, rows: [...rows.values()] }));
}

interface BlockProps {
  section: string;
  rows: SeatResponse[][];
  isSelected: (seat: SeatResponse) => boolean;
  onToggle: (seat: SeatResponse) => void;
}

function Block({ section, rows, isSelected, onToggle }: BlockProps) {
  return (
    <div className="flex flex-col items-center">
      <div className="flex flex-col items-center gap-[13px]">
        {rows.map((row) => (
          <div key={row[0].row} className="flex items-center gap-3">
            <span className="w-5 text-right text-xs text-hint">{row[0].row}</span>
            {row.map((seat) => {
              const selected = isSelected(seat);
              const reserved = seat.state === "RESERVED";
              return (
                <button
                  key={seat.id}
                  type="button"
                  disabled={reserved}
                  onClick={() => onToggle(seat)}
                  aria-pressed={selected}
                  aria-label={`Section ${seat.section} row ${seat.row} seat ${seat.number}, ${seat.ticketClass} ${money(seat.price)}${reserved ? ", taken" : ""}`}
                  className="cursor-pointer disabled:cursor-not-allowed"
                >
                  <SeatIcon className={reserved ? COLOR.reserved : selected ? COLOR.selected : COLOR.available} />
                </button>
              );
            })}
          </div>
        ))}
      </div>
      <p className="mt-6 text-lg text-body">Section {section}</p>
    </div>
  );
}

interface Props {
  seats: SeatResponse[];
  /** ids of the picked seats */
  selected: Set<string>;
  onToggle: (seat: SeatResponse) => void;
}

/** Stage, one block per section (a line per row), zoom buttons and the colour legend. */
export default function SeatMap({ seats, selected, onToggle }: Props) {
  const [zoom, setZoom] = useState(1);
  const blockProps = { isSelected: (seat: SeatResponse) => selected.has(seat.id), onToggle };

  return (
    <div className="mt-[104px]">
      {/* wide maps: phones scroll it sideways or zoom out */}
      <div className="overflow-x-auto pb-2">
        <div className="mx-auto w-fit" style={{ zoom }}>
          <div className="mx-auto grid h-[81px] w-[607px] place-items-center rounded-lg bg-[#f3f3f3] text-lg text-body">Stage</div>
          <div className="mt-[60px] flex max-w-[1232px] flex-wrap items-start justify-center gap-x-[66px] gap-y-10">
            {bySection(seats).map(({ section, rows }) => (
              <Block key={section} section={section} rows={rows} {...blockProps} />
            ))}
          </div>
        </div>
      </div>

      <div className="mt-8 flex justify-center gap-1.5">
        <button
          type="button"
          onClick={() => setZoom((z) => z + 0.2)}
          disabled={zoom >= 1.4}
          aria-label="Zoom in"
          className="grid size-[30px] cursor-pointer place-items-center border border-line text-body disabled:opacity-40"
        >
          <Plus size={16} strokeWidth={1.5} />
        </button>
        <button
          type="button"
          onClick={() => setZoom((z) => z - 0.2)}
          disabled={zoom <= 0.61}
          aria-label="Zoom out"
          className="grid size-[30px] cursor-pointer place-items-center border border-line text-body disabled:opacity-40"
        >
          <Minus size={16} strokeWidth={1.5} />
        </button>
      </div>

      <ul className="mt-[58px] flex flex-wrap justify-center gap-x-[62px] gap-y-3 text-lg text-ink">
        <li className="flex items-center gap-2.5">
          <SeatIcon className={COLOR.available} /> Available
        </li>
        <li className="flex items-center gap-2.5">
          <SeatIcon className={COLOR.reserved} /> Reserved
        </li>
        <li className="flex items-center gap-2.5">
          <SeatIcon className={COLOR.selected} /> Selected
        </li>
      </ul>
    </div>
  );
}
