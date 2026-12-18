import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import Navbar from "./shared/components/Navbar.jsx";
import Footer from "./shared/components/Footer.jsx";

// Each developer keeps their own routes inside src/features/devX-.../routes.jsx
// so all 4 developers can work in parallel without merge conflicts!
import dev1Routes from "./features/dev1-auth-admin/routes.jsx";
import dev2Routes from "./features/dev2-services-counters/routes.jsx";
import dev3Routes from "./features/dev3-queue-tokens/routes.jsx";
import dev4Routes from "./features/dev4-analytics-feedback/routes.jsx";

function NotFoundPage() {
  return (
    <div className="container">
      <div className="card text-center">
        <h2>Page Not Found</h2>
        <p className="muted-text">The page you opened does not exist.</p>
        <Link to="/" className="btn btn-primary">
          Go Back Home
        </Link>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <div className="app-shell">
        <Navbar />

        <main className="page-wrapper">
          <Routes>
            {/* Developer 1: Landing, Login, Register Org, Reset Password, Admin, Kiosk QR */}
            {dev1Routes.map((route) => (
              <Route key={route.path} path={route.path} element={route.element} />
            ))}

            {/* Developer 2: Services, Counters, Service Routing, Readiness */}
            {dev2Routes.map((route) => (
              <Route key={route.path} path={route.path} element={route.element} />
            ))}

            {/* Developer 3: Booking, Recover Ticket, Staff Console, Live Queue */}
            {dev3Routes.map((route) => (
              <Route key={route.path} path={route.path} element={route.element} />
            ))}

            {/* Developer 4: Customers, Notifications, Feedback, Analytics */}
            {dev4Routes.map((route) => (
              <Route key={route.path} path={route.path} element={route.element} />
            ))}

            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </main>

        <Footer />
      </div>
    </BrowserRouter>
  );
}
