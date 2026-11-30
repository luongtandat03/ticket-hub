import { partners } from "../data/landing";

export default function Partners() {
  return (
    <section className="mx-auto flex max-w-[1192px] flex-wrap items-center justify-center gap-x-12 gap-y-8 px-4 py-16 lg:justify-between lg:gap-x-0 lg:py-[112px]">
      {partners.map((partner) => (
        <img key={partner.name} src={partner.logo} alt={partner.name} />
      ))}
    </section>
  );
}
