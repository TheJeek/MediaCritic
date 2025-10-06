/**
 * PageContainer.tsx
 * Component for displaying a page container.
 * @author Maximilian Stricker
 */
import React from "react";

interface PageContainerProps {
  children: React.ReactNode;
  className?: string;
}

export const PageContainer: React.FC<PageContainerProps> = ({
  children,
  className = "",
}) => {
  return (
    <div className={`container mx-auto px-4 py-8 ${className}`}>{children}</div>
  );
};
