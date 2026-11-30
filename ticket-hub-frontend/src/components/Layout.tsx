import { Outlet } from "react-router-dom";
import Header from "./Header";
import Footer from "./Footer";

/** `bare`: grey page without footer, content in a centred box (login, register). */
const Layout = ({ bare = false }: { bare?: boolean }) => {
  return (
    <div className={`flex flex-1 flex-col ${bare ? "bg-paper" : ""}`}>
      <Header transparent={bare} />
      <main className={bare ? "mx-auto w-full max-w-316 flex-1 px-4 pt-4 pb-[70px]" : "flex-1"}>
        <Outlet />
      </main>
      {!bare && <Footer />}
    </div>
  );
};

export default Layout;
