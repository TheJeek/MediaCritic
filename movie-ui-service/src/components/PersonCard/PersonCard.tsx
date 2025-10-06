/**
 * PersonCard.tsx
 * Reusable component for displaying person/actor information in a card format.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import {PersonDTO} from "@/types/person.types.ts";
import React from "react";
import {Link} from "react-router-dom";

interface PersonCardProps {
  person: PersonDTO;
}

const PersonCard: React.FC<PersonCardProps> = ({person}) => {
  if (!person.profilePath || person.profilePath === "null") return null;

  return (
    <Link
      to={`/person/${person.id}`}
      className="block overflow-hidden rounded-lg border bg-card text-card-foreground shadow-md transition-shadow duration-300 hover:shadow-lg"
    >
      <img
        src={`https://image.tmdb.org/t/p/w500${person.profilePath}`}
        alt={person.name}
        className="h-auto w-full object-cover"
        onError={e => {
          e.currentTarget.style.display = "none";
        }}
      />
      <div className="p-4">
        <h3 className="mb-1 truncate font-semibold text-lg">{person.name}</h3>
        <p className="line-clamp-3 text-muted-foreground text-sm">
          Role: {person.knownForDepartment}
        </p>
      </div>
    </Link>
  );
};

export default PersonCard;
