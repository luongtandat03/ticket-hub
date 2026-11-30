import { ArrowRight } from "lucide-react";
import { buySteps } from "../data/landing";

// Dashed wave from the design: alternates under/over the four steps, ~207px per step.
const WAVE =
  "M19 89H50Q63 89 63 102V115A102.5 104 0 0 0 268 115A104 104 0 0 1 476 115A104 104 0 0 0 684 115A103 104 0 0 1 890 115V130Q890 144 904 144H931";

export default function BuySteps() {
  return (
    <section className="mt-24 bg-paper">
      <div className="mx-auto flex max-w-[1264px] flex-col gap-12 px-4 py-[61px] xl:flex-row xl:gap-0">
        <div className="xl:w-[296px] xl:shrink-0 xl:pt-[9px]">
          <h2 className="max-w-[260px] text-2xl leading-[29px] text-ink">4 Easy Steps To Buy a Ticket!</h2>
          <p className="mt-1.5 max-w-[250px] text-sm leading-[17px] text-body">Get Familiar with our 4 easy working process</p>
          <a
            href="#find-tickets"
            className="mt-10 inline-flex h-10 w-[140px] items-center justify-center gap-2 rounded-[10px] bg-brand text-[15px] text-white hover:bg-[#2a2ea6]"
          >
            Buy Ticket
            <ArrowRight size={14} strokeWidth={1.75} />
          </a>
        </div>

        <div className="relative xl:h-[230px] xl:w-[936px]">
          <svg viewBox="0 0 936 230" className="absolute inset-0 hidden size-full xl:block" aria-hidden="true">
            <path d={WAVE} fill="none" strokeWidth="2" strokeDasharray="6 4" className="stroke-dash" />
            <circle cx="19" cy="89" r="5" className="fill-dash" />
            <circle cx="931" cy="144" r="5" className="fill-dash" />
          </svg>
          <ol className="grid grid-cols-1 gap-10 sm:grid-cols-2 xl:absolute xl:top-[17px] xl:left-[62px] xl:w-[828px] xl:grid-cols-4 xl:gap-0">
            {buySteps.map((step, i) => (
              <li key={step.title} className="flex flex-col items-center px-3 text-center">
                <div className="flex h-20 items-end">
                  <img src={step.image} alt="" />
                </div>
                {/* the design lifts the last step's text a little */}
                <h3 className={`${i === buySteps.length - 1 ? "xl:mt-1" : ""} mt-[13px] text-[17px] leading-[21px] text-ink`}>
                  {step.title}
                </h3>
                <p className="mt-[5px] max-w-[172px] text-xs leading-[15px] text-body">{step.text}</p>
              </li>
            ))}
          </ol>
        </div>
      </div>
    </section>
  );
}
