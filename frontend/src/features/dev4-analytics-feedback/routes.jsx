import CustomersPage from "./pages/CustomersPage.jsx";
import NotificationsPage from "./pages/NotificationsPage.jsx";
import FeedbackPage from "./pages/FeedbackPage.jsx";
import AnalyticsPage from "./pages/AnalyticsPage.jsx";

// =============================================================================
// DEVELOPER 4 ROUTES (Imported automatically by src/App.jsx)
// Notice: Backend proxy rules use trailing slashes (/customer/, /feedback/, etc.)
//         so refreshing browser pages here loads React instead of raw JSON!
// =============================================================================
const dev4Routes = [
  { path: "/customers", element: <CustomersPage /> },
  { path: "/notifications", element: <NotificationsPage /> },
  { path: "/feedback", element: <FeedbackPage /> },
  { path: "/analytics", element: <AnalyticsPage /> },
];

export default dev4Routes;
