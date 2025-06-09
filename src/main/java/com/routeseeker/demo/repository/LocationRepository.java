package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;


public interface LocationRepository extends JpaRepository<Location, Long> {

}
