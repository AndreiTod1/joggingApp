package com.routeseeker.demo.controllers;

import com.routeseeker.demo.dto.Cycle;
import com.routeseeker.demo.graph.GraphService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cycles")
public class GraphController {

    private final GraphService graphService;

    @Autowired
    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    /**
     * GET /api/cycles?distance={val}
     * Find cycles with a total distance equal with {distance}.
     *
     * @param distance total distance
     */
    @GetMapping(params = "distance")
    public ResponseEntity<?> getCyclesByDistance(@RequestParam("distance") BigDecimal distance) {
        if (distance.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Distance must be > 0.");
        }

        List<List<Long>> rawCycles = graphService.findCyclesByTotalDistance(distance);
        List<Cycle> result = rawCycles.stream().map(Cycle::new).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

}