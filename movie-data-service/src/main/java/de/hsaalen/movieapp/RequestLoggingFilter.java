/**
 * RequestLoggingFilter.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * The type Request logging filter.
 */
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        System.out.println("Incoming: " + request.getMethod() + " " + request.getRequestURI());
        filterChain.doFilter(request, response);
    }
}
