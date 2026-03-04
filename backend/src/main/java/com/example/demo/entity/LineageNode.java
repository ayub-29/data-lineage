package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lineage_node")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LineageNode {
    @Id
    private String id; // format: ResourceType.ResourceName.FieldName

    private String resourceType;
    private String resourceName;
    private String fieldName;
    private String malcode;
}
