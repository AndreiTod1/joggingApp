package com.routeseeker.demo.controllers;

import com.routeseeker.demo.dto.LoginRequest;
import com.routeseeker.demo.dto.LoginResponse;
import com.routeseeker.demo.model.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import com.routeseeker.demo.security.CustomUserDetailsService;
import com.routeseeker.demo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.routeseeker.demo.dto.RegistrationRequest;
import com.routeseeker.demo.security.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;

import java.util.HashMap;
import java.util.Map;


/**
 * Controller used for auth
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Log into application")
    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody LoginRequest authenticationRequest) throws Exception {
        authenticate(authenticationRequest.getUsername(), authenticationRequest.getPassword());

        final UserDetails userDetails = userDetailsService.loadUserByUsername(authenticationRequest.getUsername());
        final String token = jwtUtil.generateToken(userDetails);

        AppUser appUser = userService.findByUsername(authenticationRequest.getUsername());
        Long userId = appUser.getId();

        return ResponseEntity.ok(new LoginResponse(token,userId));
    }

    private void authenticate(String username, String password) throws Exception {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        }
    }

    /**
     * Endpoint for registration.
     * Receives a JSON with  "username": "...", "password":"..."
     * Returns 201 CREATED on success, with a minimal JSON with the user's id and username.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegistrationRequest request, BindingResult bindingResult) {
        // validate entry
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
            return ResponseEntity.badRequest().body(errors);
        }

        try {
            // call register service
            AppUser created = userService.registerNewUser(request);

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("id", created.getId());
            responseBody.put("username", created.getUsername());
            responseBody.put("role", created.getRole());

            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
        } catch (IllegalArgumentException ex) {
            Map<String, String> error = new HashMap<>();
            error.put("error", ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        } catch (Exception ex) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Registration failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

}