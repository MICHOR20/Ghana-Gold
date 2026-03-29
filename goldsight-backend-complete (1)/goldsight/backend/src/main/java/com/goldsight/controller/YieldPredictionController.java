package com.goldsight.controller;

import com.goldsight.dto.request.PredictionRequest;
import com.goldsight.dto.response.ApiResponse;
import com.goldsight.dto.response.PredictionResponse;
import com.goldsight.model.User;
import com.goldsight.service.YieldPredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/predictions")
@RequiredArgsConstructor
public class YieldPredictionController {

    private final YieldPredictionService predictionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MINING_OPERATOR', 'CONSULTANT')")
    public ResponseEntity<ApiResponse<PredictionResponse>> predict(
            @Valid @RequestBody PredictionRequest request,
            @AuthenticationPrincipal User currentUser) {
        PredictionResponse result = predictionService.predict(request, currentUser);
        return ResponseEntity.ok(ApiResponse.success(result, "Prediction completed successfully"));
    }

    @GetMapping("/{depositId}/history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PredictionResponse>>> getPredictionHistory(
            @PathVariable UUID depositId) {
        return ResponseEntity.ok(ApiResponse.success(predictionService.getPredictionHistory(depositId)));
    }

    @GetMapping("/{depositId}/latest")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PredictionResponse>> getLatestPrediction(
            @PathVariable UUID depositId) {
        return ResponseEntity.ok(ApiResponse.success(predictionService.getLatestPrediction(depositId)));
    }
}
