package com.example.demo.repository;

import com.example.demo.entity.LineageNode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineageNodeRepository extends JpaRepository<LineageNode, String> {
    List<LineageNode> findByFieldNameContainingIgnoreCaseOrResourceNameContainingIgnoreCase(String fieldName,
            String resourceName);
}
