package com.example.demo.service;

import com.example.demo.entity.LineageEdge;
import com.example.demo.entity.LineageNode;
import com.example.demo.repository.LineageEdgeRepository;
import com.example.demo.repository.LineageNodeRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

    private final LineageNodeRepository nodeRepository;
    private final LineageEdgeRepository edgeRepository;

    @Value("${mapping.file.path:../../sample-mapping.csv}")
    private String mappingFilePath;

    @PostConstruct
    public void init() {
        log.info("Checking for mapping file at startup...");
        Path path = Paths.get(mappingFilePath);
        if (Files.exists(path)) {
            ingestCsvFile(path.toAbsolutePath().toString());
        } else {
            // Also check project root specifically depending on execution context
            path = Paths.get("../sample-mapping.csv");
            if (Files.exists(path)) {
                ingestCsvFile(path.toAbsolutePath().toString());
            } else {
                path = Paths.get("C:/Java Projects/data-lineage/sample-mapping.csv");
                if (Files.exists(path)) {
                    ingestCsvFile(path.toAbsolutePath().toString());
                } else {
                    log.warn("Mapping file not found at {}, lineage database will be empty.", path.toAbsolutePath());
                }
            }
        }
    }

    public void ingestCsvFile(String filePath) {
        log.info("Ingesting mapping data from: {}", filePath);
        try (Reader reader = new FileReader(filePath);
                CSVReader csvReader = new CSVReader(reader)) {

            String[] line;
            boolean isFirstRow = true;

            while ((line = csvReader.readNext()) != null) {
                if (isFirstRow) {
                    isFirstRow = false; // Skip header
                    continue;
                }

                if (line.length < 8) {
                    log.warn("Skipping invalid row, need 8 columns: {}", (Object) line);
                    continue;
                }

                // Current Node (Target of the edge)
                String malcode = line[0].trim();
                String fieldName = line[1].trim();
                String resourceName = line[2].trim();
                String resourceType = line[3].trim();

                // Source Node (Origin of the edge)
                String sourceMalcode = line[4].trim();
                String sourceFieldName = line[5].trim();
                String sourceResourceName = line[6].trim();
                String sourceResourceType = line[7].trim();

                String transformationRule = line.length > 8 && !line[8].trim().isEmpty() ? line[8].trim()
                        : "Direct Copy";

                if (resourceType.isEmpty() || fieldName.isEmpty())
                    continue;

                LineageNode targetNode = createOrGetNode(resourceType, resourceName, fieldName, malcode);

                if (!sourceResourceType.isEmpty() && !sourceFieldName.isEmpty()) {
                    LineageNode sourceNode = createOrGetNode(sourceResourceType, sourceResourceName, sourceFieldName,
                            sourceMalcode);
                    createEdgeIfNotExists(sourceNode.getId(), targetNode.getId(), transformationRule);
                }
            }

            log.info("CSV Ingestion completed. Total nodes: {}, Total edges: {}",
                    nodeRepository.count(), edgeRepository.count());

        } catch (IOException | CsvValidationException e) {
            log.error("Failed to parse CSV file", e);
        }
    }

    private LineageNode createOrGetNode(String resourceType, String resourceName, String fieldName, String malcode) {
        String id = String.format("%s.%s.%s", resourceType, resourceName, fieldName);
        Optional<LineageNode> existing = nodeRepository.findById(id);

        if (existing.isPresent()) {
            LineageNode node = existing.get();
            // Optional: update owner if provided
            if (malcode != null && !malcode.isEmpty()) {
                node.setMalcode(malcode);
                return nodeRepository.save(node);
            }
            return node;
        }

        LineageNode newNode = LineageNode.builder()
                .id(id)
                .resourceType(resourceType)
                .resourceName(resourceName)
                .fieldName(fieldName)
                .malcode(malcode)
                .build();

        return nodeRepository.save(newNode);
    }

    private void createEdgeIfNotExists(String sourceId, String targetId, String rule) {
        boolean exists = edgeRepository.findBySourceNodeId(sourceId).stream()
                .anyMatch(edge -> edge.getTargetNodeId().equals(targetId));

        if (!exists) {
            LineageEdge edge = LineageEdge.builder()
                    .sourceNodeId(sourceId)
                    .targetNodeId(targetId)
                    .transformationRule(rule)
                    .build();
            edgeRepository.save(edge);
        }
    }
}
