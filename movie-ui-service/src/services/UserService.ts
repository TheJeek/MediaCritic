/**
 * UserService.ts
 * Service for handling user profile operations and user-related data management.
 * @author Maximilian Stricker
 */
import type {AuthResponse, LoginCredentials, UserProfile} from "@/types";
import axios from "axios";

const API_BASE_URL = `${import.meta.env.VITE_API_URL}/api`;

// User Profile Services
export const getUserProfile = async (
  username: string,
): Promise<UserProfile> => {
  try {
    const response = await axios.get(
      `${API_BASE_URL}/users/profile/${username}`,
    );
    return response.data as UserProfile;
  } catch (error) {
    console.error("Error fetching user profile:", error);
    throw error;
  }
};

// Authentication Services
export const loginUser = async (
  credentials: LoginCredentials,
): Promise<AuthResponse> => {
  try {
    const response = await axios.post(
      `${API_BASE_URL}/auth/login`,
      credentials,
      {
        headers: {
          "Content-Type": "application/json",
        },
      },
    );
    return response.data as AuthResponse;
  } catch (error) {
    console.error("Login failed:", error);
    throw new Error("Network error. Please try again.");
  }
};

export const registerUser = async (userData: {
  username: string;
  password: string;
}): Promise<AuthResponse> => {
  try {
    const response = await axios.post(
      `${API_BASE_URL}/auth/register`,
      userData,
      {
        headers: {
          "Content-Type": "application/json",
        },
      },
    );
    return response.data as AuthResponse;
  } catch (error) {
    console.error("Registration failed:", error);
    throw new Error("Network error. Please try again.");
  }
};
