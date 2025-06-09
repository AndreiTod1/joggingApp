package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.RouteLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface RouteLocationRepository extends JpaRepository<RouteLocation, Long> {
    List<RouteLocation> findByRouteIdOrderBySequenceAsc(Long routeId);

    @Query("SELECT rl.sequence, rl.locationId, l.name " +
            "FROM RouteLocation rl " +
            "JOIN Location l ON rl.locationId = l.id " +
            "WHERE rl.routeId = :routeId " +
            "ORDER BY rl.sequence ASC")
    List<Object[]> findRouteLocationsWithNames(@Param("routeId") Long routeId);
}
