/**
 * api.config.ts
 * Configuration for API client including base URL setup and interceptors for authentication.
 * @author Maximilian Stricker
 */
import axios, {AxiosResponse} from "axios";

export const API_BASE_URL = `${import.meta.env.VITE_API_URL}/api`;

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

apiClient.interceptors.request.use(config => {
  const token = localStorage.getItem("token");
  if (token && config.headers) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response: AxiosResponse) => response,
  error => {
    console.error("API Error:", error.response?.data || error.message);
    return Promise.reject(error);
  },
);
