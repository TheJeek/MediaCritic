/**
 * Genre.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.model;

import jakarta.persistence.Embeddable;

/**
 * Represents a Genre entity in the application.
 */
@Embeddable
public class Genre {
    private long id;
    private String name;

    /**
     * Instantiates a new Genre.
     *
     * @param id   the id
     * @param name the name
     */
    public Genre(long id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Instantiates a new Genre.
     */
    public Genre() {
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    // Getters and setters
    public long getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name; // For printing/debugging
    }
}
