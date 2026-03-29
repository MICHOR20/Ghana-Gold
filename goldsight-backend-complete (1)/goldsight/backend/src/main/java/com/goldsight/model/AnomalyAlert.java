package com.goldsight.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * AnomalyAlert — Represents a detected illegal mining (galamsey) event
 * Detected via satellite imagery analysis, land change detection,
 * and environmental indicator monitoring.
 */
@Entity
@Table(name = "anomaly_alerts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnomalyAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Location
    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "affected_area_km2")
    private Double affectedAreaKm2;

    @Column(name = "region_name")
    private String regionName;

    // Detection metadata
    @Enumerated(EnumType.STRING)
    @Column(name = "anomaly_type", nullable = false)
    private AnomalyType anomalyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false)
    private Severity severity;

    @Column(name = "confidence_score", nullable = false)
    private Double confidenceScore;    // 0.0 – 1.0

    // Detection data sources
    @Column(name = "ndvi_change")
    private Double ndviChange;          // vegetation index change (negative = deforestation)

    @Column(name = "water_turbidity_change")
    private Double waterTurbidityChange;  // river turbidity increase

    @Column(name = "land_area_disturbed_ha")
    private Double landAreaDisturbedHa;

    @Column(name = "detected_at")
    private LocalDateTime detectedAt;

    @Column(name = "satellite_source")
    private String satelliteSource;    // e.g. "Sentinel-2", "Landsat-8"

    @Column(name = "image_url")
    private String imageUrl;           // S3/MinIO path to captured image

    // Status lifecycle
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AlertStatus status;

    @Column(name = "acknowledged_by")
    private UUID acknowledgedBy;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum AnomalyType {
        DEFORESTATION,
        WATER_DISCOLORATION,
        EXCAVATION_PATTERN,
        UNAUTHORIZED_CAMP,
        CHEMICAL_RUNOFF,
        MULTIPLE_INDICATORS
    }

    public enum Severity {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum AlertStatus {
        NEW, UNDER_REVIEW, CONFIRMED, DISMISSED, RESOLVED
    }
}
