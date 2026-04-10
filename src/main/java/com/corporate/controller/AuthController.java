package com.corporate.controller;

import com.corporate.dto.AuthenticationRequest;
import com.corporate.dto.AuthenticationResponse;
import com.corporate.entity.Role;
import com.corporate.entity.User;
import com.corporate.repository.UserRepository;
import com.corporate.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Login endpoint - Generates JWT token
     */
    @PostMapping({"/login", "/auth/login"})
    public ResponseEntity<?> authenticateUser(@RequestBody AuthenticationRequest loginRequest) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Generate JWT token
            String token = jwtTokenProvider.generateToken(authentication);

            // Get user details
            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            AuthenticationResponse response = AuthenticationResponse.builder()
                    .token(token)
                    .username(user.getUsername())
                    .role(user.getRole().toString())
                    .message("Login successful")
                    .build();

            log.info("User {} logged in successfully", loginRequest.getUsername());
            return ResponseEntity.ok(response);

        } catch (AuthenticationException ex) {
            log.error("Authentication failed for user: {}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthenticationResponse(null, null, null, "Invalid username or password"));
        }
    }

    /**
     * Register endpoint - Create new user (for testing purposes)
     */
    @PostMapping({"/register", "/auth/register"})
    public ResponseEntity<?> registerUser(@RequestBody AuthenticationRequest signUpRequest) {
        // Check if user already exists
        if (userRepository.findByUsername(signUpRequest.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthenticationResponse(null, null, null, "Username already exists"));
        }

        // Create new user with EMPLOYEE role by default
        User user = User.builder()
                .username(signUpRequest.getUsername())
                .password(passwordEncoder.encode(signUpRequest.getPassword()))
                .role(Role.EMPLOYEE)
                .enabled(true)
                .build();

        userRepository.save(user);

        log.info("User {} registered successfully", signUpRequest.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthenticationResponse(null, signUpRequest.getUsername(), 
                        Role.EMPLOYEE.toString(), "Registration successful"));
    }

    /**
     * Validate token endpoint
     */
    @GetMapping({"/validate", "/auth/validate"})
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String bearerToken) {
        try {
            if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid token format");
            }

            String token = bearerToken.substring(7);
            boolean isValid = jwtTokenProvider.validateToken(token);

            if (isValid) {
                String username = jwtTokenProvider.getUsernameFromToken(token);
                String role = jwtTokenProvider.getRoleFromToken(token);
                return ResponseEntity.ok()
                        .body(new AuthenticationResponse(token, username, role, "Token is valid"));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new AuthenticationResponse(null, null, null, "Invalid token"));
            }
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthenticationResponse(null, null, null, "Token validation failed"));
        }
    }
}
