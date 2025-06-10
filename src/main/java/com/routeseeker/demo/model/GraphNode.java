package com.routeseeker.demo.model;

// src/main/java/com/example/routes/graph/GraphNode.java

import jakarta.persistence.*;

@Entity
@Table(name = "graph_node")
public class GraphNode {

    @Id
    @Column(name = "location_id")
    private Long locationId;

    @Column(name = "is_active")
    private Boolean isActive;

    @OneToOne
    @JoinColumn(name = "location_id", insertable = false, updatable = false)
    private Location location;

    public GraphNode() {}

    public GraphNode(Long locationId, Boolean isActive) {
        this.locationId = locationId;
        this.isActive = isActive;
    }

    public Long getLocationId() {
        return locationId;
    }

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public Location getLocation() {
        return location;
    }
    public void setLocation(Location location) {
        this.location = location;
    }
    public Long getCityId() {
        return location != null ? location.getCityId() : null;
    }


}

