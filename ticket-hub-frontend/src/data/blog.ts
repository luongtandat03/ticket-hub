// Sample blog posts until the backend has a blog API.
// Images were cut from the design (public/images/pages/blog).
import { news, type NewsItem } from "./landing";

const IMG = "/images/pages/blog";
const excerpt =
  "Lorem ipsum dolor sit amet consectetur. A vivamus donec bibendum massa erat the ultrices nulla. Velit euismod gravida...";

const post = (n: number, id: string, title: string, author: string, date: string, readMinutes: number): NewsItem => ({
  id, title, excerpt, author, date, readMinutes, image: `${IMG}/post-${n}.jpg`, avatar: `${IMG}/author-${n}.jpg`,
});

export const posts: NewsItem[] = [
  post(1, "taylor-swift-reputation-stadium", "Taylor Swift Reputation Stadium", "Jonathan Wills", "July 12, 2024", 8),
  post(2, "3x-band-falling-apart", "3X Band Are Falling Apart!", "Mick Smith", "July 17, 2024", 12),
  post(3, "yanni-concert-england", "Yanni Big Concert in England", "Rayan Gosling", "June 18, 2024", 6),
  post(4, "new-festivals-coming", "New Festivals are Coming", "Nick Webster", "July 21, 2024", 5),
  post(5, "new-band-spain", "New Band Was Born in Spain", "Loocie Hearts", "May 10, 2024", 8),
  post(6, "turkey-summer-festivals", "Turkey's Festivals in Summer", "Nancy Sunser", "July 01, 2024", 4),
  post(7, "3x-band-tour-split", "3X Band Are Falling Apart!", "Magiee Goodman", "July 17, 2024", 6),
  post(8, "royal-albert-hall-concerts", "Royal Albert Hall New Concerts", "Niko Niga", "July 17, 2024", 3),
  post(9, "summer-music-festivals", "Summer Music Festivals", "Amir Sakhif", "June 03, 2024", 7),
  post(10, "concert-hall-manager", "Concert Hall Manager will Change", "Marian Ed", "June 13, 2024", 10),
  post(11, "taylor-swift-new-tour", "Taylor Swift Band will be in New Tour", "Jonathan Wills", "July 07, 2024", 5),
  post(12, "adele-manager", "Adele Manager Has Changed", "Justin Nine", "July 17, 2024", 10),
];

const byId = (id: string) => posts.find((p) => p.id === id)!;

export const popularPosts: NewsItem[] = [
  { ...post(1, "3x-band-stage", "3X Band Are Falling Apart!", "Jonathan Wills", "July 17, 2024", 9), image: `${IMG}/popular-1.jpg` },
  byId("royal-albert-hall-concerts"),
  byId("summer-music-festivals"),
  { ...post(1, "germany-festivals", "Germany's Festivals On Fire", "Jonathan Wills", "July 04, 2024", 8), image: `${IMG}/popular-2.jpg` },
  byId("turkey-summer-festivals"),
];

export interface ArticleSection {
  /** anchor for the sidebar contents list */
  id: string;
  /** label in the sidebar contents list */
  toc: string;
  title: string;
  date?: string;
  image?: string;
  paragraphs: string[];
}

export interface Article {
  title: string;
  subtitle: string;
  intro: string;
  cover: string;
  sections: ArticleSection[];
}

const lorem = [
  "Lorem ipsum dolor sit amet consectetur. Id ullamcorper vitae sed eu donec neque tristique risus scelerisque. Integer nunc interdum a in nisi pulvinar et varius pellentesque. Pharetra hendrerit massa commodo nisi. Pellentesque dictum malesuada cras justo lacus semper ac. Fringilla orci ornare scelerisque arcu lorem mauris. Feugiat dapibus varius sed facilisis mauris mattis risus natoque.",
  "Enim purus sit tortor donec eget orci accumsan. Eu euismod nam mattis lobortis dolor neque. Sit ut vel suspendisse feugiat pharetra nullam pulvinar tellus amet. Pharetra consequat neque nunc magna magna nisl. Eget nisl sapien in volutpat. Diam erat elementum id lectus dignissim.",
];

/** Full text of the posts that have one, by post id. */
export const articles: Record<string, Article> = {
  "new-festivals-coming": {
    title: "Festival Watch",
    subtitle: "Here are the Unmissable European music festival of 2024",
    intro:
      "Lorem ipsum dolor sit amet consectetur. Nullam ac nunc urna vulputate cras dolor sed sit purus. Elit dignissim nunc eget orci. Tortor rhoncus adipiscing at mus luctus in in. Congue arcu turpis aliquet purus odio erat hendrerit tristique.",
    cover: `${IMG}/festival-hero.jpg`,
    sections: [
      { id: "introduction", toc: "Introduction", title: "Introduction", paragraphs: lorem },
      { id: "uk", toc: "UK - (15-18 May 2024)", title: "UK - The Great Escape", date: "15 - 18 May 2024", image: `${IMG}/festival-uk.jpg`, paragraphs: lorem },
      { id: "netherland", toc: "Netherland - (7-9 June 2024)", title: "Netherland - Best Kept Secret", date: "7 - 9 June 2024", image: `${IMG}/festival-netherland.jpg`, paragraphs: lorem },
      { id: "belgium", toc: "Belgium - (4-7 July 2024)", title: "Belgium - Rock Werchter", date: "4 - 7 July 2024", image: `${IMG}/festival-belgium.jpg`, paragraphs: lorem.slice(0, 1) },
      { id: "portugal", toc: "Portugal - (11 - 13 July 2024)", title: "Portugal - NOS Alive", date: "11 - 13 July 2024", paragraphs: lorem.slice(1) },
    ],
  },
};

/** Any post the site links to: blog grid, popular row or the home page news. */
export const findPost = (id: string) => [...posts, ...popularPosts, ...news].find((p) => p.id === id);
