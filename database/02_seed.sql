-- Dữ liệu mẫu khởi tạo hệ thống

INSERT INTO role (name) VALUES ('ADMIN'), ('OPERATOR'), ('VIEWER') ON CONFLICT DO NOTHING;

INSERT INTO room_zone (room_id, name, description) VALUES
('ZONE-A1', 'Phòng Kỹ thuật & Máy chủ Tầng 1', 'Khu vực giám sát cháy nổ trọng điểm')
ON CONFLICT DO NOTHING;

-- Mật khẩu mẫu đã băm BCrypt cho '123456'
INSERT INTO users (username, password_hash, role_id, account_status) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, 'ACTIVE'),
('operator', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, 'ACTIVE'),
('viewer', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, 'ACTIVE')
ON CONFLICT DO NOTHING;

INSERT INTO device (device_id, name, type, status, mode, room_id, fw_version, last_seen_at) VALUES
('fire-node-env-01', 'Node A - Cảm biến Môi trường PCCC', 'SENSOR_NODE', 'ACTIVE', 'AUTO', 'ZONE-A1', '1.0.0', NOW()),
('fire-node-ctrl-01', 'Node B - Điều khiển Còi & Cửa Thoát Hiểm', 'ACTUATOR_NODE', 'ACTIVE', 'AUTO', 'ZONE-A1', '1.0.0', NOW())
ON CONFLICT DO NOTHING;

INSERT INTO rule (name, type, params, action, enabled) VALUES
('Cảnh báo cháy khẩn cấp Nhiệt + Khói', 'FIRE_ALARM_CRITICAL', '{"tempThreshold": 50.0, "smokeThreshold": 910}', '{"alarm": "ON", "door": "OPEN"}', TRUE),
('Cảnh báo rò rỉ khí Gas MQ-5', 'GAS_LEAK', '{"gasThreshold": 1400}', '{"alarm": "ON"}', TRUE);
