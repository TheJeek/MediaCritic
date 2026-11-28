/**
 * SearchController.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * REST controller for handling unified search endpoints.
 */
@RestController
@RequestMapping("/mediacritic/api/search")
public class SearchController {

    @Value("${tmdb.service.url:http://tmdb-integration-service:8001/api/tmdb}")
    private String tmdbServiceUrl;
    private WebClient webClient;

    /**
     * Instantiates a new Search controller.
     *
     * @param webclient the web client
     */
    public SearchController(WebClient webclient) {
        this.webClient = webclient;
    }

    /**
     * Performs a multi-search across movies, TV shows, and people
     */
    @GetMapping("/multi")
    public ResponseEntity<String> multiSearch(
            @RequestParam String query,
            @RequestParam(required = false) Integer page) {
        try {
            // Replace spaces with + since TMDB API expects + encoding for spaces
            String encodedQuery = query.replace(" ", "+");

            UriComponentsBuilder builder = UriComponentsBuilder
                    .fromUriString(tmdbServiceUrl + "/multi/search")
                    .queryParam("query", encodedQuery);

            if (page != null) {
                builder.queryParam("page", page);
            }

            String targetUrl = builder.toUriString();
            System.out.println("SearchController: Making request to: " + targetUrl);

            String result = webClient.get()
                    .uri(targetUrl)
                    .exchangeToMono(response -> response.bodyToMono(String.class))
                    .block();

            System.out.println("SearchController: Received response length: " + (result != null ? result.length() : 0));
            if (result != null && result.length() > 100) {
                System.out.println("SearchController: Response preview: " + result.substring(0, 100) + "...");
            } else {
                System.out.println("SearchController: Full response: " + result);
            }

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("SearchController: Error during multi-search: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("{\"error\":\"Multi-search failed\"}");
        }
    }
}
