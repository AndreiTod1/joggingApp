package com.routeseeker.demo.controllers;

import com.routeseeker.demo.model.City;
import com.routeseeker.demo.repository.CityRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cities")
public class CitiesController {
    private final CityRepository cityRepository;
    public CitiesController(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }


    @GetMapping
    public List<City> getCities() {
        return cityRepository.findAll();
    }

}
