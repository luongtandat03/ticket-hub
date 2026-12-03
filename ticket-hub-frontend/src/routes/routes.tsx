import type { ComponentType } from "react";
import { createBrowserRouter } from "react-router-dom";
import Layout from "../components/Layout.tsx";
import GoogleCallbackPage from "../features/auth/GoogleCallbackPage.tsx";
import LoginPage from "../features/auth/LoginPage.tsx";
import RegisterPage from "../features/auth/RegisterPage.tsx";
import { HomePage, NotFound } from "../pages";
import ManagerPage from "../pages/ManagerPage.tsx";
import { RequireAuth } from "./RequireAuth.tsx";

/** Code-split page: its file is downloaded the first time the route is opened. */
const page = (load: () => Promise<{ default: ComponentType }>) => async () => ({
  Component: (await load()).default,
});

const routes = createBrowserRouter([
  {
    path: "/",
    element: <Layout />,
    children: [
      { index: true, element: <HomePage /> },
      { path: "concerts", lazy: page(() => import("../features/concerts/ConcertsPage.tsx")) },
      // booking: 1 choose time, 2 choose seat, 3 cart + checkout, 4 ticket
      { path: "concerts/:concertId", lazy: page(() => import("../features/booking/ChooseTimePage.tsx")) },
      { path: "concerts/:concertId/shows/:showId", lazy: page(() => import("../features/booking/ChooseSeatPage.tsx")) },
      { path: "cart", lazy: page(() => import("../features/booking/CartPage.tsx")) },
      { path: "checkout", lazy: page(() => import("../features/booking/CheckoutPage.tsx")) },
      // VNPay sends the buyer back here (vnp.returnUrl = ${FRONTEND_URL}/payment/callback); once paid it shows step 4, the ticket
      { path: "payment/callback", lazy: page(() => import("../features/payment/PaymentResultPage.tsx")) },
      { path: "singers", lazy: page(() => import("../features/singers/SingersPage.tsx")) },
      { path: "blog", lazy: page(() => import("../features/blog/BlogListPage.tsx")) },
      { path: "blog/:postId", lazy: page(() => import("../features/blog/BlogPostPage.tsx")) },
      { path: "reviews", lazy: page(() => import("../features/reviews/ReviewsPage.tsx")) },
      { path: "faq", lazy: page(() => import("../pages/FaqPage.tsx")) },
      { path: "contact", lazy: page(() => import("../pages/ContactPage.tsx")) },
      {
        // My Hub and Settings need a logged-in user
        path: "account",
        element: <RequireAuth />,
        children: [
          { index: true, lazy: page(() => import("../features/account/ProfilePage.tsx")) },
          { path: "settings", lazy: page(() => import("../features/account/SettingsPage.tsx")) },
        ],
      },
      // unknown URLs keep the header and footer
      { path: "*", element: <NotFound /> },
    ],
  },
  // full-screen cards without header or footer
  { path: "forgot-password", lazy: page(() => import("../features/auth/ForgotPasswordPage.tsx")) },
  { path: "reset-password", lazy: page(() => import("../features/auth/ResetPasswordPage.tsx")) },
  {
    // grey pages without footer
    element: <Layout bare />,
    children: [
      { path: "login", element: <LoginPage /> },
      { path: "register", element: <RegisterPage /> },
      { path: "verify", lazy: page(() => import("../features/auth/VerifyPage.tsx")) },
      { path: "auth/google/callback", element: <GoogleCallbackPage /> },
    ],
  },
  {
    path: "/admin",
    element: <RequireAuth admin />,
    children: [
      {
        path: "manager",
        element: <ManagerPage />,
      },
    ],
  },
]);

export default routes;
