import BookingPage from "./pages/BookingPage.jsx";
import RecoverTicketPage from "./pages/RecoverTicketPage.jsx";
import StaffConsolePage from "./pages/StaffConsolePage.jsx";
import LiveQueueBoardPage from "./pages/LiveQueueBoardPage.jsx";

// =============================================================================
// DEVELOPER 3 ROUTES (Imported automatically by src/App.jsx)
// =============================================================================
const dev3Routes = [
  { path: "/booking", element: <BookingPage /> },
  { path: "/recover", element: <RecoverTicketPage /> },
  { path: "/staff", element: <StaffConsolePage /> },
  { path: "/queue", element: <LiveQueueBoardPage /> },
];

export default dev3Routes;
