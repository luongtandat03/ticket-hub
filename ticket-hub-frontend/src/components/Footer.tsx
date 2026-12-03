import { Link } from "react-router-dom";
import { ArrowRight, Mail } from "lucide-react";
import { useNewsletter } from "../lib/newsletter";

const ICONS = "/images/landing/icons";

const columns = [
  { title: "TICKETER", small: true, links: [["About Us", "/about"], ["Contact Us", "/contact"], ["FAQs", "/faq"]] },
  { title: "Help", small: true, links: [["Concert Ticketing", "/concerts"], ["Account Support", "/contact"], ["Terms & Conditions", "/terms"]] },
  { title: "Legal", small: false, links: [["Terms of Us", "/terms"], ["Acceptable", "/acceptable-use"], ["Privacy Policy", "/privacy"]] },
];

const socials = [
  { name: "Twitter", href: "https://twitter.com", icon: `${ICONS}/twitter.png` },
  { name: "Telegram", href: "https://telegram.org", icon: `${ICONS}/telegram.png` },
  { name: "Facebook", href: "https://facebook.com", icon: `${ICONS}/facebook.png` },
];

export default function Footer() {
  const newsletter = useNewsletter();

  return (
    <footer className="relative border-t border-[#f3f3f3] bg-white">
      <div className="mx-auto max-w-[1264px] px-4 pt-12 pb-[72px]">
        <img src="/logo.png" alt="TICKETER" className="h-10 w-auto" />

        <div className="mt-[47px] flex flex-col gap-10 lg:flex-row lg:justify-between">
          <div className="max-w-[330px]">
            <h2 className="text-2xl leading-[29px] text-ink">Who we are?</h2>
            <p className="mt-4 max-w-[322px] text-[13px] leading-[17px] text-body">
              Tickrter is a global ticketing platform for live experiences that allows anyone to create, share, find and attend
              events that fuel their passions and enrich their lives.
            </p>
            <h2 className="mt-[79px] text-xl leading-6 text-ink">Contact</h2>
            <a href="mailto:Ticketercontacts@gmail.com" className="mt-4 block text-base text-body hover:text-brand">
              Ticketercontacts@gmail.com
            </a>
          </div>

          <div className="grid grid-cols-2 gap-10 sm:grid-cols-3 lg:gap-0">
            {columns.map((column) => (
              <div key={column.title} className="lg:w-[205px]">
                <h2 className="inline-block border-b border-[#b4b4b4] pb-[3px] text-2xl leading-[29px] text-ink">{column.title}</h2>
                <ul className={column.small ? "mt-[18px] space-y-[13px] text-sm" : "mt-[19px] space-y-4 text-base"}>
                  {column.links.map(([label, to]) => (
                    <li key={label}>
                      <Link to={to} className="text-body hover:text-brand">
                        {label}
                      </Link>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        </div>

        <div className="mt-12 flex flex-col gap-8 border-y border-[#e6e6e6] py-14 lg:flex-row lg:items-start lg:justify-between">
          <p className="max-w-[440px] text-2xl leading-[30px] text-body">Join our mailing list to stay in the loop with our...</p>
          <form onSubmit={newsletter.submit} className="w-full lg:w-[474px]">
            <label className="flex h-14 items-center gap-2.5 rounded-xl border border-line pr-2 pl-4 focus-within:border-brand">
              <Mail size={18} strokeWidth={1.5} className="shrink-0 text-ink" />
              <input
                type="email"
                required
                value={newsletter.email}
                onChange={(event) => newsletter.change(event.target.value)}
                placeholder="Enter your email"
                aria-label="Email for the mailing list"
                className="min-w-0 flex-1 bg-transparent text-sm text-ink outline-none placeholder:text-body"
              />
              <button
                type="submit"
                disabled={newsletter.sending}
                aria-label="Join the mailing list"
                className="grid size-10 cursor-pointer place-items-center text-ink hover:text-brand disabled:opacity-60"
              >
                <ArrowRight size={18} strokeWidth={1.5} />
              </button>
            </label>
            {newsletter.joined && (
              <p role="status" className="mt-2 text-sm text-brand">
                Thanks! You joined our mailing list.
              </p>
            )}
            {newsletter.error && (
              <p role="alert" className="mt-2 text-sm text-[#b70404]">
                {newsletter.error}
              </p>
            )}
          </form>
        </div>

        <div className="mt-[49px] flex flex-col items-center gap-6 text-base sm:flex-row sm:justify-between">
          <p className="text-body">@2024 NOT FULLTIME PVT.LTD.</p>
          <nav className="flex gap-8 text-ink">
            <Link to="/terms" className="hover:text-brand">Terms</Link>
            <Link to="/privacy" className="hover:text-brand">Privacy</Link>
            <Link to="/cookies" className="hover:text-brand">Coockies</Link>
          </nav>
          <div className="flex gap-6">
            {socials.map((social) => (
              <a key={social.name} href={social.href} target="_blank" rel="noopener noreferrer" aria-label={social.name}>
                <img src={social.icon} alt="" className="size-6" />
              </a>
            ))}
          </div>
        </div>
      </div>

      <img src={`${ICONS}/bars-left.png`} alt="" className="pointer-events-none absolute bottom-0 left-3 hidden sm:block" />
      <img src={`${ICONS}/bars-right.png`} alt="" className="pointer-events-none absolute right-0 bottom-0 hidden sm:block" />
    </footer>
  );
}
