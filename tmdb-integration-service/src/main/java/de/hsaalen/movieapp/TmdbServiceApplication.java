package de.hsaalen.movieapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Main application class for the TMDB service microservice.
 * This service provides a wrapper around The Movie Database (TMDB) API.
 */
@SpringBootApplication
public class TmdbServiceApplication {

    /**
     * Main entry point for the TMDB service application.
     *
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(TmdbServiceApplication.class, args);
    }

    /**
     * Provides an ObjectMapper bean if none is already defined in the context.
     * Used for JSON serialization and deserialization.
     *
     * @return A new instance of ObjectMapper
     */
    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper tmdbObjectMapper() {
        return new ObjectMapper();
    }
}
