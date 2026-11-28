/**
 * TmdbReviewPageDTO.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * The type Tmdb review page dto.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TmdbReviewPageDTO {
    private int page;
    private List<TmdbReviewDTO> results;

    @JsonProperty("total_pages")
    private int totalPages;

    @JsonProperty("total_results")
    private int totalResults;

    /**
     * Instantiates a new Tmdb review page dto.
     */
    public TmdbReviewPageDTO() {
    }

    /**
     * Instantiates a new Tmdb review page dto.
     *
     * @param page          the page
     * @param total_pages   the total pages
     * @param total_results the total results
     * @param results       the results
     */
    public TmdbReviewPageDTO(int page, int total_pages, int total_results, List<TmdbReviewDTO> results) {
        this.page = page;
        this.totalPages = total_pages;
        this.totalResults = total_results;
        this.results = results;
    }

    /**
     * Gets page.
     *
     * @return the page
     */
    // Getters and Setters
    public int getPage() {
        return page;
    }

    /**
     * Sets page.
     *
     * @param page the page
     */
    public void setPage(int page) {
        this.page = page;
    }

    /**
     * Gets total pages.
     *
     * @return the total pages
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Sets total pages.
     *
     * @param total_pages the total pages
     */
    public void setTotalPages(int total_pages) {
        this.totalPages = total_pages;
    }

    /**
     * Gets total results.
     *
     * @return the total results
     */
    public int getTotalResults() {
        return totalResults;
    }

    /**
     * Sets total results.
     *
     * @param total_results the total results
     */
    public void setTotalResults(int total_results) {
        this.totalResults = total_results;
    }

    /**
     * Gets results.
     *
     * @return the results
     */
    public List<TmdbReviewDTO> getResults() {
        return results;
    }

    /**
     * Sets results.
     *
     * @param results the results
     */
    public void setResults(List<TmdbReviewDTO> results) {
        this.results = results;
    }
}
