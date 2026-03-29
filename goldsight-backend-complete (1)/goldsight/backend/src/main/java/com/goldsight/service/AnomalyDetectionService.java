package com.goldsight.service;

import com.goldsight.dto.request.AnomalyDetectionRequest;
import com.goldsight.dto.response.AnomalyAlertResponse;
import com.goldsight.exception.ResourceNotFoundException;
import com.goldsight.model.AnomalyAlert;
import com.goldsight.repository.AnomalyAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AnomalyDetectionService {

    private final AnomalyAlertRepository alertRepository;
    private final NotificationService    notificationService;
    private final SatelliteDataService   satelliteDataService;
    private final SimpMessagingTemplate  messagingTemplate;

    private static final double NDVI_THRESHOLD      = -0.15;
    private static final double TURBIDITY_THRESHOLD =  0.25;
    private static final double MIN_DISTURBED_HA    =  0.5;

    public List<AnomalyAlertResponse> analyzeRegion(AnomalyDetectionRequest request) {
        log.info("Anomaly analysis for '{}' [{}, {}]",
                request.getRegionName(), request.getLatitude(), request.getLongitude());

        SatelliteDataService.RegionMetrics metrics = satelliteDataService.getRegionMetrics(
                request.getLatitude(), request.getLongitude(),
                request.getRadiusKm(), request.getDaysToLookBack());

        List<AnomalyAlert> detected = new ArrayList<>();

        if (metrics.getNdviChange() < NDVI_THRESHOLD) {
            detected.add(buildAlert(request, metrics, AnomalyAlert.AnomalyType.DEFORESTATION,
                    Math.abs(metrics.getNdviChange() / NDVI_THRESHOLD)));
        }
        if (metrics.getWaterTurbidityChange() > TURBIDITY_THRESHOLD) {
            detected.add(buildAlert(request, metrics, AnomalyAlert.AnomalyType.WATER_DISCOLORATION,
                    metrics.getWaterTurbidityChange()));
        }
        if (metrics.getLandAreaDisturbedHa() > MIN_DISTURBED_HA) {
            detected.add(buildAlert(request, metrics, AnomalyAlert.AnomalyType.EXCAVATION_PATTERN,
                    Math.min(metrics.getLandAreaDisturbedHa() / 5.0, 1.0)));
        }
        if (detected.size() >= 2) {
            double score = detected.stream()
                    .mapToDouble(AnomalyAlert::getConfidenceScore).average().orElse(0.0);
            AnomalyAlert composite = buildAlert(request, metrics,
                    AnomalyAlert.AnomalyType.MULTIPLE_INDICATORS, Math.min(score * 1.25, 1.0));
            composite.setSeverity(AnomalyAlert.Severity.CRITICAL);
            detected.add(composite);
        }

        List<AnomalyAlert> saved = alertRepository.saveAll(detected);
        saved.forEach(alert -> {
            AnomalyAlertResponse dto = AnomalyAlertResponse.from(alert);
            messagingTemplate.convertAndSend("/topic/alerts", dto);
            messagingTemplate.convertAndSend(
                    "/topic/alerts/" + alert.getRegionName().replace(" ", "-"), dto);
            if (alert.getSeverity() == AnomalyAlert.Severity.HIGH
                    || alert.getSeverity() == AnomalyAlert.Severity.CRITICAL) {
                notificationService.sendAlertNotification(alert);
            }
        });

        return saved.stream().map(AnomalyAlertResponse::from).toList();
    }

    public AnomalyAlertResponse acknowledgeAlert(UUID alertId, UUID userId, String notes) {
        AnomalyAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));
        alert.setStatus(AnomalyAlert.AlertStatus.UNDER_REVIEW);
        alert.setAcknowledgedBy(userId);
        alert.setAcknowledgedAt(LocalDateTime.now());
        alert.setResolutionNotes(notes);
        return AnomalyAlertResponse.from(alertRepository.save(alert));
    }

    @Transactional(readOnly = true)
    public List<AnomalyAlertResponse> getActiveAlerts() {
        return alertRepository
                .findByStatusInOrderByCreatedAtDesc(List.of(
                        AnomalyAlert.AlertStatus.NEW,
                        AnomalyAlert.AlertStatus.UNDER_REVIEW,
                        AnomalyAlert.AlertStatus.CONFIRMED))
                .stream().map(AnomalyAlertResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AnomalyAlertResponse> getAlertsByRegion(String region) {
        return alertRepository.findByRegionNameOrderByCreatedAtDesc(region)
                .stream().map(AnomalyAlertResponse::from).toList();
    }

    private AnomalyAlert buildAlert(AnomalyDetectionRequest req,
                                     SatelliteDataService.RegionMetrics m,
                                     AnomalyAlert.AnomalyType type, double rawScore) {
        double confidence = Math.max(0.0, Math.min(rawScore, 1.0));
        return AnomalyAlert.builder()
                .latitude(req.getLatitude()).longitude(req.getLongitude())
                .regionName(req.getRegionName())
                .affectedAreaKm2(m.getAffectedAreaKm2())
                .anomalyType(type)
                .severity(classifySeverity(confidence))
                .confidenceScore(confidence)
                .ndviChange(m.getNdviChange())
                .waterTurbidityChange(m.getWaterTurbidityChange())
                .landAreaDisturbedHa(m.getLandAreaDisturbedHa())
                .detectedAt(LocalDateTime.now())
                .satelliteSource(m.getSatelliteSource())
                .imageUrl(m.getImageUrl())
                .status(AnomalyAlert.AlertStatus.NEW)
                .build();
    }

    private AnomalyAlert.Severity classifySeverity(double c) {
        if (c >= 0.85) return AnomalyAlert.Severity.CRITICAL;
        if (c >= 0.65) return AnomalyAlert.Severity.HIGH;
        if (c >= 0.40) return AnomalyAlert.Severity.MEDIUM;
        return AnomalyAlert.Severity.LOW;
    }
}
