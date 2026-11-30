import { useState } from "react";
import { useSearchParams } from "react-router-dom";
import { ArrowRight, ChevronDown, UserRound } from "lucide-react";
import BigCard from "../../components/BigCard";
import SearchForm from "../../components/SearchForm";
import SectionHeading from "../../components/SectionHeading";
import { useSingers } from "./api";

const PAGE = 12;

export default function SingersPage() {
  const [params, setParams] = useSearchParams();
  const query = params.get("q") ?? "";
  const [visible, setVisible] = useState(PAGE);
  const { data: results = [], isPending, isError } = useSingers(query.trim());

  return (
    <div className="pb-[110px]">
      <div className="mx-auto max-w-316 px-4 pt-[26px]">
        <SearchForm
          value={query}
          onSearch={(q) => {
            setParams(q ? { q } : {});
            setVisible(PAGE);
          }}
          label="Search singers"
          placeholder="Type a singer name"
          icon={<UserRound size={24} strokeWidth={1.5} className="shrink-0" />}
          submitIcon={<ArrowRight size={18} strokeWidth={1.5} />}
          className="sm:w-75"
        />
      </div>

      <section className="pt-[100px]">
        <SectionHeading title="Singers" subtitle="You can meet all singers here" />
        <div className="mx-auto mt-[42px] grid max-w-316 grid-cols-1 gap-x-4 gap-y-[52px] px-4 sm:grid-cols-2 lg:grid-cols-4">
          {results.slice(0, visible).map((singer) => (
            <BigCard key={singer.id} concert={singer} action="View Details" className="w-full" />
          ))}
        </div>
        {isError && <p role="alert" className="mt-10 text-center text-body">Could not load the singers, please try again.</p>}
        {!isPending && !isError && results.length === 0 && (
          <p className="mt-10 text-center text-body">No singers match your search.</p>
        )}
        {visible < results.length && (
          <button
            type="button"
            onClick={() => setVisible((v) => v + PAGE)}
            className="mx-auto mt-[52px] flex h-10 cursor-pointer items-center gap-2 rounded-[10px] bg-brand px-4 text-sm text-white"
          >
            View More Singers <ChevronDown size={14} />
          </button>
        )}
      </section>
    </div>
  );
}
