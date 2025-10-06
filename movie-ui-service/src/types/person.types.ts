/**
 * person.types.ts
 * TypeScript type definitions for person/actor-related data structures.
 * @author Maximilian Stricker
 */

export interface PersonDTO {
  id: number;
  name: string;
  adult: boolean;
  profilePath: string;
  popularity: number;
  knownForDepartment: string;
}

export interface Person {
  id: number;
  name: string;
  adult: boolean;
  profilePath: string;
  popularity: number;
  knownForDepartment: string;
}
