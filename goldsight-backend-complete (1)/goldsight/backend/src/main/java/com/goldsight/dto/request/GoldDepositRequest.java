package com.goldsight.dto.request;

import com.goldsight.model.GoldDeposit;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class GoldDepositRequest {

    @NotBlank(message = "Site name is required")
    @Size(max = 200)
    private String siteName;

    @NotBlank(message = "Region is required")
    @Size(max = 100)
    private String region;

    @NotNull
    @DecimalMin("-90.0") @DecimalMax("90.0")
    private Double latitude;

    @NotNull
    @DecimalMin("-180.0") @DecimalMax("180.0")
    private Double longitude;

    @DecimalMin("0.0") @DecimalMax("14.0")
    private Double soilPh;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double ironContent;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double silicaContent;

    @DecimalMin("0.0") @DecimalMax("15.0")
    private Double sulphideContent;

    @DecimalMin("0.0") @DecimalMax("1000.0")
    private Double depthMeters;

    @Size(max = 50)
    private String rockType;

    @DecimalMin("0.0")
    private Double previousYieldGramsPerTon;

    @DecimalMin("0.01")
    private BigDecimal areaHectares;

    private GoldDeposit.DepositStatus status = GoldDeposit.DepositStatus.ACTIVE;
}
