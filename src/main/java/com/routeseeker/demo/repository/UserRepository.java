package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.AppUser;
import com.routeseeker.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
