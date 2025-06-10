package com.routeseeker.demo.service;

import com.routeseeker.demo.dto.WorkoutRequest;
import com.routeseeker.demo.dto.WorkoutResponse;
import com.routeseeker.demo.exceptions.UserNotFound;
import com.routeseeker.demo.model.AppUser;
import com.routeseeker.demo.model.Workout;
import com.routeseeker.demo.repository.AppUserRepository;
import com.routeseeker.demo.repository.UserRepository;
import com.routeseeker.demo.repository.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final AppUserRepository appUserRepository;

    public WorkoutService(WorkoutRepository workoutRepository, AppUserRepository appUserRepository, UserRepository userRepository) {
        this.workoutRepository = workoutRepository;
        this.appUserRepository = appUserRepository;
    }

    public List<WorkoutResponse> getAllWorkouts() {
        return workoutRepository.findAll().stream()
                .map(w -> new WorkoutResponse(
                        w.getId(),
                        w.getDistance(),
                        w.getDuration(),
                        w.getDate(),
                        w.getUser().getId()
                ))
                .collect(Collectors.toList());
    }

    public List<WorkoutResponse> getWorkoutsByUserId(Long userId) throws UserNotFound {
        Optional<AppUser> appUser = appUserRepository.findById(userId);
        if (appUser.isEmpty()) {
            throw new UserNotFound(userId);
        }

        List<WorkoutResponse> list = new ArrayList<>();

        return workoutRepository.findByUserId(userId)
                .stream()
                .map(w -> new WorkoutResponse(
                        w.getId(),
                        w.getDistance(),
                        w.getDuration(),
                        w.getDate(),
                        w.getUser().getId()
                ))
                .collect(Collectors.toList());
    }

    public Long saveWorkout(WorkoutRequest workoutRequest) throws UserNotFound {
        Optional<AppUser> appUser = appUserRepository.findById(workoutRequest.getUserId());
        if (appUser.isEmpty()) {
            throw new UserNotFound(workoutRequest.getUserId());
        }

        AppUser user = appUser.get();

        Workout workout = new Workout();
        workout.setDistance(workoutRequest.getDistance());
        workout.setDuration(workoutRequest.getDuration());
        workout.setUser(appUser.get());

        Workout saved = workoutRepository.save(workout);

        Double currentTotalDistance = user.getTotalDistance();
        if (currentTotalDistance == null) {
            currentTotalDistance = 0.0;
        }
        user.setTotalDistance(currentTotalDistance + workoutRequest.getDistance());

        appUserRepository.save(user);

        return saved.getId();
    }
}
