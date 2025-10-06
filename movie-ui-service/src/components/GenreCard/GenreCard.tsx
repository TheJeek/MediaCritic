/**
 * GenreCard.tsx
 * Reusable component for displaying genre information in a card format.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import type {Genre} from "@/types";
import React from "react";
import {Link} from "react-router-dom";

interface GenreCardProps {
  genre: Genre;
}

const GenreCard: React.FC<GenreCardProps> = ({genre}) => {
  return (
    <Link
      to={`/movie/genre/${genre.id}`}
      className="rounded-full bg-blue-100 px-3 py-1 font-medium text-blue-800 text-sm shadow-sm transition hover:bg-blue-200"
    >
      {genre.name}
    </Link>
  );
};

export default GenreCard;
