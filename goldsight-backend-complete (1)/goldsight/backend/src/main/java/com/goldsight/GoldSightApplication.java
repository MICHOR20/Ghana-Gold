package com.goldsight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * GoldSight AI — Main Application Entry Point
 *
 * A data-driven platform for gold mining intelligence:
 *  - Gold yield prediction using ML models
 *  - Illegal mining (galamsey) detection via anomaly analysis
 *  - Geospatial dashboard and operational insights
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class GoldSightApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoldSightApplication.class, args);
    }
}
