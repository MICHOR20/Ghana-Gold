package com.goldsight.repository;

import com.goldsight.model.YieldPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface YieldPredictionRepository extends JpaRepository<YieldPrediction, UUID> {

    List<YieldPrediction> findByDepositIdOrderByCreatedAtDesc(UUID depositId);

    Optional<YieldPrediction> findTopByDepositIdOrderByCreatedAtDesc(UUID depositId);

    List<YieldPrediction> findByRequestedByIdOrderByCreatedAtDesc(UUID userId);

    @Query("""
        SELECT AVG(p.predictedYieldGramsPerTon)
        FROM YieldPrediction p
        WHERE p.deposit.region = :region
        """)
    Optional<Double> findAverageYieldByRegion(@Param("region") String region);

    @Query("""
        SELECT p FROM YieldPrediction p
        WHERE p.riskLevel IN ('HIGH', 'VERY_HIGH')
        ORDER BY p.createdAt DESC
        """)
    List<YieldPrediction> findHighRiskPredictions();
}
