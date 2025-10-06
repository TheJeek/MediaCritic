/**
 * AuthController.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.controller;

import de.hsaalen.movieapp.dto.AuthResponse;
import de.hsaalen.movieapp.dto.LoginRequest;
import de.hsaalen.movieapp.dto.RegisterRequest;
import de.hsaalen.movieapp.model.Users;
import de.hsaalen.movieapp.security.JwtUtil;
import de.hsaalen.movieapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")

public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest loginRequest) {
        boolean isValid = userService.checkLogin(loginRequest.getUsername(), loginRequest.getPassword());

        if (isValid) {
            String token = jwtUtil.generateToken(loginRequest.getUsername());
            return ResponseEntity.ok(new AuthResponse(token, loginRequest.getUsername(), "Login successful"));
        } else {
            return ResponseEntity.status(401).body(new AuthResponse(null, null, "Invalid credentials"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest registerRequest) {
        // Check if username already exists
        if (userService.getUserbyUsername(registerRequest.getUsername()).isPresent()) {
            return ResponseEntity.status(400).body(new AuthResponse(null, null, "Username already exists"));
        }

        // Create new user
        Users newUser = new Users(registerRequest.getUsername(), registerRequest.getPassword());
        userService.createUser(newUser);

        // Generate token for immediate login
        String token = jwtUtil.generateToken(registerRequest.getUsername());
        return ResponseEntity.ok(new AuthResponse(token, registerRequest.getUsername(), "Registration successful"));
    }

    @PostMapping("/validate")
    public ResponseEntity<AuthResponse> validateToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                String username = jwtUtil.extractUsername(token);
                if (jwtUtil.validateToken(token, username)) {
                    return ResponseEntity.ok(new AuthResponse(token, username, "Token valid"));
                }
            } catch (Exception e) {
                return ResponseEntity.status(401).body(new AuthResponse(null, null, "Invalid token"));
            }
        }
        return ResponseEntity.status(401).body(new AuthResponse(null, null, "Invalid token"));
    }
}