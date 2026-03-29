package com.goldsight.repository;

import com.goldsight.model.GoldDeposit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GoldDepositRepository extends JpaRepository<GoldDeposit, UUID> {

    List<GoldDeposit> findByRegionOrderBySiteNameAsc(String region);

    List<GoldDeposit> findByStatus(GoldDeposit.DepositStatus status);

    List<GoldDeposit> findByOwnerId(UUID ownerId);

    Page<GoldDeposit> findByOwnerId(UUID ownerId, Pageable pageable);

    boolean existsBySiteNameAndRegion(String siteName, String region);

    // Find deposits within a radius (km) of a coordinate using PostGIS
    @Query(value = """
        SELECT * FROM gold_deposits
        WHERE ST_DWithin(
            geom,
            ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
            :radiusMeters
        )
        ORDER BY ST_Distance(geom, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography)
        """, nativeQuery = true)
    List<GoldDeposit> findWithinRadius(
            @Param("lat") double latitude,
            @Param("lon") double longitude,
            @Param("radiusMeters") double radiusMeters
    );

    @Query("SELECT COUNT(d) FROM GoldDeposit d WHERE d.status = :status")
    long countByStatus(@Param("status") GoldDeposit.DepositStatus status);
}
