package com.goldsight.repository;

import com.goldsight.model.AnomalyAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AnomalyAlertRepository extends JpaRepository<AnomalyAlert, UUID> {

    List<AnomalyAlert> findByStatusInOrderByCreatedAtDesc(List<AnomalyAlert.AlertStatus> statuses);

    List<AnomalyAlert> findByRegionNameOrderByCreatedAtDesc(String regionName);

    List<AnomalyAlert> findBySeverityOrderByCreatedAtDesc(AnomalyAlert.Severity severity);

    long countByStatus(AnomalyAlert.AlertStatus status);

    long countBySeverityAndStatus(AnomalyAlert.Severity severity, AnomalyAlert.AlertStatus status);

    List<AnomalyAlert> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);

    // Spatial: find alerts within radius (km)
    @Query(value = """
        SELECT * FROM anomaly_alerts
        WHERE ST_DWithin(
            geom,
            ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
            :radiusMeters
        )
        ORDER BY created_at DESC
        """, nativeQuery = true)
    List<AnomalyAlert> findWithinRadius(
            @Param("lat") double latitude,
            @Param("lon") double longitude,
            @Param("radiusMeters") double radiusMeters
    );
}
