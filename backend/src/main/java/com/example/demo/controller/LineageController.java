package com.example.demo.controller;

import com.example.demo.dto.GraphResponse;
import com.example.demo.entity.LineageNode;
import com.example.demo.service.LineageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow localhost frontend
@RequiredArgsConstructor
public class LineageController {

    private final LineageService lineageService;

    @GetMapping("/search")
    public ResponseEntity<List<LineageNode>> searchColumns(@RequestParam("q") String query) {
        return ResponseEntity.ok(lineageService.searchColumns(query));
    }

    @GetMapping("/lineage")
    public ResponseEntity<GraphResponse> getLineage(
            @RequestParam("columnId") String columnId,
            @RequestParam(value = "direction", defaultValue = "both") String direction) {
        return ResponseEntity.ok(lineageService.getLineageGraph(columnId, direction));
    }
}
