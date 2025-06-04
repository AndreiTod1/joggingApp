package com.routeseeker.demo.dto;

import java.util.List;

public class Cycle {
    private List<Long> nodeIds;

    public Cycle() {}

    public Cycle(List<Long> nodeIds) {
        this.nodeIds = nodeIds;
    }

    public List<Long> getNodeIds() {
        return nodeIds;
    }

    public void setNodeIds(List<Long> nodeIds) {
        this.nodeIds = nodeIds;
    }
}

