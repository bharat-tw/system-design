import axios from "axios";
import type { ShortUrl, Analytics } from "./types";

export const apiBaseUrl = (
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080"
).replace(/\/$/, "");
export const api = axios.create({
  baseURL: `${apiBaseUrl}/api`,
  timeout: 12000,
  headers: { "Content-Type": "application/json" },
});

export async function createShortUrl(longUrl: string) {
  const response = await api.post<ShortUrl>("/urls", { longUrl });
  return response.data;
}

export async function getRecentUrls() {
  const response = await api.get<ShortUrl[]>("/urls");
  return response.data;
}

export async function getAnalytics(code: string) {
  const response = await api.get<Analytics>(
    `/urls/${encodeURIComponent(code)}/analytics`,
  );
  return response.data;
}

export function getRedirectUrl(code: string) {
  return `${apiBaseUrl}/${encodeURIComponent(code)}`;
}

export function getApiError(error: unknown) {
  if (axios.isAxiosError(error)) {
    if (error.response?.data?.error) return String(error.response.data.error);
    if (error.response)
      return `Backend returned HTTP ${error.response.status}.`;
    if (error.code === "ECONNABORTED")
      return "The backend did not respond in time.";
    return `Cannot reach the backend at ${apiBaseUrl}. Check that it is deployed and CORS allows this Vercel origin.`;
  }
  return "An unexpected error occurred.";
}
