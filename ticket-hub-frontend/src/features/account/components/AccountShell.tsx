import type { ReactNode } from "react";
import { Link, NavLink } from "react-router-dom";
import { ArrowDownLeft, ClipboardList, CreditCard, List, Settings, UserRound, WalletCards } from "lucide-react";
import { isPaid, useMyOrders } from "../../orders/api";
import { useMe } from "../api";
import { useProfile } from "../profile";

const item = "flex h-10 items-center gap-2.5 rounded-xl px-2 text-base";
const icon = { size: 20, strokeWidth: 1.5, className: "shrink-0" };
const active = ({ isActive }: { isActive: boolean }) => `${item} text-ink ${isActive ? "bg-lavender" : "hover:text-brand"}`;

/** Page title, the profile card with the account menu on the left, and the page content (profile, settings). */
export default function AccountShell({ title, children }: { title: string; children: ReactNode }) {
  const { name: saved } = useProfile();
  const { data: me } = useMe();
  const name = saved || me?.username || "";
  const { data: orders = [] } = useMyOrders();
  const paid = orders.filter(isPaid);
  const tickets = paid.reduce((sum, order) => sum + order.quantity, 0);

  // links without `to` are features the system does not have yet (reselling tickets)
  const links = [
    { label: "Orders", to: "/account#orders", Icon: ClipboardList, badge: 0 },
    { label: "Listings", Icon: List, badge: 0 },
    { label: "Sales", Icon: ArrowDownLeft, badge: 0 },
    { label: "Payments", to: "/account#payments", Icon: CreditCard, badge: paid.length },
    { label: "Ticketer Wallet", to: "/account#wallet", Icon: WalletCards, badge: tickets },
  ];

  return (
    <div className="mx-auto max-w-316 px-4 pt-10 pb-24">
      <h1 className="text-[32px] leading-10 text-ink">{title}</h1>
      <div className="mt-6 flex flex-col gap-4 lg:flex-row lg:items-start">
        <aside className="rounded-2xl bg-paper p-6 lg:w-74 lg:shrink-0 lg:pb-26">
          {/* no profile photos yet: the first letter of the name */}
          <div className="grid size-20 place-items-center rounded-full bg-lavender text-[32px] text-brand uppercase">
            {name.charAt(0)}
          </div>
          <p className="mt-6 truncate border-b border-[#e6e6e6] pb-6 text-xl text-ink">{name}</p>

          <nav aria-label="Account" className="mt-6 flex flex-col gap-4">
            <NavLink to="/account" end className={active}>
              <UserRound {...icon} /> My Account
            </NavLink>
            {links.map(({ label, to, Icon, badge }) =>
              to ? (
                <Link key={label} to={to} className={`${item} text-ink hover:text-brand`}>
                  <Icon {...icon} /> {label}
                  {badge > 0 && (
                    <span className="ml-auto grid size-4 place-items-center rounded-full bg-[#b70404] text-[10px] text-white">
                      {badge}
                    </span>
                  )}
                </Link>
              ) : (
                <span key={label} className={`${item} text-hint`}>
                  <Icon {...icon} /> {label}
                  <span className="ml-auto rounded-full bg-[#e7e7e7] px-2 text-xs">Soon</span>
                </span>
              ),
            )}
            <NavLink to="/account/settings" className={active}>
              <Settings {...icon} /> Settings
            </NavLink>
          </nav>
        </aside>

        <div className="min-w-0 flex-1">{children}</div>
      </div>
    </div>
  );
}
