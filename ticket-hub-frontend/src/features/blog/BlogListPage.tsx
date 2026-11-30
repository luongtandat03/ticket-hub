import { useSearchParams } from "react-router-dom";
import { ChevronDown, Search } from "lucide-react";
import { posts } from "../../data/blog";
import PageBanner from "../../components/PageBanner";
import PostCard from "../../components/PostCard";
import SearchForm from "../../components/SearchForm";
import PopularPosts from "./components/PopularPosts";

export default function BlogListPage() {
  const [params, setParams] = useSearchParams();
  const query = params.get("q") ?? "";
  const sort = params.get("sort") ?? "";

  // update one search param, keep the other
  const set = (key: string, value: string) => {
    const next = new URLSearchParams(params);
    if (value) next.set(key, value);
    else next.delete(key);
    setParams(next);
  };

  const shown = posts
    .filter((post) => post.title.toLowerCase().includes(query.toLowerCase()))
    .toSorted((a, b) => (sort ? (sort === "oldest" ? 1 : -1) * (Date.parse(a.date) - Date.parse(b.date)) : 0));

  return (
    <>
      <PageBanner title="Our Blog" subtitle="Our place to share news about concerts, events and singers all around the world" />

      <div className="mx-auto max-w-316 px-4">
        <div className="mt-8 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <SearchForm
            value={query}
            onSearch={(q) => set("q", q)}
            label="Search blogs"
            placeholder="Search any blogs..."
            submitIcon={<Search size={16} strokeWidth={1.5} />}
            className="sm:w-100"
          />
          <label className="relative sm:w-[230px]">
            <span className="sr-only">Sort posts</span>
            <select
              value={sort}
              onChange={(event) => set("sort", event.target.value)}
              className="h-14 w-full cursor-pointer appearance-none rounded-[10px] border border-line bg-white px-4 text-sm text-ink outline-none focus:border-brand"
            >
              <option value="">Sort by</option>
              <option value="newest">Newest first</option>
              <option value="oldest">Oldest first</option>
            </select>
            <ChevronDown size={20} strokeWidth={1.5} className="pointer-events-none absolute top-1/2 right-4 -translate-y-1/2" />
          </label>
        </div>

        <div className="mt-[56px] grid grid-cols-1 gap-x-4 gap-y-[72px] sm:grid-cols-2 lg:grid-cols-4">
          {shown.map((post) => (
            <PostCard key={post.id} post={post} className="w-full" />
          ))}
        </div>
        {shown.length === 0 && <p className="mt-10 text-center text-body">No posts match your search.</p>}
      </div>

      <PopularPosts />
    </>
  );
}
