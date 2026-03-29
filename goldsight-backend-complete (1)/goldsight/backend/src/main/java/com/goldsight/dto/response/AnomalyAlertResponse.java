package com.goldsight.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldsight.model.AnomalyAlert;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnomalyAlertResponse {
    private UUID   id;
    private Double latitude;
    private Double longitude;
    private String regionName;
    private Double affectedAreaKm2;
    private AnomalyAlert.AnomalyType  anomalyType;
    private AnomalyAlert.Severity     severity;
    private Double confidenceScore;
    private Double ndviChange;
    private Double waterTurbidityChange;
    private Double landAreaDisturbedHa;
    private AnomalyAlert.AlertStatus  status;
    private String satelliteSource;
    private LocalDateTime detectedAt;
    private LocalDateTime createdAt;

    public static AnomalyAlertResponse from(AnomalyAlert a) {
        return AnomalyAlertResponse.builder()
                .id(a.getId())
                .latitude(a.getLatitude())
                .longitude(a.getLongitude())
                .regionName(a.getRegionName())
                .affectedAreaKm2(a.getAffectedAreaKm2())
                .anomalyType(a.getAnomalyType())
                .severity(a.getSeverity())
                .confidenceScore(a.getConfidenceScore())
                .ndviChange(a.getNdviChange())
                .waterTurbidityChange(a.getWaterTurbidityChange())
                .landAreaDisturbedHa(a.getLandAreaDisturbedHa())
                .status(a.getStatus())
                .satelliteSource(a.getSatelliteSource())
                .detectedAt(a.getDetectedAt())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
