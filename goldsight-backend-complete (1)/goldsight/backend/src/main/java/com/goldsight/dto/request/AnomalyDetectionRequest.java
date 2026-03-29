package com.goldsight.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AnomalyDetectionRequest {

    @NotBlank(message = "Region name is required")
    private String regionName;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0",  message = "Latitude must be <= 90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0",  message = "Longitude must be <= 180")
    private Double longitude;

    @DecimalMin(value = "1.0")
    @DecimalMax(value = "500.0")
    private double radiusKm = 25.0;

    @Min(1) @Max(365)
    private int daysToLookBack = 30;
}
