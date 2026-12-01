## Bảng kết nối chân ESP32

| Linh kiện                   | Chân trên Module | Chân trên ESP32       | Ghi chú kỹ thuật                        |
| :-------------------------- | :--------------- | :-------------------- | :-------------------------------------- |
| **DHT11 / DHT22**           | `DATA`           | `GPIO 14`             | Cấp nguồn `3.3V` và `GND`               |
| **Cảm biến khói MQ-2**      | `AOUT`           | `GPIO 34` (ADC1_CH6)  | Cấp nguồn `5V` (VIN) và `GND`           |
| **Cảm biến Gas MQ-5**       | `AOUT`           | `GPIO 35` (ADC1_CH7)  | Cấp nguồn `5V` (VIN) và `GND`           |
| **Đo điện áp Pin dự phòng** | `V_SENSE`        | `GPIO 32` (ADC1_CH4)  | Qua cầu phân áp quy đổi thang 0–12.6V   |
| **Relay 1 (Còi báo động)**  | `IN`             | `GPIO 26`             | Kích mức cao (`HIGH` = Bật còi)         |
| **Còi Buzzer**              | `I/O (+)`        | `GPIO 25`             | Phát xung PWM 2500Hz                    |
| **Động cơ Servo SG90**      | `Signal (Cam)`   | `GPIO 4`              | Cấp nguồn riêng `5V` tránh sụt áp ESP32 |
| **Màn hình OLED SSD1306**   | `SDA` / `SCL`    | `GPIO 21` / `GPIO 22` | Chuẩn giao tiếp I2C, địa chỉ `0x3C`     |
