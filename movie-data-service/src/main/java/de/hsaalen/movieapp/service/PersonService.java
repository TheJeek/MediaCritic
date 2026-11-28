/**
 * PersonService.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.hsaalen.movieapp.dto.PersonDTO;
import reactor.core.publisher.Mono;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The type Person service.
 */
@Service
public class PersonService {

    private final ObjectMapper objectMapper;
    private final WebClient webClient;
    private final String tmdbUrlPrefix = "http://tmdb-integration-service:8001/api/";

    /**
     * Instantiates a new Person service.
     *
     * @param objectMapper the object mapper
     * @param webclient    the web client
     */
    public PersonService(ObjectMapper objectMapper, WebClient webclient) {
        this.objectMapper = objectMapper;
        this.webClient = webclient;
    }

    /**
     * Helper method that encapsulates WebClient calls with proper error handling
     * 
     * @param url The URL to fetch data from
     * @return Mono<String> with the response body as string
     */
    private String useWebClient(String url) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .switchIfEmpty(Mono.error(
                        new RuntimeException("Empty response from " + url)))
                .doOnError(error -> System.err.println("WebClient error for URL " + url + ": " + error.getMessage()))
                .onErrorMap(ex -> {
                    if (ex instanceof WebClientResponseException webEx) {
                        return new RuntimeException(
                                "Failed to fetch from " + url
                                        + " (HTTP " + webEx.getStatusCode().value() + "): "
                                        + webEx.getMessage(),
                                ex);
                    }

                    return new RuntimeException(
                            "Failed to fetch from " + url + ": " + ex.getMessage(), ex);
                })
                .block();
    }

    /**
     * Search person list.
     *
     * @param query the query
     * @param page  the page
     * @return the list
     */
    @Transactional
    public List<PersonDTO> searchPerson(String query, Integer page) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(tmdbUrlPrefix + "tmdb/person/search")
                    .queryParam("query", query)
                    .queryParamIfPresent("page", Optional.ofNullable(page))
                    .build()
                    .toUriString();

            String searchedPersonJSON = useWebClient(url);

            JsonNode rootNode = objectMapper.readTree(searchedPersonJSON);
            JsonNode resultsNode = rootNode.path("results");

            List<PersonDTO> peopleFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode personNode : resultsNode) {
                    PersonDTO person = new PersonDTO(
                            personNode.path("id").asLong(),
                            personNode.path("name").asText(),
                            personNode.path("adult").asBoolean(),
                            personNode.path("profile_path").asText(),
                            personNode.path("popularity").asDouble(),
                            personNode.path("known_for_department").asText());
                    peopleFromTmdb.add(person);
                }
            }
            return peopleFromTmdb;
        } catch (IOException e) {
            System.err.println("Error parsing searched person JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Gets person.
     *
     * @param personId the person id
     * @return the person
     */
    public PersonDTO getPerson(Long personId) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(tmdbUrlPrefix + "tmdb/person/" + personId)
                    .build()
                    .toUriString();

            String personJSON = useWebClient(url);

            JsonNode rootNode = objectMapper.readTree(personJSON);

            PersonDTO person = new PersonDTO(
                    rootNode.path("id").asLong(),
                    rootNode.path("name").asText(),
                    rootNode.path("adult").asBoolean(),
                    rootNode.path("profile_path").asText(),
                    rootNode.path("popularity").asDouble(),
                    rootNode.path("known_for_department").asText());

            return person;
        } catch (IOException e) {
            System.err.println("Error parsing searched person JSON: " + e.getMessage());
            return null;
        }
    }
}
