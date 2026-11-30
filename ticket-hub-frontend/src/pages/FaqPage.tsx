import { useState } from "react";
import { ArrowDown, Mail, Phone } from "lucide-react";
import { faqs } from "../data/landing";
import FaqList from "../components/FaqList";
import SectionHeading from "../components/SectionHeading";

const SHOWN = 5;
const contact = "flex items-center gap-3 text-lg text-ink hover:text-brand";
const iconBox = "grid size-10 shrink-0 place-items-center rounded-lg bg-[#e7e7e7]";

export default function FaqPage() {
  const [showAll, setShowAll] = useState(false);

  return (
    <>
      <div className="pt-5.5">
        <SectionHeading as="h1" title="FAQ" subtitle="Got any question? We respond you here." />
      </div>

      <section className="mx-auto max-w-316 px-4 pt-15 pb-11">
        <h2 className="text-2xl text-ink">How we can help you?</h2>
        <p className="mt-5.5 text-lg text-body">
          Have a question? We may already have the answer for your question. Check out our frequently (FAQ) asked question
          below.
        </p>
      </section>

      <section className="bg-paper">
        <div className="mx-auto max-w-316 px-4 pt-10.5 pb-12.5">
          <h2 className="text-2xl text-ink">Frequently Asked Questions</h2>
          <div className="mt-10">
            <FaqList items={showAll ? faqs : faqs.slice(0, SHOWN)} />
          </div>
          <button
            type="button"
            onClick={() => setShowAll((all) => !all)}
            className="mt-6 inline-flex h-10 cursor-pointer items-center gap-2 rounded-[10px] bg-brand px-6 text-sm text-white hover:bg-[#1f2173]"
          >
            {showAll ? "Show Less" : "Read More"}
            <ArrowDown size={14} strokeWidth={1.75} className={showAll ? "rotate-180" : ""} />
          </button>
        </div>
      </section>

      <section className="mx-auto max-w-316 px-4 pt-15 pb-24">
        <h2 className="text-2xl text-ink">Still have question?</h2>
        <p className="mt-5.5 text-lg text-body">
          Contact us using the information below. We’ll respond promptly to your inquiries and feedback.
        </p>
        <div className="mt-8 flex flex-wrap gap-x-10 gap-y-4">
          <a href="mailto:helpcenter@ticketer.com" className={contact}>
            <span className={iconBox}>
              <Mail size={20} strokeWidth={1.5} />
            </span>
            helpcenter@ticketer.com
          </a>
          <a href="tel:0101234567" className={contact}>
            <span className={iconBox}>
              <Phone size={20} strokeWidth={1.5} />
            </span>
            (010) 123-4567
          </a>
        </div>
      </section>
    </>
  );
}
