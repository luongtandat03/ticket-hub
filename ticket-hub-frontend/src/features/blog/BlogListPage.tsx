import { useSearchParams } from "react-router-dom";
import { ChevronDown, Search } from "lucide-react";
import PageBanner from "../../components/PageBanner";
import PostCard from "../../components/PostCard";
import SearchForm from "../../components/SearchForm";
import { errorMessage } from "../../lib/api";
import { usePosts } from "./api";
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

  const posts = usePosts(query, sort);
  const shown = posts.data?.pages.flatMap((page) => page.content) ?? [];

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
            <PostCard key={post.slug} post={post} className="w-full" />
          ))}
        </div>
        {posts.isPending && <p className="mt-10 text-center text-body">Loading...</p>}
        {posts.isError && (
          <p role="alert" className="mt-10 text-center text-[#b70404]">
            {errorMessage(posts.error)}
          </p>
        )}
        {posts.isSuccess && shown.length === 0 && <p className="mt-10 text-center text-body">No posts match your search.</p>}
        {posts.hasNextPage && (
          <div className="mt-14 flex justify-center">
            <button
              type="button"
              onClick={() => posts.fetchNextPage()}
              disabled={posts.isFetchingNextPage}
              className="h-12 w-48 cursor-pointer rounded-xl border border-brand text-[15px] text-brand hover:bg-lavender disabled:opacity-60"
            >
              {posts.isFetchingNextPage ? "Loading..." : "View More"}
            </button>
          </div>
        )}
      </div>

      <PopularPosts />
    </>
  );
}
