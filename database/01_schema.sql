-- Schema CSDL PostgreSQL cho Hệ thống Phát hiện & Cảnh báo Cháy Thông minh IoT

CREATE TABLE IF NOT EXISTS room_zone (
    room_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS role (
    role_id SERIAL PRIMARY KEY,
    name VARCHAR(30) UNIQUE NOT NULL -- ADMIN, OPERATOR, VIEWER
);

CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role_id INT REFERENCES role(role_id),
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS device (
    device_id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL,   -- SENSOR_NODE, ACTUATOR_NODE
    status VARCHAR(30) NOT NULL, -- REGISTERED, PROVISIONED, ACTIVE, OFFLINE, FAULT, LOCKED, DECOMMISSIONED
    mode VARCHAR(20) NOT NULL DEFAULT 'AUTO',
    room_id VARCHAR(50) REFERENCES room_zone(room_id),
    fw_version VARCHAR(30) DEFAULT '1.0.0',
    last_seen_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS rule (
    rule_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    params JSONB NOT NULL,
    action JSONB NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS telemetry (
    telemetry_id BIGSERIAL PRIMARY KEY,
    device_id VARCHAR(64) REFERENCES device(device_id),
    received_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    temperature DOUBLE PRECISION,
    smoke_level INT,
    gas_level INT,
    quality VARCHAR(20) NOT NULL DEFAULT 'VALID',
    rssi INT
);
CREATE INDEX idx_telemetry_device_time ON telemetry(device_id, received_at DESC);

CREATE TABLE IF NOT EXISTS power_reading (
    reading_id BIGSERIAL PRIMARY KEY,
    device_id VARCHAR(64) REFERENCES device(device_id),
    received_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    bus_voltage_v DOUBLE PRECISION,
    battery_current_ma DOUBLE PRECISION,
    power_w DOUBLE PRECISION,
    quality VARCHAR(20) NOT NULL DEFAULT 'VALID'
);

CREATE TABLE IF NOT EXISTS command (
    command_id VARCHAR(64) PRIMARY KEY,
    device_id VARCHAR(64) REFERENCES device(device_id),
    target VARCHAR(50) NOT NULL, -- RELAY_ALARM, SERVO_DOOR, SERVO_AUTO, SYSTEM_MODE
    action VARCHAR(30) NOT NULL, -- ON, OFF, OPEN, CLOSE, AUTO, MANUAL
    status VARCHAR(20) NOT NULL, -- PENDING, SUCCESS, FAILED, TIMEOUT
    issued_by VARCHAR(50),
    issued_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    ack_at TIMESTAMP WITH TIME ZONE,
    latency_ms INT,
    idempotency_key VARCHAR(100) UNIQUE
);

CREATE TABLE IF NOT EXISTS alert (
    alert_id BIGSERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    device_id VARCHAR(64) REFERENCES device(device_id),
    room_id VARCHAR(50) REFERENCES room_zone(room_id),
    rule_id INT REFERENCES rule(rule_id),
    value DOUBLE PRECISION,
    threshold DOUBLE PRECISION,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    acknowledged_by VARCHAR(50),
    acknowledged_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS audit_log (
    log_id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50),
    action VARCHAR(100) NOT NULL,
    target VARCHAR(100),
    result VARCHAR(20) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
