/**
 * WebConfig.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.logging.Logger;

/**
 * Configuration class for web-related settings in the backend service.
 * Handles Cross-Origin Resource Sharing (CORS) configuration for API endpoints.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * The Logger.
     */
    static final Logger logger = Logger.getLogger(WebConfig.class.getName());

    /**
     * Configures CORS settings for API endpoints.
     * Allows frontend applications running on localhost:3000 to access the backend API.
     *
     * @param registry The CorsRegistry to add mappings to
     */
    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        logger.info("WebConfig: CORS configuration is now primarily handled by SecurityConfig.");
    }
}


