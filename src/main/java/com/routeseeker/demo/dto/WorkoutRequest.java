package com.routeseeker.demo.dto;

public class WorkoutRequest {
    private Long userId;
    private Double distance;
    private Integer duration;

    public WorkoutRequest() {

    }

    public WorkoutRequest(Long userId, Double distance, Integer duration) {
        this.userId = userId;
        this.distance = distance;
        this.duration = duration;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }
}