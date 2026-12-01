#ifndef CONFIG_H
#define CONFIG_H

#if defined(__has_include)
  #if __has_include("secrets.h")
    #include "secrets.h"
  #else
    #include "secrets.example.h"
  #endif
#else
  #include "secrets.example.h"
#endif

// ================= DINH DANH THIET BI =================
#define ENV_DEVICE_ID   "fire-node-env-01"
#define CTRL_DEVICE_ID  "fire-node-ctrl-01"

// ================= TOPIC MQTT CHUAN =================
#define TOPIC_TELEMETRY "fire/fire-node-env-01/telemetry"
#define TOPIC_POWER     "fire/fire-node-ctrl-01/power"
#define TOPIC_STATUS    "fire/fire-node-ctrl-01/status"
#define TOPIC_COMMAND   "fire/fire-node-ctrl-01/command"
#define TOPIC_ACK       "fire/fire-node-ctrl-01/ack"
#define TOPIC_CONFIG    "fire/fire-node-ctrl-01/config"

// ================= CHAN GPIO CAM BIEN =================
#define DHTPIN          14
#define DHTTYPE         DHT11
#define MQ2_PIN         34
#define MQ5_PIN         35
#define BATTERY_PIN     32

// ================= CHAN GPIO CO CAU CHAP HANH & OLED =================
#define RELAY1_ALARM    26
#define BUZZER_PIN      25
#define SERVO_PIN       4

#define SCREEN_WIDTH    128
#define SCREEN_HEIGHT   64
#define OLED_ADDR       0x3C

// ================= CHU KY & NGUONG MAC DINH =================
#define DEFAULT_TELEMETRY_INTERVAL  3000UL   // 3 giay gui du lieu 1 lan
#define HEARTBEAT_INTERVAL          15000UL  // 15 giay gui heartbeat 1 lan

#define DEFAULT_SMOKE_THRESHOLD     910
#define DEFAULT_TEMP_THRESHOLD      50.0f
#define DEFAULT_GAS_THRESHOLD       1400

#endif
