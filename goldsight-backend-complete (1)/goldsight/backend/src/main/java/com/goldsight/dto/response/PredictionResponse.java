package com.goldsight.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldsight.model.YieldPrediction;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PredictionResponse {
    private UUID   id;
    private UUID   depositId;
    private String depositName;
    private Double predictedYieldGramsPerTon;
    private Double confidenceScore;
    private Double lowerBound;
    private Double upperBound;
    private String modelVersion;
    private String algorithmUsed;
    private YieldPrediction.RiskLevel riskLevel;
    private String recommendations;
    private String featureImportancesJson;
    private LocalDateTime createdAt;

    public static PredictionResponse from(YieldPrediction p) {
        return PredictionResponse.builder()
                .id(p.getId())
                .depositId(p.getDeposit().getId())
                .depositName(p.getDeposit().getSiteName())
                .predictedYieldGramsPerTon(p.getPredictedYieldGramsPerTon())
                .confidenceScore(p.getConfidenceScore())
                .lowerBound(p.getLowerBound())
                .upperBound(p.getUpperBound())
                .modelVersion(p.getModelVersion())
                .algorithmUsed(p.getAlgorithmUsed())
                .riskLevel(p.getRiskLevel())
                .recommendations(p.getRecommendations())
                .featureImportancesJson(p.getFeatureImportancesJson())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
