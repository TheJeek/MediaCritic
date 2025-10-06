/**
 * AuthService.ts
 * Service for handling user authentication operations including login, logout, and token management.
 * @author Maximilian Stricker
 */
import axios from "axios";

const API_BASE_URL = `${import.meta.env.VITE_API_URL}/api`;

export const loginUser = async (credentials: {
  username: string;
  password: string;
}): Promise<{username: string}> => {
  console.log("API URL: ", API_BASE_URL);
  try {
    const response = await axios({
      url: `${API_BASE_URL}/users/login`,
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      data: credentials,
    });
    return response.data;
  } catch (error) {
    console.error("Login failed:", error);
    throw error;
  }
};
