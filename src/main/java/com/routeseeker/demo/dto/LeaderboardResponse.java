package com.routeseeker.demo.dto;

public class LeaderboardResponse {
    private Integer id;
    private String username;
    private Double totalDistance;

    public LeaderboardResponse(Integer id, String username, Double totalDistance) {
        this.id = id;
        this.username = username;
        this.totalDistance = totalDistance;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public Double getTotalDistance() {
        return totalDistance;
    }
    public void setTotalDistance(Double totalDistance) {
        this.totalDistance = totalDistance;
    }
}
