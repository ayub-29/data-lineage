package com.example.demo.service;

import com.example.demo.dto.GraphResponse;
import com.example.demo.entity.LineageEdge;
import com.example.demo.entity.LineageNode;
import com.example.demo.repository.LineageEdgeRepository;
import com.example.demo.repository.LineageNodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class LineageService {

    private final LineageNodeRepository nodeRepository;
    private final LineageEdgeRepository edgeRepository;

    public List<LineageNode> searchColumns(String query) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return nodeRepository.findByFieldNameContainingIgnoreCaseOrResourceNameContainingIgnoreCase(query, query);
    }

    public GraphResponse getLineageGraph(String rootColumnId, String direction) {
        GraphResponse response = new GraphResponse();
        Set<String> visitedNodes = new HashSet<>();
        Set<Long> visitedEdges = new HashSet<>();

        // Perform BFS based on the requested direction ("upstream", "downstream", or
        // "both")
        Queue<String> queue = new LinkedList<>();
        queue.add(rootColumnId);

        while (!queue.isEmpty()) {
            String currentId = queue.poll();

            if (visitedNodes.contains(currentId))
                continue;

            Optional<LineageNode> nodeOpt = nodeRepository.findById(currentId);
            if (nodeOpt.isEmpty())
                continue;

            LineageNode node = nodeOpt.get();
            visitedNodes.add(currentId);

            // Add Node to response
            response.getNodes().add(GraphResponse.NodeDto.builder()
                    .id(node.getId())
                    .label(node.getFieldName() + "\n(" + node.getResourceName() + ")")
                    .data(GraphResponse.NodeData.builder()
                            .malcode(node.getMalcode())
                            .resourceType(node.getResourceType())
                            .resourceName(node.getResourceName())
                            .fieldName(node.getFieldName())
                            .build())
                    .build());

            // Get downstream edges (where current is source)
            if ("downstream".equalsIgnoreCase(direction) || "both".equalsIgnoreCase(direction)) {
                List<LineageEdge> downstream = edgeRepository.findBySourceNodeId(currentId);
                for (LineageEdge edge : downstream) {
                    if (!visitedEdges.contains(edge.getId())) {
                        visitedEdges.add(edge.getId());
                        response.getEdges().add(GraphResponse.EdgeDto.builder()
                                .id("e-" + edge.getId())
                                .source(edge.getSourceNodeId())
                                .target(edge.getTargetNodeId())
                                .label(edge.getTransformationRule())
                                .build());
                        if (!visitedNodes.contains(edge.getTargetNodeId())) {
                            queue.add(edge.getTargetNodeId()); // Explore downstream
                        }
                    }
                }
            }

            // Get upstream edges (where current is target)
            if ("upstream".equalsIgnoreCase(direction) || "both".equalsIgnoreCase(direction)) {
                List<LineageEdge> upstream = edgeRepository.findByTargetNodeId(currentId);
                for (LineageEdge edge : upstream) {
                    if (!visitedEdges.contains(edge.getId())) {
                        visitedEdges.add(edge.getId());
                        response.getEdges().add(GraphResponse.EdgeDto.builder()
                                .id("e-" + edge.getId())
                                .source(edge.getSourceNodeId())
                                .target(edge.getTargetNodeId())
                                .label(edge.getTransformationRule())
                                .build());
                        if (!visitedNodes.contains(edge.getSourceNodeId())) {
                            queue.add(edge.getSourceNodeId()); // Explore upstream
                        }
                    }
                }
            }
        }

        return response;
    }
}
