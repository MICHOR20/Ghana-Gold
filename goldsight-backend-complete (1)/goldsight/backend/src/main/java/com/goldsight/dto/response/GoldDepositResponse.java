package com.goldsight.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldsight.model.GoldDeposit;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GoldDepositResponse {
    private UUID   id;
    private String siteName;
    private String region;
    private Double latitude;
    private Double longitude;
    private Double soilPh;
    private Double ironContent;
    private Double silicaContent;
    private Double sulphideContent;
    private Double depthMeters;
    private String rockType;
    private Double previousYieldGramsPerTon;
    private BigDecimal areaHectares;
    private GoldDeposit.DepositStatus status;
    private String ownerEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static GoldDepositResponse from(GoldDeposit d) {
        return GoldDepositResponse.builder()
                .id(d.getId())
                .siteName(d.getSiteName())
                .region(d.getRegion())
                .latitude(d.getLatitude())
                .longitude(d.getLongitude())
                .soilPh(d.getSoilPh())
                .ironContent(d.getIronContent())
                .silicaContent(d.getSilicaContent())
                .sulphideContent(d.getSulphideContent())
                .depthMeters(d.getDepthMeters())
                .rockType(d.getRockType())
                .previousYieldGramsPerTon(d.getPreviousYieldGramsPerTon())
                .areaHectares(d.getAreaHectares())
                .status(d.getStatus())
                .ownerEmail(d.getOwner() != null ? d.getOwner().getEmail() : null)
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }
}
