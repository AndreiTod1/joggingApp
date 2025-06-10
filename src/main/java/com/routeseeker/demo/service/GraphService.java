package com.routeseeker.demo.service;

import com.routeseeker.demo.model.GraphEdge;
import com.routeseeker.demo.model.GraphNode;
import com.routeseeker.demo.repository.GraphEdgeRepository;
import com.routeseeker.demo.repository.GraphNodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class GraphService {

    private final GraphNodeRepository nodeRepo;
    private final GraphEdgeRepository edgeRepo;
    LocationService locationService;

    private static final double EPSILON = 100.0; //tolerance
    private static final int MAX_DEPTH = 15;

    @Autowired
    public GraphService(GraphNodeRepository nodeRepo, GraphEdgeRepository edgeRepo, LocationService locationService) {
        this.nodeRepo = nodeRepo;
        this.edgeRepo = edgeRepo;
        this.locationService = locationService;
    }

    private record Edge(long to, double weight) {
    }

    /**
     * Find first k cycles with a total length in (targetDistance ± EPSILON).
     *
     * @param targetDistance target-distance
     * @param k              maximum number of cycles
     * @return map  <cycles, length>
     */
    @Transactional(readOnly = true)
    public Map<List<Long>, Double> findKCyclesByTotalDistance(BigDecimal targetDistance, int k, Long cityId) {

        // build adjacency list
        Map<Long, List<Edge>> adj = buildAdjacency(cityId);

        double target = targetDistance.doubleValue();
        Map<List<Long>, Double> result = new LinkedHashMap<>();
        Set<String> canonSeen = new HashSet<>();

        //DFS from every node until we have k cycles
        for (long start : adj.keySet()) {
            boolean done = dfs(start, start, 0.0, new ArrayDeque<>(), new HashSet<>(), adj, target, k, result, canonSeen);
            if (done) break;
        }
        return result;
    }

    /**
     * DFS recursive
     *
     * @return true at k cycles
     */
    private boolean dfs(long start, long current, double acc, Deque<Long> path, Set<Long> onPath, Map<Long, List<Edge>> adj, double target, int k, Map<List<Long>, Double> result, Set<String> canonSeen) {

        path.addLast(current);
        onPath.add(current);

        // we got back to start & cycle has ≥2 edges
        if (current == start && path.size() > 1) {
            if (Math.abs(acc - target) <= EPSILON) {
                List<Long> cycle = new ArrayList<>(path);
                String canon = canonicalForm(cycle);
                if (canonSeen.add(canon)) {
                    result.put(cycle, round2(acc));
                    if (result.size() == k) {
                        return true;
                    }
                }
            }
            // don't continue cycle extension
            path.removeLast();
            onPath.remove(current);
            return false;
        }

        // pruning
        if (path.size() > MAX_DEPTH || acc - target > EPSILON) {
            path.removeLast();
            onPath.remove(current);
            return false;
        }

        //explore neighbors
        for (Edge e : adj.getOrDefault(current, List.of())) {
            if (path.size() == 1 && e.to == start) continue; // (start→start)
            if (!onPath.contains(e.to) || (e.to == start && path.size() > 1)) {
                boolean done = dfs(start, e.to, acc + e.weight, path, onPath, adj, target, k, result, canonSeen);
                if (done) return true; // stop
            }
        }

        path.removeLast();
        onPath.remove(current);
        return false;
    }

    /**
     * create bidirectional adjacency
     */
    private Map<Long, List<Edge>> buildAdjacency(Long cityId) {
        Map<Long, List<Edge>> adj = new HashMap<>();

        for (GraphNode n : nodeRepo.findAll()) {
            if (Objects.equals(n.getCityId(), cityId)) {
                adj.put(n.getLocationId(), new ArrayList<>());
            }
        }

        Set<String> seen = new HashSet<>();
        for (GraphEdge e : edgeRepo.findAll()) {
            long u = e.getSourceId(), v = e.getTargetId();
            if (!adj.containsKey(u) || !adj.containsKey(v)) continue;
            double w = e.getDistance().doubleValue();
            String fwd = u + "_" + v, rev = v + "_" + u;
            if (seen.add(fwd)) adj.get(u).add(new Edge(v, w));
            if (seen.add(rev)) adj.get(v).add(new Edge(u, w));
        }
        return adj;
    }

    /**
     * Canonical form: min id first
     */
    private String canonicalForm(List<Long> cycle) {
        int n = cycle.size(), minIdx = 0;
        for (int i = 1; i < n; i++) if (cycle.get(i) < cycle.get(minIdx)) minIdx = i;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(cycle.get((minIdx + i) % n)).append(',');
        }
        return sb.toString();
    }

    private static double round2(double d) {
        return Math.round(d * 100.0) / 100.0;
    }

}