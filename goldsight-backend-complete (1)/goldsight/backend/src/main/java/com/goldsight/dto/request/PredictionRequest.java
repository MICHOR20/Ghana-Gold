package com.goldsight.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.UUID;

@Data
public class PredictionRequest {

    @NotNull(message = "Deposit ID is required")
    private UUID depositId;

    // Optional parameter overrides — used when supplying fresh field readings
    @DecimalMin("0.0") @DecimalMax("15.0")
    private Double sulphideContentOverride;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double silicaContentOverride;
}
