package com.goldsight.controller;

import com.goldsight.dto.request.AcknowledgeAlertRequest;
import com.goldsight.dto.request.AnomalyDetectionRequest;
import com.goldsight.dto.response.AnomalyAlertResponse;
import com.goldsight.dto.response.ApiResponse;
import com.goldsight.model.User;
import com.goldsight.service.AnomalyDetectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/anomalies")
@RequiredArgsConstructor
public class AnomalyDetectionController {

    private final AnomalyDetectionService detectionService;

    @PostMapping("/analyze")
    @PreAuthorize("hasAnyRole('ADMIN', 'GOVERNMENT_AGENT', 'ENVIRONMENTAL_MONITOR')")
    public ResponseEntity<ApiResponse<List<AnomalyAlertResponse>>> analyzeRegion(
            @Valid @RequestBody AnomalyDetectionRequest request) {
        List<AnomalyAlertResponse> alerts = detectionService.analyzeRegion(request);
        String message = alerts.isEmpty()
                ? "No anomalies detected in the selected region"
                : alerts.size() + " anomaly alert(s) detected";
        return ResponseEntity.ok(ApiResponse.success(alerts, message));
    }

    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AnomalyAlertResponse>>> getActiveAlerts() {
        return ResponseEntity.ok(ApiResponse.success(detectionService.getActiveAlerts()));
    }

    @GetMapping("/region/{regionName}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AnomalyAlertResponse>>> getByRegion(
            @PathVariable String regionName) {
        return ResponseEntity.ok(ApiResponse.success(detectionService.getAlertsByRegion(regionName)));
    }

    @PatchMapping("/{alertId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'GOVERNMENT_AGENT')")
    public ResponseEntity<ApiResponse<AnomalyAlertResponse>> acknowledgeAlert(
            @PathVariable UUID alertId,
            @Valid @RequestBody AcknowledgeAlertRequest request,
            @AuthenticationPrincipal User currentUser) {
        AnomalyAlertResponse response = detectionService.acknowledgeAlert(
                alertId, currentUser.getId(), request.getNotes());
        return ResponseEntity.ok(ApiResponse.success(response, "Alert acknowledged"));
    }
}
