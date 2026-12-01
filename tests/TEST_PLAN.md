# Kế hoạch và Kịch bản Kiểm thử Hệ thống

## 1. Kiểm thử chức năng (8 quy trình bắt buộc)
1. **TC-01 (Đăng nhập & Phân quyền):** Kiểm thử đăng nhập 3 vai trò `Admin`, `Operator`, `Viewer` nhận JWT hợp lệ.
2. **TC-02 (Đăng ký & Kích hoạt thiết bị):** Admin tạo thiết bị mới và chuyển trạng thái `ACTIVE`.
3. **TC-03 (Gửi Telemetry):** Node ESP32 gửi nhiệt độ, khói MQ-2, khí gas MQ-5 mỗi 3 giây.
4. **TC-04 (Cập nhật Dashboard):** Giao diện Web cập nhật thông số và vẽ biểu đồ thời gian thực.
5. **TC-05 (Điều khiển & Xác nhận ACK):** Operator gửi lệnh bật còi (`RELAY_ALARM: ON`) và mở cửa thoát hiểm (`SERVO_DOOR: OPEN`), nhận phản hồi `ACK` kèm `latencyMs`.
6. **TC-06 (Phát hiện thiết bị Offline):** Ngắt nguồn ESP32, hệ thống phát hiện `OFFLINE` qua LWT hoặc sau 45 giây mất heartbeat.
7. **TC-07 (Sinh & Xử lý cảnh báo):** Khi nhiệt độ > 50°C hoặc khói > 910, hệ thống sinh cảnh báo `FIRE_ALARM_CRITICAL` và cho phép Operator xác nhận (`ACKNOWLEDGED`).
8. **TC-08 (Khóa / Ngừng sử dụng thiết bị):** Admin khóa thiết bị (`LOCKED`), mọi bản tin tiếp theo từ thiết bị này đều bị từ chối.

## 2. Kiểm thử bảo mật (Tối thiểu 2 kịch bản)
* **SEC-01 (Kiểm soát truy cập trái phép):** Tài khoản `Viewer` gọi API điều khiển còi/cửa thoát hiểm bị Backend chặn với mã `403 Forbidden`.
* **SEC-02 (Từ chối thiết bị bị thu hồi & Token không hợp lệ):** API từ chối request thiếu/sai JWT (`401/403`); Backend & MQTT ACL từ chối gói tin từ thiết bị đã bị khóa.
