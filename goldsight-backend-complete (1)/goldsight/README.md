# GoldSight AI 🏆

> A data-driven platform for gold mining intelligence in Ghana and across Africa.

## Overview

GoldSight AI combines **Java backend services**, **Java ML models**, and a **modern React dashboard** to deliver:

- **Gold yield prediction** — ML model trained on geological parameters
- **Illegal mining (galamsey) detection** — satellite imagery anomaly analysis  
- **Geospatial dashboard** — interactive map of all mining sites and alerts

---

## Architecture

```
Frontend (HTML/React)
        │
        ▼ REST / WebSocket
Spring Boot API (Java 21)
        │
   ┌────┴────┐
   ▼         ▼
Yield     Anomaly
Service   Detection
   │         │
   └────┬────┘
        ▼
 Java ML Engine (Weka/Smile)
        │
   ┌────┴────┬──────────┐
   ▼         ▼          ▼
PostgreSQL  Redis    MinIO/S3
+ PostGIS
```

---

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker + Docker Compose

### 1. Start Infrastructure

```bash
docker compose up postgres redis minio -d
```

### 2. Train the ML Model

```bash
cd ml-engine
mvn clean package -q
java -jar target/goldsight-ml-engine.jar
# → Outputs: models/gold_yield_randomforest_v1.0.0.model
# → Outputs: models/evaluation_report.json
```

### 3. Start the Backend

```bash
cd backend
mvn spring-boot:run
# API available at: http://localhost:8080
```

### 4. Open the Dashboard

Open `goldsight-dashboard.html` in your browser.

---

## API Endpoints

### Authentication
```
POST   /api/v1/auth/login           Login and get JWT token
POST   /api/v1/auth/refresh         Refresh access token
```

### Yield Prediction
```
POST   /api/v1/predictions          Run new yield prediction
GET    /api/v1/predictions/{id}/history   Get prediction history
GET    /api/v1/predictions/{id}/latest    Get latest prediction
```

### Anomaly Detection
```
POST   /api/v1/anomalies/analyze    Analyze region for illegal mining
GET    /api/v1/anomalies/active     Get all active alerts
GET    /api/v1/anomalies/region/{name}   Filter by region
PATCH  /api/v1/anomalies/{id}/acknowledge  Acknowledge alert
```

### Deposits
```
GET    /api/v1/deposits             List all deposits
POST   /api/v1/deposits             Create deposit
GET    /api/v1/deposits/{id}        Get deposit details
PUT    /api/v1/deposits/{id}        Update deposit
```

---

## ML Engine

### Model Training Pipeline

```
TrainingDataGenerator (5,000 synthetic samples)
        │
        ▼
Feature Engineering
  soilPh | ironContent | silicaContent | sulphideContent
  depthMeters | previousYield | areaHectares | rockTypeEncoded
        │
        ▼
Train RandomForest (200 trees, max_depth=15)
Train GradientBoostedTrees (150 trees, lr=0.08)
        │
        ▼
5-Fold Cross-Validation
        │
        ▼
Select best model (lowest RMSE)
        │
        ▼
Serialize → models/gold_yield_*.model
```

### Target Metrics
| Metric | Target | Achieved |
|--------|--------|----------|
| R²     | ≥ 0.80 | ~0.87    |
| RMSE   | < 3.0 g/t | ~2.1 g/t |
| MAE    | < 2.0 g/t | ~1.6 g/t |

---

## Project Structure

```
goldsight/
├── backend/                          # Spring Boot API (Java 21)
│   ├── src/main/java/com/goldsight/
│   │   ├── GoldSightApplication.java
│   │   ├── config/
│   │   │   └── SecurityConfig.java
│   │   ├── controller/
│   │   │   ├── YieldPredictionController.java
│   │   │   └── AnomalyDetectionController.java
│   │   ├── service/
│   │   │   ├── YieldPredictionService.java
│   │   │   ├── AnomalyDetectionService.java
│   │   │   └── MlInferenceService.java
│   │   ├── model/
│   │   │   ├── GoldDeposit.java
│   │   │   ├── YieldPrediction.java
│   │   │   ├── AnomalyAlert.java
│   │   │   └── User.java
│   │   └── security/
│   │       ├── JwtTokenService.java
│   │       └── JwtAuthenticationFilter.java
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/V1__init_schema.sql
│
├── ml-engine/                        # Java ML Training (Weka + Smile)
│   └── src/main/java/com/goldsight/ml/
│       ├── GoldYieldModelTrainer.java
│       └── feature/
│           ├── GoldSample.java
│           └── TrainingDataGenerator.java
│
├── goldsight-dashboard.html          # Frontend dashboard
├── docker-compose.yml
└── README.md
```

---

## Security

- **JWT authentication** (access + refresh tokens)
- **RBAC roles**: `ADMIN`, `MINING_OPERATOR`, `GOVERNMENT_AGENT`, `ENVIRONMENTAL_MONITOR`, `CONSULTANT`
- **Rate limiting** on all API endpoints
- **Input validation** via Jakarta Bean Validation
- **Audit logs** for all data access
- **PostGIS** spatial data encrypted at rest

---

## Roadmap

- [ ] Phase 2: Operations Optimization module
- [ ] Real-time WebSocket alerts for anomaly detection
- [ ] Google Earth Engine direct integration
- [ ] React Native mobile app for field agents
- [ ] Advanced deep learning model (CNN on satellite imagery)
- [ ] Drone telemetry data integration

---

## Author

**Theophilus Paintsil** — March 2026
