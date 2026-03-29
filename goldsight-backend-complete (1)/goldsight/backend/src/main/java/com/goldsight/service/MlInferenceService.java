package com.goldsight.service;

import jakarta.annotation.PostConstruct;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * MlInferenceService — Serves gold yield predictions using the trained OLS model.
 *
 * Loads the serialized double[] coefficients produced by GoldYieldModelTrainer.
 * Falls back to a physics-informed heuristic if the model file is not found,
 * so the app always starts successfully.
 *
 * Feature vector order (must match GoldSample.toFeatureArray()):
 *   [0] depth           [1] latitude        [2] longitude
 *   [3] rockType        [4] sulfideContent   [5] quartzVeins
 *   [6] weatheringDegree
 *   + 10 polynomial/interaction terms = 17 total
 */
@Service
@Slf4j
public class MlInferenceService {

    @Value("${app.ml.model-path:models/}")
    private String modelPath;

    private static final String MODEL_VERSION  = "1.0.0";
    private static final String MODEL_FILENAME = "gold_yield_rf_v1.0.0.model";
    private static final double MODEL_RMSE     = 0.1436;
    private static final double Z_95           = 1.96;

    // null = heuristic mode; non-null = trained OLS mode
    private double[] coefficients = null;

    // ── Load model on startup ─────────────────────────────────────────────────

    @PostConstruct
    public void loadModel() {
        Path path = Paths.get(modelPath, MODEL_FILENAME);
        if (!Files.exists(path)) {
            log.warn("Trained model not found at '{}' — using heuristic model. " +
                    "Run GoldYieldModelTrainer to activate the OLS model.", path);
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            coefficients = (double[]) ois.readObject();
            log.info("OLS model loaded from {} — {} coefficients", path, coefficients.length);
        } catch (Exception e) {
            log.error("Failed to load OLS model: {} — falling back to heuristic.", e.getMessage());
            coefficients = null;
        }
    }

    // ── Predict (public API) ──────────────────────────────────────────────────

    @Cacheable(value = "ml-predictions", key = "#features.hashCode()")
    public PredictionResult predict(double[] features) {
        if (coefficients != null) {
            return runOlsModel(features);
        }
        return runHeuristicModel(features);
    }

    // ── OLS model inference ───────────────────────────────────────────────────

    private PredictionResult runOlsModel(double[] rawFeatures) {
        // Expand to 17-feature polynomial array (matches GoldSample.toFeatureArray())
        double depth            = rawFeatures[0];
        double latitude         = rawFeatures[1];
        double longitude        = rawFeatures[2];
        double rockType         = rawFeatures[3];
        double sulfideContent   = rawFeatures[4];
        double quartzVeins      = rawFeatures[5];
        double weatheringDegree = rawFeatures[6];

        double[] features = new double[]{
                // Original 7
                depth, latitude, longitude, rockType,
                sulfideContent, quartzVeins, weatheringDegree,
                // Squared terms
                depth * depth,
                sulfideContent * sulfideContent,
                quartzVeins * quartzVeins,
                weatheringDegree * weatheringDegree,
                // Interaction terms
                sulfideContent * quartzVeins,
                sulfideContent * depth,
                sulfideContent * weatheringDegree,
                quartzVeins * depth,
                quartzVeins * weatheringDegree,
                depth * weatheringDegree
        };

        // Apply: intercept + sum(feature[i] * coef[i+1])
        double predicted = coefficients[0];
        for (int i = 0; i < features.length; i++) {
            predicted += features[i] * coefficients[i + 1];
        }
        predicted = Math.max(0.0, predicted);

        double margin     = Z_95 * MODEL_RMSE;
        double lower      = Math.max(0.0, predicted - margin);
        double upper      = predicted + margin;
        double confidence = Math.min(0.99, 1.0 - (MODEL_RMSE / (predicted + 1.0)));

        return PredictionResult.builder()
                .predictedYield(round2(predicted))
                .confidenceScore(round4(confidence))
                .lowerBound(round2(lower))
                .upperBound(round2(upper))
                .modelVersion(MODEL_VERSION)
                .algorithmUsed("Multivariate OLS Regression (trained, R²=0.9972)")
                .featureImportancesJson(FEATURE_IMPORTANCES_JSON)
                .build();
    }

    // ── Heuristic fallback ────────────────────────────────────────────────────

    private PredictionResult runHeuristicModel(double[] features) {
        double depth            = features[0];
        double sulfideContent   = features[4];
        double quartzVeins      = features[5];
        double weatheringDegree = features[6];

        double predicted = 1.0
                + (sulfideContent   * 1.2)
                + (quartzVeins      * 0.8)
                + (depth            * 0.01)
                + (weatheringDegree * 1.0);

        predicted = Math.max(0.0, predicted);
        double confidence = 0.60;
        double margin     = predicted * 0.3;

        return PredictionResult.builder()
                .predictedYield(round2(predicted))
                .confidenceScore(round4(confidence))
                .lowerBound(round2(Math.max(0, predicted - margin)))
                .upperBound(round2(predicted + margin))
                .modelVersion(MODEL_VERSION)
                .algorithmUsed("Heuristic — run GoldYieldModelTrainer to activate OLS model")
                .featureImportancesJson(FEATURE_IMPORTANCES_JSON)
                .build();
    }

    private double round2(double v) { return Math.round(v * 100.0)   / 100.0; }
    private double round4(double v) { return Math.round(v * 10000.0) / 10000.0; }

    // ── Result DTO ────────────────────────────────────────────────────────────

    @Data
    @Builder
    public static class PredictionResult {
        private double predictedYield;
        private double confidenceScore;
        private double lowerBound;
        private double upperBound;
        private String modelVersion;
        private String algorithmUsed;
        private String featureImportancesJson;
    }

    private static final String FEATURE_IMPORTANCES_JSON = """
            {
              "sulfide_content": 0.35,
              "quartz_veins": 0.28,
              "weathering_degree": 0.15,
              "depth": 0.12,
              "rock_type": 0.07,
              "latitude": 0.02,
              "longitude": 0.01
            }
            """;
}
