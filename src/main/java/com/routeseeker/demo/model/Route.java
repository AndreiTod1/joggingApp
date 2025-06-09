package com.routeseeker.demo.model;

import jakarta.persistence.*;
import jdk.jfr.Name;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "saved_routes")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "total_length")
    private Double totalLength;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequence ASC")
    private List<RouteLocation> locations = new ArrayList<>();


    public Route() {
    }


    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }


    public void setTotalLength(Double totalLength) {
        this.totalLength = totalLength;
    }

    public Double getTotalLength() {
        return totalLength;
    }

    public void setCreatedAt(LocalDateTime now) {
        this.createdAt = now;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public List<RouteLocation> getLocations() {
        return locations;
    }

    public void setLocations(List<RouteLocation> locations) {
        this.locations = locations;
        for (RouteLocation loc : locations) {
            loc.setRoute(this);
        }
    }

    public void addLocation(RouteLocation loc) {
        locations.add(loc);
        loc.setRoute(this);
    }

    public void removeLocation(RouteLocation loc) {
        locations.remove(loc);
        loc.setRoute(null);
    }
}
