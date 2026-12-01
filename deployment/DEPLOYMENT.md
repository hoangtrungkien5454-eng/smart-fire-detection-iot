# Hướng dẫn Triển khai Hệ thống

1. Tạo tệp mật khẩu cho Mosquitto trước khi khởi chạy Docker Compose:
   ```bash
   docker run --rm -v $(pwd)/mosquitto/config:/mosquitto/config eclipse-mosquitto:2.0      mosquitto_passwd -b -c /mosquitto/config/passwd backend_service change_me_mqtt_backend_password

   docker run --rm -v $(pwd)/mosquitto/config:/mosquitto/config eclipse-mosquitto:2.0      mosquitto_passwd -b /mosquitto/config/passwd fire_node_01 your_mqtt_password
   ```
2. Khởi động toàn bộ cụm dịch vụ:
   ```bash
   docker compose --env-file ../.env up -d --build
   ```
