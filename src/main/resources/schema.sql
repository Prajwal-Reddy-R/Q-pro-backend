-- ============================================================================
-- QueueWise Pro (V2.1 Frozen) — Unified MySQL 8.0 Schema & Shared Test Seed Data
-- ============================================================================
-- Purpose: Single source of truth so all 4 backend developers test against the
--          exact same 16 tables, 7 composite indexes, credentials, and IDs.
-- Target:  MySQL 8.0+ (InnoDB, utf8mb4) | Spring Boot 3.4 (ddl-auto=validate)
-- Load:    mysql -u root -p < schema.sql
-- ============================================================================
-- QUICK TEST CHEAT SHEET (SHARED ACROSS DEV 1, DEV 2, DEV 3, DEV 4)
-- ----------------------------------------------------------------------------
-- Tenant 1 (Primary): org_code = 'CITY-HOSP' (id = 1, vip_enabled = 0)
-- Tenant 2 (Isolation): org_code = 'APEX-CLINIC' (id = 2, vip_enabled = 1)
-- Branch 1 (Main): 'CITY-MAIN' (id = 1, Lat: 12.971599, Lng: 77.594566)
--   QR Secret: 'CITY_MAIN_HMAC_SECRET_KEY_2026_V21'
-- Branch 2 (Spillover): 'CITY-INDI' (id = 2, Lat: 12.978369, Lng: 77.640836)
--
-- Logins (All passwords = 'Pass@123'):
--   • ORG_ADMIN (Tenant 1): admin@citycare.org  | PIN: 1111 (user_id = 1)
--   • STAFF     (Tenant 1): priya@citycare.org  | PIN: 2222 (user_id = 2, Counter C-01)
--   • STAFF     (Tenant 1): rahul@citycare.org  | PIN: 3333 (user_id = 3, Counter C-02)
--   • ORG_ADMIN (Tenant 2): admin@apexclinic.org| PIN: 4444 (user_id = 4, Cross-tenant test)
--
-- Services (Branch 1):
--   • id = 1 (GEN)  : General OPD (10m) — Active tokens exist (DELETE blocked)
--   • id = 2 (LAB)  : Pathology Lab (12m) — Required Docs: 'Doctor Lab Requisition,Government ID'
--   • id = 3 (PHARM): Outpatient Pharmacy (5m)
--   • id = 4 (CARD) : Cardiology Specialist (15m)
--   • id = 5 (DENT) : Dental Checkup (15m) — 0 active tokens (DELETE succeeds)
--
-- Counters (Branch 1):
--   • id = 1 (C-01): OPEN, Wheelchair=TRUE, Staff=Priya (id=2), CurrentToken=1
--   • id = 2 (C-02): OPEN, Wheelchair=FALSE, Staff=Rahul (id=3), CurrentToken=NULL
--   • id = 3 (C-03): DRAINING, Wheelchair=TRUE, CurrentToken=6 (LAB-001)
--   • id = 4 (C-04): PAUSED, Wheelchair=TRUE, CurrentToken=NULL
--
-- Pre-Seeded Tokens (Every Lifecycle State Ready to Test):
--   • id = 1 (GEN-001, PIN 1001): IN_SERVICE at C-01 -> Test /complete & /undoComplete
--   • id = 2 (GEN-002, PIN 2002): READY (SENIOR_CITIZEN) -> Test /transfer, /snooze, /roam-lock
--   • id = 3 (GEN-003, PIN 3003): BOOKED (ONLINE, PREGNANT) -> Test /arrive & /recover
--   • id = 4 (GEN-004, PIN 4004): HOLD_DOCS (PWD_DISABLED) -> Test /verify-docs
--   • id = 5 (GEN-005, PIN 5005): NO_SHOW_GRACE -> Test /recover-missed (Pos + 2)
--   • id = 6 (LAB-001, PIN 6006): IN_SERVICE (EMERGENCY on DRAINING Counter C-03)
--   • id = 7 (PHARM-001, PIN 7007): COMPLETED (No feedback yet) -> Test POST /feedback
--   • id = 8 (OFF-001, PIN 8008): COMPLETED (client_sync_id='OFFLINE-SYNC-SEED-001') -> Test idempotency
--
-- Customers (Tenant 1):
--   • id = 1..5: Have active tokens (Test max_active_tokens = 1 anti-hoarding guard)
--   • id = 6 (Arjun Das, +919876543215): 0 active tokens -> Use for fresh booking tests!
-- ============================================================================

CREATE DATABASE IF NOT EXISTS queuewise_pro
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE queuewise_pro;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS analytics;
DROP TABLE IF EXISTS feedback;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS wait_predictions;
DROP TABLE IF EXISTS token_events;
DROP TABLE IF EXISTS token_readiness_checks;
DROP TABLE IF EXISTS tokens;
DROP TABLE IF EXISTS service_sequences;
DROP TABLE IF EXISTS counters;
DROP TABLE IF EXISTS service_edges;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS password_reset_tokens;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS branches;
DROP TABLE IF EXISTS tenants;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- SECTION A: DEVELOPER 1 TABLES (Tenants, Branches, Users, Password Resets)
-- ============================================================================

CREATE TABLE tenants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    org_code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    vip_enabled TINYINT(1) NOT NULL DEFAULT 0,
    max_active_tokens INT NOT NULL DEFAULT 1,
    no_show_grace_seconds INT NOT NULL DEFAULT 90,
    priority_grace_seconds INT NOT NULL DEFAULT 180,
    auto_dispatch_seconds INT NOT NULL DEFAULT 15,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    code VARCHAR(32) NOT NULL,
    name VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DECIMAL(10, 6) NOT NULL,
    longitude DECIMAL(10, 6) NOT NULL,
    geofence_radius_meters INT NOT NULL DEFAULT 150,
    open_time TIME NOT NULL,
    close_time TIME NOT NULL,
    cutoff_minutes INT NOT NULL DEFAULT 30,
    qr_secret VARCHAR(128) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_branches_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT fk_branches_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    staff_pin VARCHAR(10) NULL,
    role VARCHAR(24) NOT NULL, -- ORG_ADMIN, STAFF
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_users_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    reset_token VARCHAR(128) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    is_used TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prt_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- SECTION B: DEVELOPER 2 TABLES (Services, DAG Edges, Counters, Readiness)
-- ============================================================================

CREATE TABLE services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    code VARCHAR(24) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    avg_service_minutes INT NOT NULL DEFAULT 10,
    required_docs VARCHAR(500) NULL,
    optional_docs VARCHAR(500) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_services_branch_code UNIQUE (tenant_id, branch_id, code),
    CONSTRAINT fk_services_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_services_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE service_edges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    from_service_id BIGINT NOT NULL,
    to_service_id BIGINT NOT NULL,
    walk_minutes INT NOT NULL DEFAULT 2,
    is_mandatory TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_service_edges_pair UNIQUE (tenant_id, branch_id, from_service_id, to_service_id),
    CONSTRAINT fk_edges_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_edges_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_edges_from FOREIGN KEY (from_service_id) REFERENCES services(id) ON DELETE CASCADE,
    CONSTRAINT fk_edges_to FOREIGN KEY (to_service_id) REFERENCES services(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE counters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    counter_code VARCHAR(24) NOT NULL,
    counter_name VARCHAR(80) NOT NULL,
    assigned_staff_id BIGINT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PAUSED', -- OPEN, DRAINING, PAUSED, CLOSED
    is_wheelchair_accessible TINYINT(1) NOT NULL DEFAULT 0,
    current_token_id BIGINT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_counters_branch_code UNIQUE (tenant_id, branch_id, counter_code),
    CONSTRAINT fk_counters_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_counters_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_counters_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    CONSTRAINT fk_counters_staff FOREIGN KEY (assigned_staff_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================================
-- SECTION C: DEVELOPER 4 CUSTOMER TABLE (Parent of Tokens)
-- ============================================================================

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    phone VARCHAR(24) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NULL,
    default_priority_tier VARCHAR(24) NOT NULL DEFAULT 'REGULAR',
    push_endpoint VARCHAR(500) NULL,
    push_p256dh VARCHAR(255) NULL,
    push_auth VARCHAR(255) NULL,
    total_visits INT NOT NULL DEFAULT 0,
    no_show_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_customers_tenant_phone UNIQUE (tenant_id, phone),
    CONSTRAINT fk_customers_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- SECTION D: DEVELOPER 3 TABLES (Sequences, Tokens, Token Events, Predictions)
-- ============================================================================

CREATE TABLE service_sequences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    sequence_date DATE NOT NULL,
    last_number INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_seq_branch_service_date UNIQUE (tenant_id, branch_id, service_id, sequence_date),
    CONSTRAINT fk_seq_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_seq_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_seq_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    counter_id BIGINT NULL,
    token_number VARCHAR(24) NOT NULL,
    recovery_pin VARCHAR(6) NOT NULL,
    source VARCHAR(24) NOT NULL, -- ONLINE, APPOINTMENT, WALK_IN, OFFLINE_SYNC
    client_sync_id VARCHAR(64) NULL,
    status VARCHAR(24) NOT NULL, -- BOOKED, READY, HOLD_DOCS, CALLED, IN_SERVICE, NO_SHOW_GRACE, COMPLETED, NO_SHOW, CANCELLED
    priority_tier VARCHAR(24) NOT NULL DEFAULT 'REGULAR', -- EMERGENCY, PWD_DISABLED, PREGNANT, SENIOR_CITIZEN, VIP, REGULAR
    priority_verified TINYINT(1) NOT NULL DEFAULT 0,
    effective_priority_score INT NOT NULL DEFAULT 10,
    is_roam_locked TINYINT(1) NOT NULL DEFAULT 0,
    roam_until TIMESTAMP NULL,
    snooze_count INT NOT NULL DEFAULT 0,
    recovery_count INT NOT NULL DEFAULT 0,
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    arrived_at TIMESTAMP NULL,
    called_at TIMESTAMP NULL,
    service_started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    grace_expires_at TIMESTAMP NULL,
    version BIGINT NOT NULL DEFAULT 0, -- JPA @Version Optimistic Locking
    CONSTRAINT uk_tokens_client_sync UNIQUE (tenant_id, client_sync_id),
    CONSTRAINT fk_tokens_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_tokens_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_tokens_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    CONSTRAINT fk_tokens_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT fk_tokens_counter FOREIGN KEY (counter_id) REFERENCES counters(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE token_readiness_checks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    token_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    document_name VARCHAR(120) NOT NULL,
    is_required TINYINT(1) NOT NULL DEFAULT 1,
    is_verified TINYINT(1) NOT NULL DEFAULT 0,
    verified_by_user_id BIGINT NULL,
    verified_at TIMESTAMP NULL,
    remarks VARCHAR(255) NULL,
    CONSTRAINT fk_trc_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_trc_token FOREIGN KEY (token_id) REFERENCES tokens(id) ON DELETE CASCADE,
    CONSTRAINT fk_trc_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    CONSTRAINT fk_trc_user FOREIGN KEY (verified_by_user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE token_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    token_id BIGINT NOT NULL,
    counter_id BIGINT NULL,
    actor_user_id BIGINT NULL,
    event_type VARCHAR(32) NOT NULL,
    from_status VARCHAR(24) NULL,
    to_status VARCHAR(24) NOT NULL,
    metadata_json VARCHAR(500) NULL,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    CONSTRAINT fk_te_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_te_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_te_token FOREIGN KEY (token_id) REFERENCES tokens(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE wait_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    token_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    predicted_wait_minutes INT NOT NULL,
    window_start_minutes INT NOT NULL,
    window_end_minutes INT NOT NULL,
    confidence_pct DECIMAL(5, 2) NOT NULL DEFAULT 85.00,
    ema_service_minutes DECIMAL(6, 2) NOT NULL,
    calculated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wp_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_wp_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_wp_token FOREIGN KEY (token_id) REFERENCES tokens(id) ON DELETE CASCADE,
    CONSTRAINT fk_wp_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- SECTION E: DEVELOPER 4 TABLES (Notifications, Feedback, Analytics Rollups)
-- ============================================================================

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    token_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    type VARCHAR(32) NOT NULL, -- TOKEN_ISSUED, LEAVE_NOW, TOKEN_CALLED, RECOVERY_ALERT, FEEDBACK_REQUEST
    title VARCHAR(120) NOT NULL,
    message VARCHAR(500) NOT NULL,
    delivery_channel VARCHAR(24) NOT NULL DEFAULT 'WEB_PUSH',
    is_delivered TINYINT(1) NOT NULL DEFAULT 0,
    is_acknowledged TINYINT(1) NOT NULL DEFAULT 0,
    acknowledged_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_token FOREIGN KEY (token_id) REFERENCES tokens(id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    token_id BIGINT NOT NULL UNIQUE,
    service_id BIGINT NOT NULL,
    counter_id BIGINT NULL,
    customer_id BIGINT NOT NULL,
    rating INT NOT NULL, -- 1 to 5
    wait_satisfaction INT NOT NULL, -- 1 to 5
    comment VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fb_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_fb_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_fb_token FOREIGN KEY (token_id) REFERENCES tokens(id) ON DELETE CASCADE,
    CONSTRAINT fk_fb_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    CONSTRAINT fk_fb_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE analytics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    service_id BIGINT NULL,
    bucket_date DATE NOT NULL,
    bucket_hour INT NULL, -- 0-23 for HOURLY, NULL for DAILY
    granularity VARCHAR(16) NOT NULL, -- HOURLY, DAILY
    tokens_issued INT NOT NULL DEFAULT 0,
    tokens_completed INT NOT NULL DEFAULT 0,
    tokens_no_show INT NOT NULL DEFAULT 0,
    tokens_abandoned INT NOT NULL DEFAULT 0,
    avg_wait_minutes DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    avg_service_minutes DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    queue_health_score DECIMAL(5, 2) NOT NULL DEFAULT 100.00,
    jains_fairness_score DECIMAL(5, 4) NOT NULL DEFAULT 1.0000,
    counter_utilization_pct DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_analytics_bucket UNIQUE (tenant_id, branch_id, service_id, bucket_date, bucket_hour, granularity),
    CONSTRAINT fk_analytics_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_analytics_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_analytics_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================================
-- SECTION F: 7 COMPOSITE INDEXES (High-Throughput Query & Concurrency Tuning)
-- ============================================================================

CREATE INDEX idx_tokens_branch_status_priority
    ON tokens (tenant_id, branch_id, status, effective_priority_score DESC, issued_at ASC);

CREATE INDEX idx_tokens_tenant_customer_status
    ON tokens (tenant_id, customer_id, status);

CREATE INDEX idx_token_events_branch_time
    ON token_events (tenant_id, branch_id, created_at);

CREATE INDEX idx_counters_branch_service_status
    ON counters (tenant_id, branch_id, service_id, status);

CREATE INDEX idx_notifications_token_ack
    ON notifications (tenant_id, token_id, is_acknowledged);

CREATE INDEX idx_analytics_branch_date_gran
    ON analytics (tenant_id, branch_id, bucket_date, granularity);

CREATE INDEX idx_service_edges_branch_from
    ON service_edges (tenant_id, branch_id, from_service_id);

-- ============================================================================
-- SECTION G: UNIFIED SEED DATA (Deterministic IDs for All 36 Endpoints)
-- ============================================================================

-- 1. Tenants
INSERT INTO tenants (id, org_code, name, vip_enabled, max_active_tokens, no_show_grace_seconds, priority_grace_seconds, auto_dispatch_seconds) VALUES
(1, 'CITY-HOSP', 'CityCare Multi-Specialty Hospital', 0, 1, 90, 180, 15),
(2, 'APEX-CLINIC', 'Apex Diagnostics & Polyclinic', 1, 1, 90, 180, 15);

-- 2. Branches
INSERT INTO branches (id, tenant_id, code, name, address, latitude, longitude, geofence_radius_meters, open_time, close_time, cutoff_minutes, qr_secret, is_active) VALUES
(1, 1, 'CITY-MAIN', 'CityCare Main Campus - Bengaluru', '100 MG Road, Bengaluru, Karnataka', 12.971599, 77.594566, 150, '08:00:00', '22:00:00', 30, 'CITY_MAIN_HMAC_SECRET_KEY_2026_V21', 1),
(2, 1, 'CITY-INDI', 'CityCare Indiranagar Clinic', '42 100 Feet Road, Indiranagar, Bengaluru', 12.978369, 77.640836, 150, '08:00:00', '21:00:00', 30, 'CITY_INDI_HMAC_SECRET_KEY_2026_V21', 1),
(3, 2, 'APEX-KORA', 'Apex Koramangala Center', '80 Feet Road, Koramangala, Bengaluru', 12.935192, 77.624481, 150, '08:30:00', '20:30:00', 30, 'APEX_KORA_HMAC_SECRET_KEY_2026_V21', 1);

-- 3. Users (Password for all users = 'Pass@123')
INSERT INTO users (id, tenant_id, branch_id, full_name, email, password_hash, staff_pin, role, is_active) VALUES
(1, 1, 1, 'Dr. Vikramaditya Rao (Admin)', 'admin@citycare.org', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1a.H8.xO2j2B0xN8Y/p7Z9u6x.1e', '1111', 'ORG_ADMIN', 1),
(2, 1, 1, 'Priya Nair (Desk Officer)', 'priya@citycare.org', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1a.H8.xO2j2B0xN8Y/p7Z9u6x.1e', '2222', 'STAFF', 1),
(3, 1, 1, 'Rahul Deshmukh (Desk Officer)', 'rahul@citycare.org', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1a.H8.xO2j2B0xN8Y/p7Z9u6x.1e', '3333', 'STAFF', 1),
(4, 2, 3, 'Sneha Kapoor (Apex Admin)', 'admin@apexclinic.org', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1a.H8.xO2j2B0xN8Y/p7Z9u6x.1e', '4444', 'ORG_ADMIN', 1);

-- 4. Password Reset Tokens
INSERT INTO password_reset_tokens (id, tenant_id, user_id, reset_token, expires_at, is_used) VALUES
(1, 1, 2, 'RESET-CITY-VALID-2026', DATE_ADD(NOW(), INTERVAL 1 HOUR), 0),
(2, 1, 3, 'RESET-CITY-EXPIRED-2026', DATE_SUB(NOW(), INTERVAL 24 HOUR), 0);

-- 5. Services (Branch 1 & Branch 2)
INSERT INTO services (id, tenant_id, branch_id, code, name, description, avg_service_minutes, required_docs, optional_docs, is_active) VALUES
(1, 1, 1, 'GEN', 'General OPD Consultation', 'Primary outpatient physician triage and consultation', 10, 'Government ID', 'Insurance Card', 1),
(2, 1, 1, 'LAB', 'Pathology & Blood Lab', 'Diagnostic blood, urine, and sample collection', 12, 'Doctor Lab Requisition,Government ID', 'Fasting Slip', 1),
(3, 1, 1, 'PHARM', 'Outpatient Pharmacy', 'Prescription medicine dispensing and billing', 5, 'Signed Prescription', NULL, 1),
(4, 1, 1, 'CARD', 'Cardiology Specialist', 'ECG, Echo, and cardiac specialist review', 15, 'ECG Report,Referral Letter', 'Past Echo Report', 1),
(5, 1, 1, 'DENT', 'Dental Checkup (Deletable Test)', 'Routine dental screening with zero active tokens', 15, NULL, NULL, 1),
(6, 1, 2, 'GEN', 'General OPD (Indiranagar Spillover)', 'Satellite clinic general consultation', 8, 'Government ID', NULL, 1);

-- 6. Service Edges (Weighted DAG for Dijkstra Optimal Multi-Service Routing)
INSERT INTO service_edges (id, tenant_id, branch_id, from_service_id, to_service_id, walk_minutes, is_mandatory) VALUES
(1, 1, 1, 1, 2, 3, 0), -- GEN -> LAB (3m walk)
(2, 1, 1, 2, 3, 2, 1), -- LAB -> PHARM (2m walk)
(3, 1, 1, 1, 3, 4, 0), -- GEN -> PHARM direct (4m walk)
(4, 1, 1, 1, 4, 5, 0), -- GEN -> CARD (5m walk)
(5, 1, 1, 4, 3, 4, 0); -- CARD -> PHARM (4m walk)

-- 7. Counters (Branch 1)
INSERT INTO counters (id, tenant_id, branch_id, service_id, counter_code, counter_name, assigned_staff_id, status, is_wheelchair_accessible, current_token_id) VALUES
(1, 1, 1, 1, 'C-01', 'OPD Ground Desk 1 (Accessible)', 2, 'OPEN', 1, 1),
(2, 1, 1, 1, 'C-02', 'OPD First Floor Desk 2', 3, 'OPEN', 0, NULL),
(3, 1, 1, 2, 'C-03', 'Lab Sample Bay 1 (Draining)', NULL, 'DRAINING', 1, 6),
(4, 1, 1, 3, 'C-04', 'Pharmacy Express Window', NULL, 'PAUSED', 1, NULL);

-- 8. Customers (Tenant 1)
INSERT INTO customers (id, tenant_id, phone, full_name, email, default_priority_tier, push_endpoint, push_p256dh, push_auth, total_visits, no_show_count) VALUES
(1, 1, '+919876543210', 'Ananya Sharma', 'ananya.sharma@example.com', 'REGULAR', 'https://fcm.googleapis.com/fcm/send/seed-endpoint-ananya', 'BNcRdreALRFXTkOOUHK1EtK2wtaz5Ry4YfYCA_0QTpQtUbVlUls0VJXg7A8u-Ts1XbjhazAkj7I99e8QcYP7DkM', 'tBHItJI5svbpez7KI4CCXg', 4, 0),
(2, 1, '+919876543211', 'Ramesh Iyer', 'ramesh.iyer@example.com', 'SENIOR_CITIZEN', NULL, NULL, NULL, 7, 0),
(3, 1, '+919876543212', 'Meera Nair', 'meera.nair@example.com', 'PREGNANT', NULL, NULL, NULL, 2, 0),
(4, 1, '+919876543213', 'Vikram Rao', 'vikram.rao@example.com', 'PWD_DISABLED', NULL, NULL, NULL, 3, 0),
(5, 1, '+919876543214', 'Kavya Menon', 'kavya.menon@example.com', 'REGULAR', NULL, NULL, NULL, 2, 1),
(6, 1, '+919876543215', 'Arjun Das (Free Customer)', 'arjun.das@example.com', 'REGULAR', NULL, NULL, NULL, 1, 0);

-- 9. Service Sequences (Today's Counters)
INSERT INTO service_sequences (id, tenant_id, branch_id, service_id, sequence_date, last_number) VALUES
(1, 1, 1, 1, CURDATE(), 5), -- GEN-001..005 issued
(2, 1, 1, 2, CURDATE(), 1), -- LAB-001 issued
(3, 1, 1, 3, CURDATE(), 1), -- PHARM-001 issued
(4, 1, 1, 4, CURDATE(), 0),
(5, 1, 1, 5, CURDATE(), 0);

-- 10. Tokens (Covering Every Lifecycle State & Priority Tier)
INSERT INTO tokens (
    id, tenant_id, branch_id, service_id, customer_id, counter_id,
    token_number, recovery_pin, source, client_sync_id, status,
    priority_tier, priority_verified, effective_priority_score,
    is_roam_locked, roam_until, snooze_count, recovery_count,
    issued_at, arrived_at, called_at, service_started_at, completed_at, grace_expires_at, version
) VALUES
-- Token 1: Active IN_SERVICE at Counter C-01 (Dev 3 tests /complete & /undoComplete)
(1, 1, 1, 1, 1, 1, 'GEN-001', '1001', 'WALK_IN', NULL, 'IN_SERVICE',
 'REGULAR', 1, 10, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 25 MINUTE), DATE_SUB(NOW(), INTERVAL 25 MINUTE),
 DATE_SUB(NOW(), INTERVAL 6 MINUTE), DATE_SUB(NOW(), INTERVAL 5 MINUTE), NULL, NULL, 1),

-- Token 2: READY Senior Citizen in queue (Dev 3 tests /snooze, /roam-lock; Dev 2 tests /transfer)
(2, 1, 1, 1, 2, NULL, 'GEN-002', '2002', 'WALK_IN', NULL, 'READY',
 'SENIOR_CITIZEN', 1, 40, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 18 MINUTE), DATE_SUB(NOW(), INTERVAL 18 MINUTE),
 NULL, NULL, NULL, NULL, 0),

-- Token 3: BOOKED Online Pregnant visitor (Dev 3 tests /arrive with QR/GPS & /recover)
(3, 1, 1, 1, 3, NULL, 'GEN-003', '3003', 'ONLINE', NULL, 'BOOKED',
 'PREGNANT', 0, 50, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 15 MINUTE), NULL,
 NULL, NULL, NULL, NULL, 0),

-- Token 4: HOLD_DOCS PwD visitor (Dev 2 tests POST /api/public/tokens/4/verify-docs)
(4, 1, 1, 2, 4, NULL, 'GEN-004', '4004', 'WALK_IN', NULL, 'HOLD_DOCS',
 'PWD_DISABLED', 1, 60, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 12 MINUTE), DATE_SUB(NOW(), INTERVAL 12 MINUTE),
 NULL, NULL, NULL, NULL, 0),

-- Token 5: NO_SHOW_GRACE visitor (Dev 3 tests POST /api/queue/tokens/5/recover-missed -> Pos + 2)
(5, 1, 1, 1, 5, NULL, 'GEN-005', '5005', 'WALK_IN', NULL, 'NO_SHOW_GRACE',
 'REGULAR', 1, 10, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 20 MINUTE), DATE_SUB(NOW(), INTERVAL 20 MINUTE),
 DATE_SUB(NOW(), INTERVAL 1 MINUTE), NULL, NULL, DATE_ADD(NOW(), INTERVAL 5 MINUTE), 1),

-- Token 6: EMERGENCY IN_SERVICE on DRAINING Counter C-03
(6, 1, 1, 2, 1, 3, 'LAB-001', '6006', 'WALK_IN', NULL, 'IN_SERVICE',
 'EMERGENCY', 1, 100, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 10 MINUTE), DATE_SUB(NOW(), INTERVAL 10 MINUTE),
 DATE_SUB(NOW(), INTERVAL 4 MINUTE), DATE_SUB(NOW(), INTERVAL 3 MINUTE), NULL, NULL, 1),

-- Token 7: COMPLETED token without feedback yet (Dev 4 tests POST /api/public/tokens/7/feedback)
(7, 1, 1, 3, 2, 4, 'PHARM-001', '7007', 'WALK_IN', NULL, 'COMPLETED',
 'SENIOR_CITIZEN', 1, 40, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 45 MINUTE), DATE_SUB(NOW(), INTERVAL 45 MINUTE),
 DATE_SUB(NOW(), INTERVAL 35 MINUTE), DATE_SUB(NOW(), INTERVAL 34 MINUTE), DATE_SUB(NOW(), INTERVAL 28 MINUTE), NULL, 2),

-- Token 8: COMPLETED offline-synced token (Dev 3 tests sync-offline idempotency)
(8, 1, 1, 1, 5, 1, 'OFF-001', '8008', 'OFFLINE_SYNC', 'OFFLINE-SYNC-SEED-001', 'COMPLETED',
 'REGULAR', 1, 10, 0, NULL, 0, 0,
 DATE_SUB(NOW(), INTERVAL 60 MINUTE), DATE_SUB(NOW(), INTERVAL 60 MINUTE),
 DATE_SUB(NOW(), INTERVAL 50 MINUTE), DATE_SUB(NOW(), INTERVAL 49 MINUTE), DATE_SUB(NOW(), INTERVAL 40 MINUTE), NULL, 2);

-- 11. Token Readiness Checks (Document Gatekeeper for Token 4 & Token 2)
INSERT INTO token_readiness_checks (id, tenant_id, token_id, service_id, document_name, is_required, is_verified, verified_by_user_id, verified_at, remarks) VALUES
(1, 1, 4, 2, 'Doctor Lab Requisition', 1, 0, NULL, NULL, 'Pending physical slip check'),
(2, 1, 4, 2, 'Government ID', 1, 1, 2, DATE_SUB(NOW(), INTERVAL 11 MINUTE), 'Aadhaar verified'),
(3, 1, 2, 1, 'Government ID', 1, 1, 2, DATE_SUB(NOW(), INTERVAL 17 MINUTE), 'Verified at reception');

-- 12. Token Events (Immutable TIMESTAMP(3) Audit Trail for Dev 4 Queue Replay)
INSERT INTO token_events (id, tenant_id, branch_id, token_id, counter_id, actor_user_id, event_type, from_status, to_status, metadata_json, created_at) VALUES
(1, 1, 1, 1, NULL, 2, 'ISSUED', NULL, 'READY', '{"source":"WALK_IN"}', DATE_SUB(NOW(), INTERVAL 25 MINUTE)),
(2, 1, 1, 1, 1, 2, 'CALLED', 'READY', 'CALLED', '{"counter":"C-01"}', DATE_SUB(NOW(), INTERVAL 6 MINUTE)),
(3, 1, 1, 1, 1, 2, 'SERVING_STARTED', 'CALLED', 'IN_SERVICE', '{"counter":"C-01"}', DATE_SUB(NOW(), INTERVAL 5 MINUTE)),
(4, 1, 1, 2, NULL, 2, 'ISSUED', NULL, 'READY', '{"priority":"SENIOR_CITIZEN"}', DATE_SUB(NOW(), INTERVAL 18 MINUTE)),
(5, 1, 1, 3, NULL, NULL, 'ISSUED', NULL, 'BOOKED', '{"source":"ONLINE"}', DATE_SUB(NOW(), INTERVAL 15 MINUTE)),
(6, 1, 1, 4, NULL, 2, 'DOCS_HELD', NULL, 'HOLD_DOCS', '{"missing":"Doctor Lab Requisition"}', DATE_SUB(NOW(), INTERVAL 12 MINUTE)),
(7, 1, 1, 5, 1, 2, 'NO_SHOW_GRACE', 'CALLED', 'NO_SHOW_GRACE', '{"graceSeconds":90}', DATE_SUB(NOW(), INTERVAL 1 MINUTE)),
(8, 1, 1, 7, 4, 2, 'COMPLETED', 'IN_SERVICE', 'COMPLETED', '{"durationMins":6}', DATE_SUB(NOW(), INTERVAL 28 MINUTE));

-- 13. Wait Predictions (EMA Window Estimates)
INSERT INTO wait_predictions (id, tenant_id, branch_id, token_id, service_id, predicted_wait_minutes, window_start_minutes, window_end_minutes, confidence_pct, ema_service_minutes) VALUES
(1, 1, 1, 2, 1, 8, 6, 11, 88.50, 9.80),
(2, 1, 1, 3, 1, 18, 14, 23, 82.00, 9.80),
(3, 1, 1, 4, 2, 12, 9, 16, 84.00, 11.50);

-- 14. Notifications (Includes unacknowledged notification id=1 for Dev 4 /ack test)
INSERT INTO notifications (id, tenant_id, branch_id, token_id, customer_id, type, title, message, delivery_channel, is_delivered, is_acknowledged, acknowledged_at) VALUES
(1, 1, 1, 2, 2, 'LEAVE_NOW', 'Prepare for Counter C-01', 'Token GEN-002 is next in line (~8 mins wait). Please stay near OPD Desk 1.', 'IN_APP', 1, 0, NULL),
(2, 1, 1, 1, 1, 'TOKEN_CALLED', 'You are being called!', 'Token GEN-001 please proceed to Counter C-01.', 'WEB_PUSH', 1, 1, DATE_SUB(NOW(), INTERVAL 5 MINUTE)),
(3, 1, 1, 5, 5, 'RECOVERY_ALERT', 'Missed Call — Grace Active', 'Token GEN-005 was called. Tap Recover within grace window to rejoin at Pos + 2.', 'IN_APP', 1, 0, NULL);

-- 15. Feedback (Seeded on Token 8; Token 7 left open for POST /feedback test)
INSERT INTO feedback (id, tenant_id, branch_id, token_id, service_id, counter_id, customer_id, rating, wait_satisfaction, comment) VALUES
(1, 1, 1, 8, 1, 1, 5, 5, 4, 'Smooth check-in and helpful counter staff.');

-- 16. Analytics Rollups (Hourly & Daily BI Seed for Dev 4 Dashboard & AI Insights)
INSERT INTO analytics (id, tenant_id, branch_id, service_id, bucket_date, bucket_hour, granularity, tokens_issued, tokens_completed, tokens_no_show, tokens_abandoned, avg_wait_minutes, avg_service_minutes, queue_health_score, jains_fairness_score, counter_utilization_pct) VALUES
(1, 1, 1, 1, CURDATE(), 9, 'HOURLY', 18, 16, 1, 1, 11.40, 9.60, 91.50, 0.9640, 82.00),
(2, 1, 1, 1, CURDATE(), 10, 'HOURLY', 24, 21, 2, 1, 14.20, 10.10, 86.00, 0.9480, 90.50),
(3, 1, 1, 2, CURDATE(), 10, 'HOURLY', 14, 12, 1, 1, 13.00, 11.80, 88.20, 0.9550, 78.00),
(4, 1, 1, NULL, DATE_SUB(CURDATE(), INTERVAL 1 DAY), NULL, 'DAILY', 112, 101, 6, 5, 12.80, 10.20, 89.40, 0.9580, 84.50),
(5, 1, 1, NULL, DATE_SUB(CURDATE(), INTERVAL 2 DAY), NULL, 'DAILY', 98, 90, 4, 4, 10.50, 9.70, 93.10, 0.9710, 79.00);
