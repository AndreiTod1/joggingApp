package com.routeseeker.demo.dto;

import java.util.List;

public class Cycle {
    private List<Long> nodeIds;
    private List<String> locationNames;
    private Double totalDistance;


    public Cycle(List<Long> nodeIds, List<String> locationNames, Double totalDistance) {
        this.nodeIds = nodeIds;
        this.locationNames = locationNames;
        this.totalDistance = totalDistance;
    }

    public List<Long> getNodeIds() {
        return nodeIds;
    }

    public void setNodeIds(List<Long> nodeIds) {
        this.nodeIds = nodeIds;
    }
    public List<String> getLocationNames() {
        return locationNames;
    }
    public void setLocationNames(List<String> locationNames) {
        this.locationNames = locationNames;
    }
    public Double getTotalDistance() {
        return totalDistance;
    }
    public void setTotalDistance(Double totalDistance) {
        this.totalDistance = totalDistance;
    }
}

