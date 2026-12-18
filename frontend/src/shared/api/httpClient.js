import axios from "axios";

// =============================================================================
// SHARED HTTP CLIENT (USED BY ALL 4 DEVELOPERS)
// - In local dev (http://localhost:5173), baseURL is "" so Vite's proxy
//   forwards API calls to Spring Boot on http://localhost:8082.
// - When deploying online, set VITE_API_BASE_URL in frontend/.env.
// =============================================================================
const httpClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "",
  headers: {
    "Content-Type": "application/json",
  },
});

// Simple helper to extract a readable error message from any Axios error
export function getErrorMessage(error) {
  if (error.response && error.response.data) {
    const data = error.response.data;
    if (typeof data === "string") return data;
    if (data.message) return data.message;
    if (data.error) return `${data.error} (${error.response.status})`;
  }
  return error.message || "Request failed. Please check if backend is running on port 8082.";
}

export default httpClient;
