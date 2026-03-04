package com.example.demo.repository;

import com.example.demo.entity.LineageEdge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineageEdgeRepository extends JpaRepository<LineageEdge, Long> {
    List<LineageEdge> findBySourceNodeId(String sourceNodeId);

    List<LineageEdge> findByTargetNodeId(String targetNodeId);
}
