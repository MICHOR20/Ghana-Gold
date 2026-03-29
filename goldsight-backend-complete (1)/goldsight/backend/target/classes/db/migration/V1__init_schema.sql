-- ============================================================
-- GoldSight AI — Database Migration V1
-- PostgreSQL + PostGIS
-- ============================================================

-- Enable PostGIS extension for geospatial queries
CREATE EXTENSION IF NOT EXISTS "postgis";
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ─── Users ───────────────────────────────────────────────────────────────────
CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    organisation  VARCHAR(200),
    is_active     BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at TIMESTAMP,
    created_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role    VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE INDEX idx_users_email ON users(email);

-- ─── Gold Deposits ────────────────────────────────────────────────────────────
CREATE TABLE gold_deposits (
    id                           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    site_name                    VARCHAR(200) NOT NULL,
    region                       VARCHAR(100) NOT NULL,
    latitude                     DOUBLE PRECISION NOT NULL,
    longitude                    DOUBLE PRECISION NOT NULL,
    geom                         GEOGRAPHY(POINT, 4326),  -- PostGIS spatial column
    soil_ph                      DOUBLE PRECISION,
    iron_content                 DOUBLE PRECISION,
    silica_content               DOUBLE PRECISION,
    sulphide_content             DOUBLE PRECISION,
    depth_meters                 DOUBLE PRECISION,
    rock_type                    VARCHAR(50),
    previous_yield_grams_per_ton DOUBLE PRECISION,
    area_hectares                NUMERIC(12, 4),
    deposit_status               VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    owner_id                     UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at                   TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Auto-populate the geom column from lat/lon
CREATE OR REPLACE FUNCTION update_deposit_geom()
RETURNS TRIGGER AS $$
BEGIN
    NEW.geom = ST_SetSRID(ST_MakePoint(NEW.longitude, NEW.latitude), 4326)::GEOGRAPHY;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_deposit_geom
BEFORE INSERT OR UPDATE ON gold_deposits
FOR EACH ROW EXECUTE FUNCTION update_deposit_geom();

CREATE INDEX idx_deposits_region   ON gold_deposits(region);
CREATE INDEX idx_deposits_status   ON gold_deposits(deposit_status);
CREATE INDEX idx_deposits_geom     ON gold_deposits USING GIST(geom);
CREATE INDEX idx_deposits_owner    ON gold_deposits(owner_id);

-- ─── Yield Predictions ───────────────────────────────────────────────────────
CREATE TABLE yield_predictions (
    id                          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    deposit_id                  UUID NOT NULL REFERENCES gold_deposits(id) ON DELETE CASCADE,
    requested_by                UUID REFERENCES users(id) ON DELETE SET NULL,
    predicted_yield_grams_per_ton DOUBLE PRECISION NOT NULL,
    confidence_score            DOUBLE PRECISION NOT NULL,
    lower_bound                 DOUBLE PRECISION,
    upper_bound                 DOUBLE PRECISION,
    model_version               VARCHAR(20),
    algorithm_used              VARCHAR(50),
    feature_importances         TEXT,
    risk_level                  VARCHAR(20) NOT NULL,
    recommendations             TEXT,
    created_at                  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_predictions_deposit    ON yield_predictions(deposit_id);
CREATE INDEX idx_predictions_created    ON yield_predictions(created_at DESC);
CREATE INDEX idx_predictions_risk       ON yield_predictions(risk_level);

-- ─── Anomaly Alerts ───────────────────────────────────────────────────────────
CREATE TABLE anomaly_alerts (
    id                       UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    latitude                 DOUBLE PRECISION NOT NULL,
    longitude                DOUBLE PRECISION NOT NULL,
    geom                     GEOGRAPHY(POINT, 4326),
    affected_area_km2        DOUBLE PRECISION,
    region_name              VARCHAR(200),
    anomaly_type             VARCHAR(50) NOT NULL,
    severity                 VARCHAR(20) NOT NULL,
    confidence_score         DOUBLE PRECISION NOT NULL,
    ndvi_change              DOUBLE PRECISION,
    water_turbidity_change   DOUBLE PRECISION,
    land_area_disturbed_ha   DOUBLE PRECISION,
    detected_at              TIMESTAMP,
    satellite_source         VARCHAR(50),
    image_url                TEXT,
    status                   VARCHAR(20) NOT NULL DEFAULT 'NEW',
    acknowledged_by          UUID,
    acknowledged_at          TIMESTAMP,
    resolution_notes         TEXT,
    created_at               TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION update_alert_geom()
RETURNS TRIGGER AS $$
BEGIN
    NEW.geom = ST_SetSRID(ST_MakePoint(NEW.longitude, NEW.latitude), 4326)::GEOGRAPHY;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_alert_geom
BEFORE INSERT OR UPDATE ON anomaly_alerts
FOR EACH ROW EXECUTE FUNCTION update_alert_geom();

CREATE INDEX idx_alerts_status    ON anomaly_alerts(status);
CREATE INDEX idx_alerts_severity  ON anomaly_alerts(severity);
CREATE INDEX idx_alerts_region    ON anomaly_alerts(region_name);
CREATE INDEX idx_alerts_geom      ON anomaly_alerts USING GIST(geom);
CREATE INDEX idx_alerts_created   ON anomaly_alerts(created_at DESC);

-- ─── Audit Log ───────────────────────────────────────────────────────────────
CREATE TABLE audit_logs (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID REFERENCES users(id) ON DELETE SET NULL,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   UUID,
    details     JSONB,
    ip_address  VARCHAR(45),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_user      ON audit_logs(user_id);
CREATE INDEX idx_audit_entity    ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_created   ON audit_logs(created_at DESC);

-- ─── Seed data ───────────────────────────────────────────────────────────────
-- Default admin user (password: Admin@GoldSight123 — change immediately)
INSERT INTO users (id, email, password, first_name, last_name, organisation, is_active)
VALUES (
    uuid_generate_v4(),
    'admin@goldsight.ai',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQyCfhe/bqedHJKgGRCHJECeO',
    'GoldSight', 'Admin', 'GoldSight AI', TRUE
);

INSERT INTO user_roles (user_id, role)
SELECT id, 'ADMIN' FROM users WHERE email = 'admin@goldsight.ai';

-- Sample Ghana regions for demo
INSERT INTO gold_deposits (site_name, region, latitude, longitude, soil_ph, iron_content,
                            silica_content, sulphide_content, depth_meters, rock_type,
                            area_hectares, deposit_status)
VALUES
    ('Obuasi North Block', 'Ashanti', 6.2034, -1.6744, 6.1, 12.4, 68.2, 3.8, 120.0, 'schist', 450.0, 'ACTIVE'),
    ('Bogoso Extension', 'Western', 5.5500, -2.0200, 5.9, 9.1, 72.5, 2.1, 85.0, 'quartzite', 280.0, 'ACTIVE'),
    ('Prestea Deep', 'Western', 5.4200, -2.1300, 6.4, 14.2, 61.0, 4.5, 200.0, 'schist', 320.0, 'ACTIVE'),
    ('Tarkwa North', 'Western', 5.3000, -1.9800, 6.7, 8.3, 75.3, 1.2, 60.0, 'sandstone', 800.0, 'ACTIVE'),
    ('Akyem Block A', 'Eastern', 6.3800, -0.9100, 6.0, 11.8, 66.9, 3.2, 140.0, 'granite', 390.0, 'UNDER_REVIEW');
