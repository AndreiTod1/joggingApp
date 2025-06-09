package com.routeseeker.demo.service;


import com.routeseeker.demo.dto.SaveRouteRequest;
import com.routeseeker.demo.dto.SavedRouteResponse;
import com.routeseeker.demo.model.Route;
import com.routeseeker.demo.model.RouteLocation;
import com.routeseeker.demo.repository.RouteLocationRepository;
import com.routeseeker.demo.repository.RouteRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RouteService {

    private final RouteRepository routeRepository;
    private final RouteLocationRepository routeLocationRepository;

    public RouteService(RouteRepository routeRepository, RouteLocationRepository routeLocationRepository) {
        this.routeRepository = routeRepository;
        this.routeLocationRepository = routeLocationRepository;
    }

    @Transactional
    public Long saveRoute(SaveRouteRequest req) {

        Route route = new Route(req.getUserId(), req.getName(), req.getTotalLength(), LocalDateTime.now());

        Route savedRoute = routeRepository.save(route);

        List<RouteLocation> routeLocations = new ArrayList<>();
        for (int i = 0; i < req.getPath().size(); i++) {
            routeLocations.add(new RouteLocation(savedRoute.getId(), (long) i, req.getPath().get(i).longValue()));
        }

        routeLocationRepository.saveAll(routeLocations);

        return savedRoute.getId();
    }

    public List<SavedRouteResponse> getSavedRoutesForUser(Long userId) {
        List<Route> routes = routeRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<SavedRouteResponse> responses = new ArrayList<>();
        for (Route route : routes) {
            List<Object[]> locationData = routeLocationRepository.findRouteLocationsWithNames(route.getId());

            List<Integer> pathIds = new ArrayList<>();
            List<String> locationNames = new ArrayList<>();

            for (Object[] row : locationData) {
                pathIds.add(((Long) row[1]).intValue());
                locationNames.add((String) row[2]);
            }

            responses.add(new SavedRouteResponse(
                    route.getId(),
                    route.getName(),
                    route.getTotalLength(),
                    route.getCreatedAt(),
                    pathIds,
                    locationNames
            ));
        }

        return responses;
    }

    public boolean deleteRouteById(Long routeId) {
        if (routeRepository.existsById(routeId)) {
            routeRepository.deleteById(routeId);
            return true;
        }
        return false;
    }
}