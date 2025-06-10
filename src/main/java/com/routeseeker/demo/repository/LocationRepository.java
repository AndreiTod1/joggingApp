package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface LocationRepository extends JpaRepository<Location, Long> {

    List<Long> findAllIdByCityId(Long cityId);
}
