package com.routeseeker.demo.dto;

import java.time.Instant;

public class WorkoutResponse {
    private Long id;
    private Double distance;
    private Integer duration;
    private Instant date;
    private Long userId;

    public WorkoutResponse(Long id,
                           Double distance,
                           Integer duration,
                           Instant date,
                           Long userId) {
        this.id = id;
        this.distance = distance;
        this.duration = duration;
        this.date = date;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public Double getDistance() {
        return distance;
    }

    public Integer getDuration() {
        return duration;
    }

    public Instant getDate() {
        return date;
    }

    public Long getUserId() {
        return userId;
    }
}
