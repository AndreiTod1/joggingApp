package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.AppUser;
import com.routeseeker.demo.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {
    List<Workout> findByUserId(Long userId);

    Long user(AppUser user);
}
