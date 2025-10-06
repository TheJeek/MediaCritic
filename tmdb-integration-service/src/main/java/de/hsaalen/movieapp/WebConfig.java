/**
 * WebConfig.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.logging.Logger;


/**
 * Configuration class for web-related settings.
 * Provides CORS configuration for the TMDB microservice.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * The Logger.
     */
    static final Logger logger = Logger.getLogger(WebConfig.class.getName());

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        logger.info("Applying CORS configuration for /api/**");

        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);

        logger.info("CORS configuration applied!");
    }


}
