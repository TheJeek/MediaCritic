/**
 * AuthResponse.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

/**
 * The type Auth response.
 */
public class AuthResponse {
    private String token;
    private String username;
    private String message;

    /**
     * Instantiates a new Auth response.
     */
    public AuthResponse() {
    }

    /**
     * Instantiates a new Auth response.
     *
     * @param token    the token
     * @param username the username
     * @param message  the message
     */
    public AuthResponse(String token, String username, String message) {
        this.token = token;
        this.username = username;
        this.message = message;
    }

    /**
     * Gets token.
     *
     * @return the token
     */
    public String getToken() {
        return token;
    }

    /**
     * Sets token.
     *
     * @param token the token
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Gets username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets username.
     *
     * @param username the username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets message.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets message.
     *
     * @param message the message
     */
    public void setMessage(String message) {
        this.message = message;
    }
}