package com.routeseeker.demo.repository;

import com.routeseeker.demo.model.GraphEdge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface GraphEdgeRepository extends JpaRepository<GraphEdge, Long> {

}
