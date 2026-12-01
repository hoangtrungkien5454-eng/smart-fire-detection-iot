# Hệ thống Phát hiện, Cảnh báo Cháy nổ và Điều khiển Ứng phó PCCC Thông minh (IoT)

Đồ án kết thúc học phần **IoT và ứng dụng** — Học viện Công nghệ Bưu chính Viễn thông (PTIT).

## 1. Thành viên nhóm
* **Hoàng Trung Kiên**  — Kiến trúc hệ thống, Backend Spring Boot, MQTT Broker, Bảo mật & Triển khai Docker.
* **Nguyễn Đức Công** — Thiết kế phần cứng ESP32 (Node A & Node B), Firmware C++, Xử lý biên (Edge Fail-safe) & Frontend Web Dashboard.

## 2. Kiến trúc tổng thể
Hệ thống được thiết kế theo mô hình IoT phân lớp gồm:
1. **Lớp thiết bị biên (`firmware/`):**
   * **Node A (`fire-node-env-01`):** ESP32 thu thập nhiệt độ (DHT11/DHT22), nồng độ khói (MQ-2), khí gas (MQ-5) và hiển thị tại chỗ qua OLED SSD1306.
   * **Node B (`fire-node-ctrl-01`):** ESP32 giám sát điện áp nguồn dự phòng và điều khiển **Còi báo động (Relay 1 & Buzzer)** cùng **Động cơ Servo SG90 mở cửa thoát hiểm PCCC**. Tích hợp cơ chế tự động kích hoạt tại biên (Edge Fail-safe) ngay cả khi mất kết nối mạng.
2. **Lớp truyền thông (`deployment/mosquitto/`):** Eclipse Mosquitto MQTT Broker hỗ trợ xác thực, phân quyền ACL theo từng thiết bị, QoS 1, Heartbeat 15s và Last Will & Testament (LWT) phát hiện ngoại tuyến sau 45s.
3. **Lớp Backend (`backend/`):** Java Spring Boot + Spring Security (JWT, BCrypt, RBAC 3 vai trò `Admin`, `Operator`, `Viewer`), Rule Engine sinh cảnh báo tự động, quản lý vòng đời thiết bị, chống lặp lệnh (`idempotencyKey`) và Audit Log.
4. **Lớp cơ sở dữ liệu (`database/`):** PostgreSQL lưu trữ 10 thực thể chuẩn hóa (Zone, Role, User, Device, Rule, Telemetry, PowerReading, Command, Alert, AuditLog).
5. **Lớp giao diện (`frontend/`):** Web Dashboard trực quan hóa dữ liệu thời gian thực, điều khiển từ xa có xác nhận `ACK`, xử lý cảnh báo và quản trị người dùng/thiết bị.

## 3. Cấu trúc thư mục Repository
```text
├── README.md           # Giới thiệu, kiến trúc, hướng dẫn cài đặt và chạy
├── .env.example        # Danh sách biến môi trường mẫu (không chứa bí mật thật)
├── firmware/           # Mã nguồn C++/Arduino cho ESP32 (tách module)
├── backend/            # Mã nguồn Spring Boot API, MQTT Client, Rule Engine
├── frontend/           # Giao diện Web Dashboard (HTML/CSS/JS + Nginx)
├── database/           # Schema PostgreSQL và dữ liệu khởi tạo mẫu
├── deployment/         # Docker Compose, cấu hình Mosquitto Broker & ACL
├── hardware/           # Sơ đồ nối dây, danh sách linh kiện (BOM) và sơ đồ khối
├── tests/              # Kịch bản kiểm thử chức năng, phi chức năng và bảo mật
└── docs/               # Báo cáo đồ án chi tiết và đặc tả giao thức/API
```

## 4. Hướng dẫn cài đặt và chạy nhanh

### Bước 1: Cấu hình biến môi trường
```bash
cp .env.example .env
# Chỉnh sửa các mật khẩu trong tệp .env trước khi chạy
```

### Bước 2: Khởi chạy Backend, Database, MQTT Broker và Frontend bằng Docker Compose
```bash
cd deployment
docker compose --env-file ../.env up -d --build
```
* **Web Dashboard:** `http://localhost:3000`
* **Backend REST API:** `http://localhost:8080`
* **MQTT Broker:** `localhost:1883`

### Bước 3: Nạp Firmware cho ESP32
1. Mở thư mục `firmware/` bằng Arduino IDE hoặc PlatformIO.
2. Sao chép `firmware/secrets.example.h` thành `firmware/secrets.h` và điền thông tin Wi-Fi, IP máy chủ MQTT.
3. Biên dịch và nạp mã nguồn `firmware/main.cpp` lên bo mạch ESP32.
