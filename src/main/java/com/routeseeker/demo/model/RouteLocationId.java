package com.routeseeker.demo.model;


import java.io.Serializable;
import java.util.Objects;

public class RouteLocationId implements Serializable {
    private Long routeId;
    private Long sequence;

    public RouteLocationId() {
    }

    public RouteLocationId(Long routeId, Long sequence) {
        this.routeId = routeId;
        this.sequence = sequence;
    }

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public Long getSequence() {
        return sequence;
    }

    public void setSequence(Long sequence) {
        this.sequence = sequence;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RouteLocationId)) return false;
        RouteLocationId that = (RouteLocationId) o;
        return Objects.equals(routeId, that.routeId) &&
                Objects.equals(sequence, that.sequence);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routeId, sequence);
    }
}

