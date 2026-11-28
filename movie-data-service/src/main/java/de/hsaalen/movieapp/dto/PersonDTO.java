/**
 * PersonDTO.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

/**
 * The type Person dto.
 */
public class PersonDTO {
    private Long id;
    private String name;
    private Boolean adult;
    private String profilePath;
    private Double popularity;
    private String knownForDepartment;

    /**
     * Instantiates a new Person dto.
     *
     * @param id                 the id
     * @param name               the name
     * @param adult              the adult
     * @param profilePath        the profile path
     * @param popularity         the popularity
     * @param knownForDepartment the known for department
     */
    public PersonDTO(Long id, String name, Boolean adult, String profilePath, Double popularity,
            String knownForDepartment) {
        this.id = id;
        this.name = name;
        this.adult = adult;
        this.profilePath = profilePath;
        this.popularity = popularity;
        this.knownForDepartment = knownForDepartment;
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(Long id) {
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

    /**
     * Gets adult.
     *
     * @return the adult
     */
    public Boolean getAdult() {
        return adult;
    }

    /**
     * Sets adult.
     *
     * @param adult the adult
     */
    public void setAdult(Boolean adult) {
        this.adult = adult;
    }

    /**
     * Gets profile path.
     *
     * @return the profile path
     */
    public String getProfilePath() {
        return profilePath;
    }

    /**
     * Sets profile path.
     *
     * @param profilePath the profile path
     */
    public void setProfilePath(String profilePath) {
        this.profilePath = profilePath;
    }

    /**
     * Gets popularity.
     *
     * @return the popularity
     */
    public Double getPopularity() {
        return popularity;
    }

    /**
     * Sets popularity.
     *
     * @param popularity the popularity
     */
    public void setPopularity(Double popularity) {
        this.popularity = popularity;
    }

    /**
     * Gets known for department.
     *
     * @return the known for department
     */
    public String getKnownForDepartment() {
        return knownForDepartment;
    }

    /**
     * Sets known for department.
     *
     * @param knownForDepartment the known for department
     */
    public void setKnownForDepartment(String knownForDepartment) {
        this.knownForDepartment = knownForDepartment;
    }
}
