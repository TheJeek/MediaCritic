package de.hsaalen.movieapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * The App config.
 */
@Configuration
public class AppConfig {

    /**
     * WebClient bean
     * 
     * @return the web client
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .build();
    }
} 