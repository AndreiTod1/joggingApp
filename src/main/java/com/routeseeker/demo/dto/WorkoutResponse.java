package com.routeseeker.demo.dto;

import java.time.Instant;

public class WorkoutResponse {
    private final Long id;
    private final Double distance;
    private final Integer duration;
    private final Instant date;
    private final Long userId;

    public WorkoutResponse(Long id, Double distance, Integer duration, Instant date, Long userId) {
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
