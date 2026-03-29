package com.goldsight.service;

import com.goldsight.dto.request.PredictionRequest;
import com.goldsight.dto.response.PredictionResponse;
import com.goldsight.model.GoldDeposit;
import com.goldsight.model.User;
import com.goldsight.model.YieldPrediction;
import com.goldsight.model.YieldPrediction.RiskLevel;
import com.goldsight.repository.GoldDepositRepository;
import com.goldsight.repository.YieldPredictionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class YieldPredictionService {

    private final MlInferenceService mlInferenceService;
    private final GoldDepositRepository depositRepository;
    private final YieldPredictionRepository predictionRepository;

    @Transactional
    public PredictionResponse predict(PredictionRequest req, User requestedBy) {

        // 1. Load deposit
        GoldDeposit deposit = depositRepository.findById(req.getDepositId())
                .orElseThrow(() -> new RuntimeException("Deposit not found: " + req.getDepositId()));

        // 2. Build feature array from deposit, applying any overrides from request
        double sulphide  = req.getSulphideContentOverride()  != null
                ? req.getSulphideContentOverride()  : nullSafe(deposit.getSulphideContent(), 0.5);
        double silica    = req.getSilicaContentOverride()    != null
                ? req.getSilicaContentOverride()    : nullSafe(deposit.getSilicaContent(), 60.0);

        // Encode rock type: granite=0.0, schist=0.5, quartzite=1.0, default=0.5
        double rockTypeEncoded = encodeRockType(deposit.getRockType());

        // Feature array matching MlInferenceService.FEATURE_NAMES order:
        // [depth, latitude, longitude, rockType, sulfideContent, quartzVeins, weatheringDegree]
        // We map deposit fields as closely as possible
        double[] features = new double[]{
                nullSafe(deposit.getDepthMeters(),   100.0),  // depth
                nullSafe(deposit.getLatitude(),        7.0),  // latitude
                nullSafe(deposit.getLongitude(),      -1.0),  // longitude
                rockTypeEncoded,                               // rockType
                sulphide,                                      // sulfideContent
                silica / 10.0,                                 // quartzVeins (scaled from silica)
                0.5                                            // weatheringDegree (default mid)
        };

        // 3. Run ML inference
        MlInferenceService.PredictionResult result = mlInferenceService.predict(features);

        // 4. Classify risk
        RiskLevel risk = classifyRisk(result.getPredictedYield(), result.getConfidenceScore());

        // 5. Build recommendations
        String recommendations = buildRecommendations(
                result.getPredictedYield(), risk, sulphide, silica);

        // 6. Persist prediction
        YieldPrediction entity = YieldPrediction.builder()
                .deposit(deposit)
                .requestedBy(requestedBy)
                .predictedYieldGramsPerTon(result.getPredictedYield())
                .confidenceScore(result.getConfidenceScore())
                .lowerBound(result.getLowerBound())
                .upperBound(result.getUpperBound())
                .modelVersion(result.getModelVersion())
                .algorithmUsed(result.getAlgorithmUsed())
                .featureImportancesJson(result.getFeatureImportancesJson())
                .riskLevel(risk)
                .recommendations(recommendations)
                .build();

        entity = predictionRepository.save(entity);
        log.info("Prediction saved: deposit={} yield={}g/t risk={}",
                deposit.getId(), result.getPredictedYield(), risk);

        // 7. Return response
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> getPredictionHistory(UUID depositId) {
        return predictionRepository.findByDepositIdOrderByCreatedAtDesc(depositId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PredictionResponse getLatestPrediction(UUID depositId) {
        return predictionRepository.findByDepositIdOrderByCreatedAtDesc(depositId)
                .stream()
                .findFirst()
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("No predictions found for deposit: " + depositId));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private PredictionResponse toResponse(YieldPrediction e) {
        return PredictionResponse.builder()
                .id(e.getId())
                .depositId(e.getDeposit().getId())
                .predictedYieldGramsPerTon(e.getPredictedYieldGramsPerTon())
                .confidenceScore(e.getConfidenceScore())
                .lowerBound(e.getLowerBound())
                .upperBound(e.getUpperBound())
                .modelVersion(e.getModelVersion())
                .algorithmUsed(e.getAlgorithmUsed())
                .riskLevel(e.getRiskLevel())
                .recommendations(e.getRecommendations())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private RiskLevel classifyRisk(double yield, double confidence) {
        if (yield >= 5.0 && confidence >= 0.85) return RiskLevel.LOW;
        if (yield >= 3.0 && confidence >= 0.70) return RiskLevel.MEDIUM;
        if (yield >= 1.5)                        return RiskLevel.HIGH;
        return RiskLevel.VERY_HIGH;
    }

    private String buildRecommendations(double yield, RiskLevel risk,
                                        double sulphide, double silica) {
        StringBuilder sb = new StringBuilder();
        if (yield >= 5.0) {
            sb.append("High-value site — recommend immediate drill programme. ");
        } else if (yield >= 3.0) {
            sb.append("Moderate yield — consider targeted sampling before full commitment. ");
        } else {
            sb.append("Low yield prediction — further geochemical analysis advised. ");
        }
        if (sulphide > 3.5) sb.append("Elevated sulphide content suggests deeper mineralisation potential. ");
        if (silica > 70.0)  sb.append("High silica content is a strong gold indicator — prioritise this zone. ");
        if (risk == RiskLevel.VERY_HIGH) sb.append("High uncertainty — collect additional core samples.");
        return sb.toString().trim();
    }

    private double encodeRockType(String rockType) {
        if (rockType == null) return 0.5;
        return switch (rockType.toLowerCase()) {
            case "granite"   -> 0.0;
            case "quartzite" -> 1.0;
            case "schist"    -> 0.5;
            default          -> 0.5;
        };
    }

    private double nullSafe(Double value, double fallback) {
        return value != null ? value : fallback;
    }
}