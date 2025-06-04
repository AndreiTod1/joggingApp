package com.routeseeker.demo.graph;


import com.routeseeker.demo.model.GraphEdge;
import com.routeseeker.demo.model.GraphNode;
import com.routeseeker.demo.repository.GraphEdgeRepository;
import com.routeseeker.demo.repository.GraphNodeRepository;
import org.jgrapht.Graph;
import org.jgrapht.alg.cycle.JohnsonSimpleCycles;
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
     *
     * @param targetDistance total target distance
     * @return List of cycle, Evey cycle is a List<Long> first node is indexed by 0 , it doesn't repeat in the end
     */
    @Transactional(readOnly = true)
    public List<List<Long>> findCyclesByTotalDistance(BigDecimal targetDistance) {
        double target = targetDistance.doubleValue();

        List<GraphNode> allNodes = nodeRepo.findAll();

        Graph<Long, DefaultWeightedEdge> graph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);

        for (GraphNode node : allNodes) {
            graph.addVertex(node.getLocationId());
        }

        List<GraphEdge> allEdges = edgeRepo.findAll();
        for (GraphEdge e : allEdges) {
            Long src = e.getSourceId();
            Long tgt = e.getTargetId();

            if (graph.containsVertex(src) && graph.containsVertex(tgt)) {
                DefaultWeightedEdge we = graph.addEdge(src, tgt);
                if (we != null) {
                    graph.setEdgeWeight(we, e.getDistance().doubleValue());
                }
                DefaultWeightedEdge wt = graph.addEdge(tgt, src);
                if (wt != null) {
                    graph.setEdgeWeight(wt, e.getDistance().doubleValue());
                }
            }
        }

        JohnsonSimpleCycles<Long, DefaultWeightedEdge> johnson = new JohnsonSimpleCycles<>(graph);
        List<List<Long>> allCycles = johnson.findSimpleCycles();

        List<List<Long>> resultCycles = new ArrayList<>();
        double epsilon = 200; //

        for (List<Long> rawCycle : allCycles) {
            int n = rawCycle.size();
            if (n < 2) {
                continue;
            }

            double sumWeights = 0.0;
            boolean missingEdge = false;

            for (int i = 0; i < n - 1; i++) {
                Long u = rawCycle.get(i);
                Long v = rawCycle.get(i + 1);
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

            if (Math.abs(sumWeights - target) < epsilon) {
                resultCycles.add(rawCycle);
            }
        }

        return resultCycles;
    }
}