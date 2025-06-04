package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.GraphNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GraphNodeRepository extends JpaRepository<GraphNode, Long> {
    // List<GraphNode> findByIsActiveTrue();
}

