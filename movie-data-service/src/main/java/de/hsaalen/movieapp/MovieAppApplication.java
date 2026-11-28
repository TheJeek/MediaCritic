/**
 * MovieAppApplication.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Primary;

/**
 * Main application class for the movie review backend service.
 * Configures Spring Boot application, component scanning, and common beans.
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "de.hsaalen.movieapp.controller",
        "de.hsaalen.movieapp.service",
        "de.hsaalen.movieapp.model",
        "de.hsaalen.movieapp.config",
        "de.hsaalen.movieapp.dto",
        "de.hsaalen.movieapp.repository",
        "de.hsaalen.movieapp.security"
})
public class MovieAppApplication {

    /**
     * Main entry point for the movie review backend application.
     *
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(MovieAppApplication.class, args);
    }

    /**
     * Creates a WebConfig bean for configuring CORS settings.
     *
     * @return A new instance of WebConfig
     */
    @Bean
    public WebConfig webConfig() {
        return new WebConfig();
    }

    /**
     * Creates the primary ObjectMapper bean for JSON serialization and
     * deserialization.
     * Configures proper handling of Java 8 date/time types.
     *
     * @return A configured ObjectMapper instance
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        // Handle JPA entity serialization properly
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

        // Disable serialization of null values
        mapper.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
