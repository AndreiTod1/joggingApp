package com.routeseeker.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

public class SavedRouteResponse {
    private Long id;
    private String name;
    private double totalLength;
    private LocalDateTime createdAt;
    private List<Integer> path;
    private List<String> locationNames;

    public SavedRouteResponse() {
    }

    public SavedRouteResponse(Long id, String name, double totalLength, LocalDateTime createdAt, List<Integer> path, List<String> locationNames) {
        this.id = id;
        this.name = name;
        this.totalLength = totalLength;
        this.createdAt = createdAt;
        this.path = path;
        this.locationNames = locationNames;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getTotalLength() {
        return totalLength;
    }

    public void setTotalLength(double totalLength) {
        this.totalLength = totalLength;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<Integer> getPath() {
        return path;
    }

    public void setPath(List<Integer> path) {
        this.path = path;
    }

    public List<String> getLocationNames() {
        return locationNames;
    }

    public void setLocationNames(List<String> locationNames) {
        this.locationNames = locationNames;
    }
}
