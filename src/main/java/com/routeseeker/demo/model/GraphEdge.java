package com.routeseeker.demo.model;


import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "graph_edge")
public class GraphEdge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_id", nullable = false)
    private Long sourceId;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(name = "distance", nullable = false, precision = 8, scale = 2)
    private BigDecimal distance;

    public GraphEdge() {}

    public GraphEdge(Long sourceId, Long targetId, BigDecimal distance) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.distance = distance;
    }

    public Long getId() {
        return id;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public BigDecimal getDistance() {
        return distance;
    }

    public void setDistance(BigDecimal distance) {
        this.distance = distance;
    }
}