/** Grey band with the page title, e.g. "Our Blog". */
export default function PageBanner({ title, subtitle }: { title: string; subtitle: string }) {
  return (
    <section className="bg-paper">
      <div className="mx-auto max-w-316 px-4 py-[60px]">
        <h1 className="text-2xl leading-[29px] text-ink">{title}</h1>
        <p className="mt-[30px] text-base text-ink">{subtitle}</p>
      </div>
    </section>
  );
}
