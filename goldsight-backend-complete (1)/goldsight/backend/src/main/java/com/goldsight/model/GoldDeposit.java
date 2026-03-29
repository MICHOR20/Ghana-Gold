package com.goldsight.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// ─────────────────────────────────────────────────────────────────────────────
// GoldDeposit — Represents a geological sample site
// ─────────────────────────────────────────────────────────────────────────────
@Entity
@Table(name = "gold_deposits")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoldDeposit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String siteName;

    @Column(nullable = false)
    private String region;

    // Geospatial coordinates
    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    // Geological parameters
    @Column(name = "soil_ph")
    private Double soilPh;

    @Column(name = "iron_content")
    private Double ironContent;           // percentage

    @Column(name = "silica_content")
    private Double silicaContent;         // percentage

    @Column(name = "sulphide_content")
    private Double sulphideContent;       // percentage

    @Column(name = "depth_meters")
    private Double depthMeters;

    @Column(name = "rock_type")
    private String rockType;              // e.g. "granite", "schist", "quartzite"

    @Column(name = "previous_yield_grams_per_ton")
    private Double previousYieldGramsPerTon;

    @Column(name = "area_hectares")
    private BigDecimal areaHectares;

    @Enumerated(EnumType.STRING)
    @Column(name = "deposit_status")
    private DepositStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DepositStatus {
        ACTIVE, INACTIVE, UNDER_REVIEW, RESTRICTED
    }
}
