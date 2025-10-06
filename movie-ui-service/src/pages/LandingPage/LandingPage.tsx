/**
 * LandingPage.tsx
 * Landing page component for unauthenticated users with app overview and call-to-action.
 * @author Maximilian Stricker
 */
import {ActionCards, FeaturedContent, HeroSection} from "@/components/landing";
import type {FC} from "react";

const LandingPage: FC = () => {
  return (
    <div className="min-h-screen bg-background">
      {/* Hero Section with Search */}
      <HeroSection />

      {/* Action Cards for Different Features */}
      <ActionCards />

      {/* Featured Movies and TV Shows */}
      <FeaturedContent />
    </div>
  );
};

export default LandingPage;
