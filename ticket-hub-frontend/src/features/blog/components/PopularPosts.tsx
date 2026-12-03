import Blog from "../../../components/Blog";
import { usePopularPosts } from "../api";

/** "Popular Posts" row at the bottom of both blog pages: the most read posts. */
export default function PopularPosts() {
  const { data: posts = [] } = usePopularPosts(5);
  if (posts.length === 0) return null;

  return (
    <section className="mx-auto max-w-316 px-4 pt-[100px] pb-[110px]">
      <h2 className="text-2xl leading-[29px] text-ink">Popular Posts</h2>
      <div className="mt-[22px]">
        <Blog posts={posts} />
      </div>
    </section>
  );
}
