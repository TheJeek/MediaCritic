/**
 * utils.ts
 * Utility functions for CSS class manipulation and other common operations.
 * @author Maximilian Stricker
 */
import {type ClassValue, clsx} from "clsx";
import {twMerge} from "tailwind-merge";

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}
