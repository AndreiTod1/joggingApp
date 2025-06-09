package com.routeseeker.demo.controllers;


import com.routeseeker.demo.dto.SaveRouteRequest;
import com.routeseeker.demo.dto.SavedRouteResponse;
import com.routeseeker.demo.model.AppUser;
import com.routeseeker.demo.security.UserService;
import com.routeseeker.demo.service.RouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("api/routes")
public class RouteController {

    @Autowired
    private RouteService routeService;
    @Autowired
    private UserService userService;

    @PostMapping()
    public ResponseEntity<Map<String, Long>> saveRoute(@RequestBody SaveRouteRequest req) {
        Long routeId = routeService.saveRoute(req);
        return ResponseEntity.ok(Map.of("routeId", routeId));
    }

    @GetMapping
    public ResponseEntity<?> loadSavedRoutes() {
        try {

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName(); // ex: "alex"

            AppUser appUser = userService.findByUsername(username);
            Long userId = appUser.getId();

            List<SavedRouteResponse> savedRoutes = routeService.getSavedRoutesForUser(userId);

            return ResponseEntity.ok(savedRoutes);
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRoute(@PathVariable Long id) {
        try {
            boolean deleted = routeService.deleteRouteById(id);
            if (deleted) {
                return ResponseEntity.ok().body("Route deleted successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body("fatal err: " + e.getMessage());
        }
    }
}

