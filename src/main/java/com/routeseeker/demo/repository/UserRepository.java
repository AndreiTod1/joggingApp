package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
               update AppUser u
                  set u.totalDistance = coalesce(u.totalDistance, 0) + :dist
                where u.id = :uid
            """)
    void incrementDistance(@Param("uid") long userId, @Param("dist") double distance);
}
