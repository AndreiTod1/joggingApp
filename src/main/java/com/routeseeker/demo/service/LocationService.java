package com.routeseeker.demo.service;

import com.routeseeker.demo.model.Location;
import com.routeseeker.demo.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationService {
    private final LocationRepository locationRepository;

    @Autowired
    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public List<Location> findAllLocationsByIdList(List<Long> locationIds) {
        return locationRepository.findAllById(locationIds);
    }

    public List<Long> findAllLocationsByCityId(Long cityId) {
        return locationRepository.findAllIdByCityId(cityId);
    }
}
