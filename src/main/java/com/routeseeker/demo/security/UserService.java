package com.routeseeker.demo.security;

import com.routeseeker.demo.dto.RegistrationRequest;
import com.routeseeker.demo.model.AppUser;
import com.routeseeker.demo.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Register a new user
 */
@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Register a new user based on the data from the dto. If the username already exists, throw IllegalArgumentException.
     */
    public AppUser registerNewUser(RegistrationRequest request) {
        // Verify existing user
        Optional<AppUser> existing = userRepository.findByUsername(request.getUsername());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Username \"" + request.getUsername() + "\" not available.");
        }

        // Create AppUser entity
        AppUser newUser = new AppUser();
        newUser.setUsername(request.getUsername());
        // BCrypt
        String encodedPass = passwordEncoder.encode(request.getPassword());
        newUser.setPassword(encodedPass);

        // implicit role
        newUser.setRole("ROLE_USER");

        return userRepository.save(newUser);
    }

    public AppUser findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}

