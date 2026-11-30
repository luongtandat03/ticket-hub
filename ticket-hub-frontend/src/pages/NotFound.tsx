import { Link } from "react-router-dom";

/** Any unknown URL, inside the normal header and footer. */
export default function NotFound() {
  return (
    <div className="pb-24">
      <section className="relative isolate grid min-h-150.5 place-items-center overflow-hidden px-4 py-20 text-center text-white">
        {/* photo cut from the design with its text painted out; the text below goes back on the same spot */}
        <img src="/images/pages/notfound/concert.jpg" alt="" className="absolute inset-0 -z-10 size-full object-cover" />
        <div>
          <h1 className="text-[32px] leading-10">Sorry, The page you are looking for was not found!</h1>
          <p className="mt-8 text-[64px] leading-none font-semibold">404</p>
          <Link
            to="/"
            className="mt-20 inline-flex h-10 w-50 items-center justify-center rounded-[10px] bg-white text-sm text-brand hover:bg-lavender"
          >
            Go Back Home Page
          </Link>
        </div>
      </section>
    </div>
  );
}
