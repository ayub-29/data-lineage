package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.ArrayList;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphResponse {
    @Builder.Default
    private List<NodeDto> nodes = new ArrayList<>();

    @Builder.Default
    private List<EdgeDto> edges = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NodeDto {
        private String id;
        private NodeData data;

        // Positioning handled by frontend, but we can pass a label
        private String label;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NodeData {
        private String malcode;
        private String resourceType;
        private String resourceName;
        private String fieldName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EdgeDto {
        private String id;
        private String source;
        private String target;
        private String label; // For transformation rule
        @Builder.Default
        private boolean animated = true;
    }
}
