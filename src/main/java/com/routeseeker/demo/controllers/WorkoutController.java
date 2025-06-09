package com.routeseeker.demo.controllers;
import com.routeseeker.demo.dto.WorkoutRequest;
import com.routeseeker.demo.dto.WorkoutResponse;
import com.routeseeker.demo.exceptions.UserNotFound;
import com.routeseeker.demo.model.AppUser;
import com.routeseeker.demo.security.UserService;
import com.routeseeker.demo.service.WorkoutService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final UserService userService;

    public WorkoutController(WorkoutService workoutService, UserService userService) {
        this.workoutService = workoutService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<WorkoutResponse>> getAllWorkouts() {
        return ResponseEntity.ok(workoutService.getAllWorkouts());
    }

    @GetMapping("/user")
    public ResponseEntity<List<WorkoutResponse>> getWorkoutsByUser() throws UserNotFound {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        AppUser appUser = userService.findByUsername(username);
        Long userId = appUser.getId();

        return ResponseEntity.ok(workoutService.getWorkoutsByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<Long> createWorkout(@RequestBody WorkoutRequest workoutReq) throws UserNotFound {
        Long id = workoutService.saveWorkout(workoutReq);
        return ResponseEntity.ok(id);
    }
}
