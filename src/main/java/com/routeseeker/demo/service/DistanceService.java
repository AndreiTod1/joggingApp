package com.routeseeker.demo.service;

import com.routeseeker.demo.exceptions.UserNotFound;
import com.routeseeker.demo.model.User;
import com.routeseeker.demo.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DistanceService {
    private final UserRepository userRepository;
    public DistanceService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Double getDistance() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Optional<User> user = userRepository.findByUsername(username);

        if (user.isEmpty()) {
            throw new UserNotFound();
        }

        return user.get().getTotalDistance();
    }
}
