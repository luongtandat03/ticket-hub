import axios from "axios";
import { useParams } from "react-router-dom";
import { ChevronDown } from "lucide-react";
import Missing from "../../components/Missing";
import { errorMessage } from "../../lib/api";
import { postDate, usePost } from "./api";
import PopularPosts from "./components/PopularPosts";
import SubscribeBox from "./components/SubscribeBox";

export default function BlogPostPage() {
  const { postId = "" } = useParams();
  const { data: post, isPending, error } = usePost(postId);

  if (isPending) return <p className="mx-auto max-w-316 px-4 py-24 text-body">Loading...</p>;
  if (error) {
    return axios.isAxiosError(error) && error.response?.status === 404 ? (
      <Missing text="This post does not exist." to="/blog" link="Back to the blog" />
    ) : (
      <p role="alert" className="mx-auto max-w-316 px-4 py-24 text-[#b70404]">
        {errorMessage(error)}
      </p>
    );
  }

  // posts without a full text show their excerpt only
  const sections = post.sections ?? [];

  return (
    <>
      <section className="bg-paper">
        <div className="mx-auto flex max-w-316 flex-col-reverse gap-8 px-4 py-14 lg:flex-row lg:items-end lg:justify-between">
          <div className="lg:max-w-[594px]">
            <h1 className="text-[28px] leading-9 text-ink">{post.title}</h1>
            {post.subtitle && <p className="mt-6 text-[22px] leading-7 text-ink">{post.subtitle}</p>}
            <p className="mt-[42px] text-[13px] leading-[19px] text-body">{post.excerpt}</p>
          </div>
          {post.coverUrl && (
            <img
              src={post.coverUrl}
              alt=""
              className="aspect-[616/483] w-full rounded-lg object-cover lg:w-154 lg:shrink-0"
            />
          )}
        </div>
      </section>

      {sections.length > 0 && (
        <div className="mx-auto flex max-w-316 flex-col gap-16 px-4 pt-[94px] lg:flex-row lg:items-start lg:justify-between">
          <article className="flex flex-col gap-[90px] lg:w-179">
            {sections.map((section) => (
              <section key={section.id} id={section.id} className="scroll-mt-6">
                <h2 className="text-xl leading-6 text-ink">{section.title}</h2>
                {section.date && <p className="mt-3 text-base text-ink">{section.date}</p>}
                {section.image && (
                  <img src={section.image} alt="" className="mt-[15px] aspect-[715/390] w-full object-cover" />
                )}
                <div className={`${section.image ? "mt-[42px]" : "mt-4"} text-[13px] leading-6 text-body`}>
                  {section.paragraphs.map((text, i) => (
                    <p key={i}>{text}</p>
                  ))}
                </div>
              </section>
            ))}
          </article>

          <aside className="lg:sticky lg:top-6 lg:w-100">
            <div className="flex items-center gap-2.5">
              {post.authorAvatar && <img src={post.authorAvatar} alt="" className="size-[52px] rounded-full object-cover" />}
              <div>
                <p className="text-base text-ink">{post.authorName}</p>
                <p className="mt-0.5 text-[13px] text-body">
                  {postDate(post.publishedAt)}. {post.readMinutes} min
                </p>
              </div>
            </div>
            <nav aria-label="Contents" className="mt-[18px]">
              {sections.map((section) => (
                <a
                  key={section.id}
                  href={`#${section.id}`}
                  className="flex items-center justify-between py-[15px] text-base text-ink hover:text-brand"
                >
                  {section.toc}
                  <ChevronDown size={18} strokeWidth={1.5} />
                </a>
              ))}
            </nav>
            <SubscribeBox />
          </aside>
        </div>
      )}

      <PopularPosts />
    </>
  );
}
