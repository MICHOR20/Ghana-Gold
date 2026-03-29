package com.goldsight.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "yield_predictions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YieldPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deposit_id", nullable = false)
    private GoldDeposit deposit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by")
    private User requestedBy;

    // Prediction results
    @Column(name = "predicted_yield_grams_per_ton", nullable = false)
    private Double predictedYieldGramsPerTon;

    @Column(name = "confidence_score", nullable = false)
    private Double confidenceScore;          // 0.0 to 1.0

    @Column(name = "lower_bound")
    private Double lowerBound;               // 95% CI lower

    @Column(name = "upper_bound")
    private Double upperBound;               // 95% CI upper

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "algorithm_used")
    private String algorithmUsed;            // e.g. "RandomForest", "SVM"

    // Feature importance snapshot (stored as JSON string)
    @Column(name = "feature_importances", columnDefinition = "TEXT")
    private String featureImportancesJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false)
    private RiskLevel riskLevel;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum RiskLevel {
        LOW, MEDIUM, HIGH, VERY_HIGH
    }
}
