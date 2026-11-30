import type { ReactNode } from "react";

interface Props {
  value: string;
  onSearch: (query: string) => void;
  label: string;
  placeholder: string;
  submitIcon: ReactNode;
  icon?: ReactNode;
  className?: string;
}

/** Rounded search box that searches on Enter or on its button (blog, singers). */
export default function SearchForm({ value, onSearch, label, placeholder, submitIcon, icon, className = "" }: Props) {
  return (
    <form
      role="search"
      onSubmit={(event) => {
        event.preventDefault();
        onSearch(String(new FormData(event.currentTarget).get("q")).trim());
      }}
      className={`flex h-14 items-center gap-3 rounded-[10px] border border-line px-4 focus-within:border-brand ${className}`}
    >
      {icon}
      {/* key: show the new query when the URL changes, e.g. on Back */}
      <input
        key={value}
        name="q"
        defaultValue={value}
        aria-label={label}
        placeholder={placeholder}
        className="min-w-0 flex-1 bg-transparent text-base text-ink outline-none placeholder:text-hint"
      />
      <button type="submit" aria-label={label} className="cursor-pointer text-ink hover:text-brand">
        {submitIcon}
      </button>
    </form>
  );
}
