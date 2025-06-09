package com.routeseeker.demo.controllers;

import com.routeseeker.demo.service.DistanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {
    DistanceService distanceService;
    UserController(DistanceService distanceService) {
        this.distanceService = distanceService;
    }

    @GetMapping("/distance")
    public ResponseEntity<Double> getDistance() {
        return ResponseEntity.ok(distanceService.getDistance());
    }
}
