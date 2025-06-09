package com.routeseeker.demo.service;

import com.routeseeker.demo.model.GraphEdge;
import com.routeseeker.demo.model.GraphNode;
import com.routeseeker.demo.repository.GraphEdgeRepository;
import com.routeseeker.demo.repository.GraphNodeRepository;
import org.jgrapht.Graph;
import org.jgrapht.alg.cycle.TarjanSimpleCycles;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class GraphService {

    private final GraphNodeRepository nodeRepo;
    private final GraphEdgeRepository edgeRepo;

    @Autowired
    public GraphService(GraphNodeRepository nodeRepo, GraphEdgeRepository edgeRepo) {
        this.nodeRepo = nodeRepo;
        this.edgeRepo = edgeRepo;
    }

    /**
     * Find all cycles with a (approximate) equal distance to targetDistance
     * @param targetDistance total target distance
     * @return List of cycle
     */
    @Transactional(readOnly = true)
    public Map<List<Long>,Double> findCyclesByTotalDistance(BigDecimal targetDistance) {
        double target = targetDistance.doubleValue();

        List<GraphNode> allNodes = nodeRepo.findAll();
        Graph<Long, DefaultWeightedEdge> graph =
                new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);

        for (GraphNode node : allNodes) {
            graph.addVertex(node.getLocationId());
        }

        List<GraphEdge> allEdges = edgeRepo.findAll();
        Set<String> seen = new HashSet<>();

        for (GraphEdge e : allEdges) {
            Long src = e.getSourceId();
            Long tgt = e.getTargetId();

            if (!graph.containsVertex(src) || !graph.containsVertex(tgt)) {
                continue;
            }

            String keyForward = src + "_" + tgt;
            if (!seen.contains(keyForward)) {
                seen.add(keyForward);
                DefaultWeightedEdge we = graph.addEdge(src, tgt);
                graph.setEdgeWeight(we, e.getDistance().doubleValue());
            }

            String keyReverse = tgt + "_" + src;
            if (!seen.contains(keyReverse)) {
                seen.add(keyReverse);
                DefaultWeightedEdge wt = graph.addEdge(tgt, src);
                graph.setEdgeWeight(wt, e.getDistance().doubleValue());
            }
        }

        TarjanSimpleCycles<Long, DefaultWeightedEdge> cycleFinder = new TarjanSimpleCycles<>(graph);
        List<List<Long>> allCycles = cycleFinder.findSimpleCycles();


        //  filter
        Map<List<Long>,Double> resultCycles = new HashMap<>();
        double epsilon = 100;

        for (List<Long> rawCycle : allCycles) {
            int n = rawCycle.size();
            if (n < 2) {
                continue;
            }

            double sumWeights = 0.0;
            boolean missingEdge = false;

            for (int i = 0; i < n; i++) {
                Long u = rawCycle.get(i);
                Long v = (i == n - 1) ? rawCycle.getFirst() : rawCycle.get(i + 1);
                DefaultWeightedEdge we = graph.getEdge(u, v);
                if (we == null) {
                    missingEdge = true;
                    break;
                }
                sumWeights += graph.getEdgeWeight(we);
            }
            if (missingEdge) {
                continue;
            }

            double rounded = Math.round(sumWeights * 100.0) / 100.0;
            if (Math.abs(sumWeights - target) < epsilon) {
                resultCycles.put(rawCycle,rounded);
            }
        }

        return resultCycles;
    }
}
