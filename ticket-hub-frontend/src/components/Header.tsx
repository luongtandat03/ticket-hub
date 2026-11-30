import { useState } from "react";
import { Link, NavLink, useLocation, useNavigate } from "react-router-dom";
import { ArrowLeft, Menu, ShoppingCart, UserRound, X } from "lucide-react";
import { useCart } from "../features/booking/cart";
import { auth, useLoggedIn } from "../lib/auth";
import { logout } from "../features/auth/api";

const navLinks = [
  { label: "Home", path: "/" },
  { label: "Concerts", path: "/concerts" },
  { label: "Singers", path: "/singers" },
];

export default function Header({
  transparent = false,
}: {
  transparent?: boolean;
}) {
  const [menuOpen, setMenuOpen] = useState(false);
  const { pathname } = useLocation();
  const dark = pathname === "/";
  const navigate = useNavigate();
  const { items } = useCart();
  const loggedIn = useLoggedIn();

  const signOut = async () => {
    await logout().catch(() => undefined); // the token is cleared even when the request fails
    setMenuOpen(false);
    navigate("/");
  };

  return (
    <header
      className={`relative z-20
      ${
        dark
          ? "bg-navy bg-[radial-gradient(ellipse_620px_95px_at_50%_0,#1b1e65,transparent)] text-white"
          : transparent
            ? "text-ink"
            : "bg-white text-ink"
      }`}
    >
      <div className="mx-auto flex h-18 w-full max-w-316 items-center px-4 md:h-30">
        <div className="flex flex-1 items-center">
          <button
            type="button"
            onClick={() => setMenuOpen((open) => !open)}
            className="-ml-2 p-2 md:hidden"
            aria-label="Toggle navigation menu"
            aria-expanded={menuOpen}
          >
            {menuOpen ? <X size={24} /> : <Menu size={24} />}
          </button>
          <nav className="hidden items-center gap-8 md:flex">
            {navLinks.map((item) => (
              <NavLink
                key={item.path}
                to={item.path}
                end
                className={({ isActive }) =>
                  `text-base ${isActive && !dark ? "underline underline-offset-4" : ""} `
                }
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
        </div>

        <Link to="/" aria-label="Ticketer home" className="shrink-0">
          <img
            src="/logo.png"
            alt="TICKETER"
            className={`h-7 w-auto  md:h-10 ${dark ? "brightness-0 invert" : ""}`}
          />
        </Link>

        <div className="flex flex-1 items-center justify-end gap-6">
          <Link
            to="/cart"
            aria-label={`Cart, ${items.length} tickets`}
            className={`relative ${
              dark
                ? "text-white/80 hover:text-white"
                : "text-ink hover:text-navy"
            }`}
          >
            <ShoppingCart
              size={38}
              strokeWidth={1.5}
              className="size-7 md:size-9.5"
            />
            {items.length > 0 && (
              <span className="absolute right-0 -bottom-0.5 grid size-4 place-items-center rounded-full bg-[#c80000] text-[9px] text-white">
                {items.length}
              </span>
            )}
          </Link>
          {loggedIn ? (
            // <details> opens the account menu without extra state; the key closes it again after navigating,
            // onBlur when the focus leaves it (a click elsewhere)
            <details
              key={pathname}
              onBlur={(event) => {
                if (!event.currentTarget.contains(event.relatedTarget))
                  event.currentTarget.removeAttribute("open");
              }}
              className="relative hidden sm:block"
            >
              <summary
                className={`flex h-10 w-45 cursor-pointer list-none items-center justify-center gap-2 rounded-[10px] border text-[15px] ${
                  dark ? "border-white text-white" : "border-brand text-brand"
                }`}
              >
                <UserRound size={16} />
                My Account
              </summary>
              <div className="absolute right-0 z-30 mt-0.5 flex w-45 flex-col rounded-b-[10px] bg-[#e7e7e7] py-4 text-base text-ink shadow-md">
                <Link to="/account" className="px-6 py-2.5 hover:text-brand">
                  My Hub
                </Link>
                <Link
                  to="/account/settings"
                  className="px-6 py-2.5 hover:text-brand"
                >
                  Setting
                </Link>
                {auth.isAdmin() && (
                  <Link
                    to="/admin/manager"
                    className="px-6 py-2.5 hover:text-brand"
                  >
                    Dashboard
                  </Link>
                )}

                {auth.isAdmin() && (
                  <Link
                    to="/admin/manager"
                    onClick={() => setMenuOpen(false)}
                    className="py-1 sm:hidden"
                  >
                    Dashboard
                  </Link>
                )}

                <button
                  type="button"
                  onClick={signOut}
                  className="cursor-pointer px-6 py-2.5 text-left hover:text-brand"
                >
                  Sign out
                </button>
              </div>
            </details>
          ) : (
            <Link
              to="/login"
              className={`hidden h-10 w-45 items-center justify-center gap-3.5 rounded-[10px] text-[15px] sm:flex ${
                dark ? "bg-white text-brand" : "bg-brand text-white"
              }`}
            >
              <UserRound size={16} />
              Login/Register
            </Link>
          )}
        </div>
      </div>

      {menuOpen && (
        <nav className="flex flex-col gap-4 border-t border-white/10 px-6 py-5 md:hidden">
          {navLinks.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              end
              onClick={() => setMenuOpen(false)}
              className="py-1"
            >
              {item.label}
            </NavLink>
          ))}
          {loggedIn ? (
            <>
              <Link
                to="/account"
                onClick={() => setMenuOpen(false)}
                className="py-1 sm:hidden"
              >
                My Hub
              </Link>
              <Link
                to="/account/settings"
                onClick={() => setMenuOpen(false)}
                className="py-1 sm:hidden"
              >
                Setting
              </Link>
              <button
                type="button"
                onClick={signOut}
                className="h-10 rounded-[10px] border border-current text-[15px] sm:hidden"
              >
                Sign out
              </button>
            </>
          ) : (
            <Link
              to="/login"
              onClick={() => setMenuOpen(false)}
              className="flex h-10 items-center justify-center gap-3.5 rounded-[10px] bg-white text-[15px] text-brand sm:hidden"
            >
              <ArrowLeft size={14} strokeWidth={1.75} />
              Login/Register
            </Link>
          )}
        </nav>
      )}
    </header>
  );
}
