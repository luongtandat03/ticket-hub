import Blog from "../../../components/Blog";
import { popularPosts } from "../../../data/blog";

/** "Popular Posts" row at the bottom of both blog pages. */
export default function PopularPosts() {
  return (
    <section className="mx-auto max-w-316 px-4 pt-[100px] pb-[110px]">
      <h2 className="text-2xl leading-[29px] text-ink">Popular Posts</h2>
      <div className="mt-[22px]">
        <Blog posts={popularPosts} />
      </div>
    </section>
  );
}
