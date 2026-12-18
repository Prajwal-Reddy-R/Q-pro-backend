import ServicesPage from "./pages/ServicesPage.jsx";
import CountersPage from "./pages/CountersPage.jsx";
import ServiceRoutingPage from "./pages/ServiceRoutingPage.jsx";
import ReadinessPage from "./pages/ReadinessPage.jsx";

// =============================================================================
// DEVELOPER 2 ROUTES (Imported automatically by src/App.jsx)
// Notice: Frontend routes are /services, /counters, /service-routing, /readiness
//         Backend API routes have trailing slash /service/, /counter/, etc.
// =============================================================================
const dev2Routes = [
  { path: "/services", element: <ServicesPage /> },
  { path: "/counters", element: <CountersPage /> },
  { path: "/service-routing", element: <ServiceRoutingPage /> },
  { path: "/readiness", element: <ReadinessPage /> },
];

export default dev2Routes;
