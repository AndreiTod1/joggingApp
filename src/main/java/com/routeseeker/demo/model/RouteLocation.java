package com.routeseeker.demo.model;

import jakarta.persistence.*;


@Entity
@Table(name = "saved_routes_locations")
@IdClass(RouteLocationId.class)
public class RouteLocation {

    @Id
    @Column(name = "route_id", nullable = false)
    private Long routeId;

    @Id
    @Column(name = "seq", nullable = false)
    private Long sequence;

    @Column(name = "location_id", nullable = false)
    private Long locationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private Route route;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", insertable = false, updatable = false)
    private Location location;

    public RouteLocation() {}

    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }

    public Long getSequence() { return sequence; }
    public void setSequence(Long sequence) { this.sequence = sequence; }

    public Long getLocationId() { return locationId; }
    public void setLocationId(Long locationId) { this.locationId = locationId; }

    public Route getRoute() { return route; }
    public void setRoute(Route route) { this.route = route; }
}
