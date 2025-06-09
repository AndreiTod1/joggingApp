package com.routeseeker.demo.controllers;

import com.routeseeker.demo.dto.LeaderboardResponse;
import com.routeseeker.demo.service.LeaderboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController()
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    public ResponseEntity<List<LeaderboardResponse>> GetLeaderboard() {
        return ResponseEntity.ok(leaderboardService.getLeaderboard());
    }
}
