package com.goldsight.service;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * SatelliteDataService — Fetches geospatial change metrics for a region.
 *
 * MVP: Returns simulated but realistic-range metrics.
 * Production: Replace with Google Earth Engine API calls using
 * the Earth Engine Java client library or a GEE REST endpoint.
 *
 * Metrics returned:
 *   - NDVI change    : vegetation index delta (negative = deforestation)
 *   - Water turbidity change : river turbidity increase (0–1)
 *   - Land area disturbed (ha)
 *   - Affected area (km²)
 */
@Service
@Slf4j
public class SatelliteDataService {

    private final Random rng = new Random();

    public RegionMetrics getRegionMetrics(double latitude, double longitude,
                                          double radiusKm, int daysBack) {
        log.info("Fetching satellite metrics for [{}, {}] r={}km over {}d",
                latitude, longitude, radiusKm, daysBack);

        // In production this calls the Google Earth Engine REST API:
        // GET https://earthengine.googleapis.com/v1alpha/projects/{project}/value:compute
        // with an NDVI time-series and change-detection script.

        // For MVP, simulate plausible Ghana-region metrics:
        // ~30% chance of suspicious activity in any given region
        boolean suspicious = rng.nextDouble() < 0.30;

        double ndviChange = suspicious
                ? -(0.10 + rng.nextDouble() * 0.25)   // −10% to −35% vegetation loss
                :  (rng.nextDouble() * 0.05 - 0.02);  // minor seasonal fluctuation

        double turbidity = suspicious
                ? 0.15 + rng.nextDouble() * 0.55       // 15–70% increase
                : rng.nextDouble() * 0.10;             // negligible

        double landDisturbed = suspicious
                ? 0.4 + rng.nextDouble() * 8.0         // 0.4–8.4 hectares
                : rng.nextDouble() * 0.3;              // near zero

        double affectedArea = Math.PI * radiusKm * radiusKm;

        return RegionMetrics.builder()
                .ndviChange(round4(ndviChange))
                .waterTurbidityChange(round4(turbidity))
                .landAreaDisturbedHa(round4(landDisturbed))
                .affectedAreaKm2(round4(affectedArea))
                .satelliteSource("Sentinel-2 (simulated)")
                .imageUrl(null)   // production: S3/MinIO path to captured image
                .build();
    }

    private double round4(double v) { return Math.round(v * 10000.0) / 10000.0; }

    @Data
    @Builder
    public static class RegionMetrics {
        private double ndviChange;
        private double waterTurbidityChange;
        private double landAreaDisturbedHa;
        private double affectedAreaKm2;
        private String satelliteSource;
        private String imageUrl;
    }
}
