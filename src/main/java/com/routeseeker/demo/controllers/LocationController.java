package com.routeseeker.demo.controllers;

import com.routeseeker.demo.model.Location;
import com.routeseeker.demo.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    @Autowired
    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping(params = "id_list")
    public ResponseEntity<?> getCitiesById(@RequestParam("id_list") List<Long> id_list) {
        if (id_list == null || id_list.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        List<Location> locations=locationService.findAllLocationsByIdList(id_list);
        return new ResponseEntity<>(locations, HttpStatus.OK);
    }
}
