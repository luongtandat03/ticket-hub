import { useState } from "react";
import { CircleChevronDown, CircleChevronUp } from "lucide-react";

/** Question rows that open one answer at a time (home page FAQ, FAQ page). */
export default function FaqList({ items }: { items: { question: string; answer: string }[] }) {
  const [open, setOpen] = useState(0);

  return (
    <div>
      {items.map((faq, i) => {
        const expanded = open === i;
        return (
          <div key={faq.question} className={i ? "border-t border-[#e7e7e7] pt-10 pb-6" : "pb-6"}>
            <button
              type="button"
              onClick={() => setOpen(expanded ? -1 : i)}
              aria-expanded={expanded}
              aria-controls={`faq-${i}`}
              className="flex w-full cursor-pointer items-start gap-2.5 text-left text-lg leading-[22px] text-ink"
            >
              <span className="flex-1">{faq.question}</span>
              {expanded ? (
                <CircleChevronUp size={22} strokeWidth={1.25} className="shrink-0 text-body" />
              ) : (
                <CircleChevronDown size={22} strokeWidth={1.25} className="shrink-0 text-body" />
              )}
            </button>
            {expanded && (
              <p id={`faq-${i}`} className="mt-[9px] text-sm leading-[18px] text-body">
                {faq.answer}
              </p>
            )}
          </div>
        );
      })}
    </div>
  );
}
