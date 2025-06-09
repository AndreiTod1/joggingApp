package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.RouteLocation;
import org.springframework.data.jpa.repository.JpaRepository;


public interface RouteLocationRepository extends JpaRepository<RouteLocation, Long> {

}
