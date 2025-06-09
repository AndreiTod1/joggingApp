package com.routeseeker.demo.service;

import com.routeseeker.demo.dto.LeaderboardResponse;
import com.routeseeker.demo.model.User;
import com.routeseeker.demo.repository.AppUserRepository;
import com.routeseeker.demo.repository.UserRepository;
import com.routeseeker.demo.security.UserService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class LeaderboardService {

    UserRepository userRepository;
    public LeaderboardService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<LeaderboardResponse> getLeaderboard() {
        return userRepository.findAll().stream()
                .map(user -> new LeaderboardResponse(
                        Math.toIntExact(user.getId()),
                        user.getUsername(),
                        user.getTotalDistance()/1000
                ))
                .sorted(Comparator.comparingDouble(LeaderboardResponse::getTotalDistance).reversed())
                .collect(Collectors.toList());
    }
}
