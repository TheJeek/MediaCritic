/**
 * LoadingSpinner.tsx
 * Reusable loading spinner component for indicating loading states.
 * @author Maximilian Stricker
 */
import {Loader2} from "lucide-react";
import React from "react";

interface LoadingSpinnerProps {
  message?: string;
  className?: string;
  size?: "sm" | "md" | "lg";
}

export const LoadingSpinner: React.FC<LoadingSpinnerProps> = ({
  message = "Loading...",
  className = "",
  size = "md",
}) => {
  const sizeClasses = {
    sm: "h-4 w-4",
    md: "h-6 w-6",
    lg: "h-8 w-8",
  };

  return (
    <div
      className={`flex flex-col items-center justify-center p-8 ${className}`}
    >
      <Loader2
        className={`mb-4 animate-spin text-primary ${sizeClasses[size]}`}
      />
      <p className="text-muted-foreground">{message}</p>
    </div>
  );
};
