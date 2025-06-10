package com.routeseeker.demo.controllers;

import com.routeseeker.demo.dto.Cycle;
import com.routeseeker.demo.service.GraphService;
import com.routeseeker.demo.service.LocationService;
import com.routeseeker.demo.model.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cycles")
public class GraphController {

    private final GraphService graphService;
    private final LocationService locationService;

    @Autowired
    public GraphController(GraphService graphService, LocationService locationService) {
        this.graphService = graphService;
        this.locationService = locationService;
    }

    /**
     * GET /api/cycles?distance={val}
     * Find cycles with a total distance equal with {distance}.
     *
     * @param distance total distance
     */
    @GetMapping(params = "distance")
    public ResponseEntity<?> getCyclesByDistance(@RequestParam("distance") BigDecimal distance, @RequestParam("city_id") Long cityId) {
        if (distance.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Distance must be > 0.");
        }

        Map<List<Long>,Double> rawCyclesMap = graphService.findKCyclesByTotalDistance(distance,20,cityId);
        List<List<Long>> rawCycles =new ArrayList<>(rawCyclesMap.keySet());

        List<Cycle> result = rawCycles.stream()
                .map(nodeIds -> new Cycle(nodeIds,locationService.findAllLocationsByIdList(nodeIds).stream().map(Location::getName).collect(Collectors.toList()),rawCyclesMap.get(nodeIds)))
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

}