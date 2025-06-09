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

    @Column(name = "user_id")
    private Long userId;



    public Route() {
    }

    public Route(Long userId,  String name, Double totalLength, LocalDateTime createdAt) {
        this.userId = userId;
        this.name = name;
        this.totalLength = totalLength;
        this.createdAt = createdAt;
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
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public Long getUserId() {
        return userId;
    }

}
