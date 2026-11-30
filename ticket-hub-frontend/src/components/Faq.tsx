import { useState } from "react";
import { ArrowRight, Mail, Phone } from "lucide-react";
import { faqs } from "../data/landing";
import FaqList from "./FaqList";

const SHOWN = 5;
const contactRow = "flex items-center gap-3 text-lg text-ink hover:text-brand";
const iconBox = "grid size-11 shrink-0 place-items-center rounded-lg bg-[#e7e7e7]";

export default function Faq() {
  const [showAll, setShowAll] = useState(false);

  return (
    <section id="faq" className="mt-24 bg-paper">
      <div className="mx-auto flex max-w-[1316px] flex-col gap-12 px-4 pt-[47px] pb-12 lg:flex-row lg:gap-0">
        <div className="lg:w-[416px] lg:shrink-0">
          <h2 className="text-2xl leading-[29px] text-ink">Frequent ly Asked Questions</h2>
          <a href="mailto:helpcenter@ticketer.com" className={`${contactRow} mt-10 lg:mt-20`}>
            <span className={iconBox}>
              <Mail size={20} strokeWidth={1.5} />
            </span>
            helpcenter@ticketer.com
          </a>
          <a href="tel:0101234567" className={`${contactRow} mt-10`}>
            <span className={iconBox}>
              <Phone size={20} strokeWidth={1.5} />
            </span>
            (010) 123-4567
          </a>
          <h3 className="mt-[59px] text-xl leading-6 text-ink">Still Have Questions?</h3>
          <p className="mt-[21px] max-w-[365px] text-base leading-6 text-body">
            Can’t find the answer you’re looking for? Please contact our help center.
          </p>
          <a
            href="mailto:helpcenter@ticketer.com"
            className="mt-5 inline-flex h-10 w-[140px] items-center justify-center rounded-[10px] bg-brand text-[15px] text-white hover:bg-[#2a2ea6]"
          >
            Contact Us
          </a>
        </div>

        <div className="min-w-0 flex-1">
          <FaqList items={showAll ? faqs : faqs.slice(0, SHOWN)} />
          <button
            type="button"
            onClick={() => setShowAll((all) => !all)}
            className="mt-[38px] inline-flex h-10 w-[140px] cursor-pointer items-center justify-center gap-2 rounded-[10px] border border-brand text-sm text-brand hover:bg-lavender"
          >
            {showAll ? "Show Less" : "Read More"}
            <ArrowRight size={14} strokeWidth={1.75} />
          </button>
        </div>
      </div>
    </section>
  );
}
