import { benefits } from "../data/landing";
import SectionHeading from "./SectionHeading";

export default function Benefits() {
  return (
    <section className="pt-24">
      <SectionHeading title="Our Benefits" subtitle="we promise users with the standard of these 4 services" />
      <div className="mx-auto mt-[44px] grid max-w-[1280px] grid-cols-1 gap-y-10 px-4 sm:grid-cols-2 lg:grid-cols-4">
        {benefits.map((benefit) => (
          <div key={benefit.title} className="flex flex-col items-center text-center">
            <div className="flex h-[76px] items-start">
              <img src={benefit.image} alt="" />
            </div>
            <h3 className="mt-[5px] text-2xl leading-[29px] text-ink">{benefit.title}</h3>
            <p className="mt-1.5 max-w-[195px] text-xs leading-[15.5px] text-body">{benefit.text}</p>
          </div>
        ))}
      </div>
    </section>
  );
}
