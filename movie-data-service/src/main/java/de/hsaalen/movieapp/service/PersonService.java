/**
 * PersonService.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.hsaalen.movieapp.dto.PersonDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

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
    private final RestTemplate restTemplate;
    private final String tmdbUrlPrefix = "http://tmdb-integration-service:8001/api/";

    /**
     * Instantiates a new Person service.
     *
     * @param objectMapper the object mapper
     * @param restTemplate the rest template
     */
    @Autowired
    public PersonService(ObjectMapper objectMapper, RestTemplate restTemplate) {
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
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
                    .fromHttpUrl(tmdbUrlPrefix + "tmdb/person/search")
                    .queryParam("query", query)
                    .queryParamIfPresent("page", Optional.ofNullable(page))
                    .build()
                    .toUriString();

            RestTemplate restTemplate = new RestTemplate();
            String searchedPersonJSON = restTemplate.getForObject(url, String.class);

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
                            personNode.path("known_for_department").asText()
                    );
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
                    .fromHttpUrl(tmdbUrlPrefix + "tmdb/person/" + personId)
                    .build()
                    .toUriString();

            RestTemplate restTemplate = new RestTemplate();
            String personJSON = restTemplate.getForObject(url, String.class);

            JsonNode rootNode = objectMapper.readTree(personJSON);

            PersonDTO person = new PersonDTO(
                    rootNode.path("id").asLong(),
                    rootNode.path("name").asText(),
                    rootNode.path("adult").asBoolean(),
                    rootNode.path("profile_path").asText(),
                    rootNode.path("popularity").asDouble(),
                    rootNode.path("known_for_department").asText()
            );

            return person;
        } catch (IOException e) {
            System.err.println("Error parsing searched person JSON: " + e.getMessage());
            return null;
        }
    }
}
