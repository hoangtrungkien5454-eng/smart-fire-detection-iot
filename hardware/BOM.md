# Danh sách Linh kiện Phần cứng (Bill of Materials)

| STT | Tên linh kiện                         | Thông số kỹ thuật                              | Số lượng | Vai trò trong hệ thống                                 |
| :-: | :------------------------------------ | :--------------------------------------------- | :------: | :----------------------------------------------------- | --: |
|  1  | Vi điều khiển ESP32 DevKit V1         | Wi-Fi 2.4GHz, Dual-core 240MHz, ADC 12-bit     |   1–2    | Xử lý biên (Edge), đọc cảm biến & điều khiển chấp hành |     |
|  2  | Cảm biến nhiệt độ/độ ẩm DHT11/DHT22   | Giao tiếp 1-Wire, nguồn 3.3V–5V                |    1     | Đo nhiệt độ môi trường phát hiện gia tăng nhiệt        |     |
|  3  | Cảm biến khói MQ-2                    | Đầu ra Analog (ADC) + Digital, nguồn 5V        |    1     | Phát hiện khói và hơi khí dễ cháy                      |     |
|  4  | Cảm biến khí Gas MQ-5                 | Đầu ra Analog (ADC), nhạy với LPG/khí tự nhiên |    1     | Cảnh báo rò rỉ khí gas                                 |     |
|  5  | Module Relay 1 kênh 5V (Opto cách ly) | Kích mức cao (HIGH), tiếp điểm 10A             |    1     | Đóng/ngắt nguồn còi báo động công suất lớn             |     |
|  6  | Còi báo động Buzzer chủ động/thụ động | Tần số 2500Hz, nguồn 3.3V–5V                   |    1     | Phát âm thanh cảnh báo cháy tại chỗ                    |     |
|  7  | Động cơ Servo SG90                    | Góc quay 0°–180°, điện áp 5V                   |    1     | Đóng (0°) / Mở (90°) cửa thoát hiểm PCCC               |     |
|  8  | Màn hình OLED 0.96 inch SSD1306       | Giao tiếp I2C (0x3C), độ phân giải 128x64      |    1     | Hiển thị thông số nhiệt, khói, gas, điện áp tại chỗ    |     |
|  9  | Cầu phân áp / Cảm biến nguồn INA219   | Đo điện áp pin dự phòng 12.6V                  |    1     | Giám sát nguồn điện dự phòng PCCC                      |     |
| 10  | Breadboard, dây cắm Dupont & nguồn DC | Nguồn cách ly 5V/2A & pin dự phòng             |   1 bộ   | Lắp ráp nguyên mẫu an toàn điện                        |     |
