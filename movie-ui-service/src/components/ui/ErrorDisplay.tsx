/**
 * ErrorDisplay.tsx
 * Component for displaying error messages with consistent styling.
 * @author Maximilian Stricker
 */
import {AlertTriangle} from "lucide-react";
import React from "react";
import {Alert, AlertDescription, AlertTitle} from "./alert";
import {Button} from "./button";

interface ErrorDisplayProps {
  error: string;
  onRetry?: () => void;
  className?: string;
  title?: string;
}

export const ErrorDisplay: React.FC<ErrorDisplayProps> = ({
  error,
  onRetry,
  className = "",
  title = "Something went wrong",
}) => {
  return (
    <div className={`mx-auto max-w-md p-4 ${className}`}>
      <Alert variant="destructive">
        <AlertTriangle className="h-4 w-4" />
        <AlertTitle>{title}</AlertTitle>
        <AlertDescription className="mt-2">
          {error}
          {onRetry && (
            <Button
              onClick={onRetry}
              variant="outline"
              size="sm"
              className="mt-3"
            >
              Try Again
            </Button>
          )}
        </AlertDescription>
      </Alert>
    </div>
  );
};
