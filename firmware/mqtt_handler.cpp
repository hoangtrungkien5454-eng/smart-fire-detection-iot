#include "mqtt_handler.h"
#include "config.h"
#include "actuators.h"
#include <WiFi.h>
#include <PubSubClient.h>
#include <ArduinoJson.h>

static WiFiClient espClient;
static PubSubClient client(espClient);

static unsigned long telemetryInterval = DEFAULT_TELEMETRY_INTERVAL;
static float tempThreshold  = DEFAULT_TEMP_THRESHOLD;
static int smokeThreshold   = DEFAULT_SMOKE_THRESHOLD;
static int gasThreshold     = DEFAULT_GAS_THRESHOLD;

static String lastCommandId = "";

static void setup_wifi() {
  delay(10);
  Serial.print("\nDang ket noi WiFi: ");
  Serial.println(WIFI_SSID);
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.print("\nDa ket noi WiFi! IP: ");
  Serial.println(WiFi.localIP());
}

static void send_ack(const char* commandId, bool success, unsigned long startExecMs) {
  if (!commandId || strlen(commandId) == 0) return;

  StaticJsonDocument<128> ackDoc;
  ackDoc["commandId"] = commandId;
  ackDoc["status"]    = success ? "SUCCESS" : "FAILED";
  ackDoc["latencyMs"] = millis() - startExecMs;

  char ackBuffer[128];
  serializeJson(ackDoc, ackBuffer);
  client.publish(TOPIC_ACK, ackBuffer);
}

static void mqtt_callback(char* topic, byte* payload, unsigned int length) {
  unsigned long startExec = millis();
  StaticJsonDocument<256> doc;
  DeserializationError error = deserializeJson(doc, payload, length);
  if (error) return;

  if (strcmp(topic, TOPIC_CONFIG) == 0) {
    const char* commandId = doc["commandId"] | "";
    if (doc.containsKey("tempThreshold"))     tempThreshold     = doc["tempThreshold"];
    if (doc.containsKey("smokeThreshold"))    smokeThreshold    = doc["smokeThreshold"];
    if (doc.containsKey("gasThreshold"))      gasThreshold      = doc["gasThreshold"];
    if (doc.containsKey("telemetryInterval")) telemetryInterval = doc["telemetryInterval"];

    send_ack(commandId, true, startExec);
    return;
  }

  if (strcmp(topic, TOPIC_COMMAND) == 0) {
    const char* commandId = doc["commandId"] | "";
    const char* target    = doc["target"]    | "";
    const char* action    = doc["action"]    | "";

    if (strlen(commandId) > 0 && lastCommandId == String(commandId)) {
      send_ack(commandId, true, startExec);
      return;
    }

    bool execSuccess = false;

    if (strcmp(target, "RELAY_ALARM") == 0) {
      if (strcmp(action, "ON") == 0) {
        actuators_setAlarm(true);
        execSuccess = true;
      } else if (strcmp(action, "OFF") == 0) {
        actuators_setAlarm(false);
        execSuccess = true;
      }
    } else if (strcmp(target, "SERVO_DOOR") == 0) {
      if (strcmp(action, "OPEN") == 0 || strcmp(action, "ON") == 0) {
        actuators_setDoor(true);
        execSuccess = true;
      } else if (strcmp(action, "CLOSE") == 0 || strcmp(action, "OFF") == 0) {
        actuators_setDoor(false);
        execSuccess = true;
      }
    } else if (strcmp(target, "SERVO_AUTO") == 0) {
      actuators_setAutoSweep(strcmp(action, "ON") == 0);
      execSuccess = true;
    } else if (strcmp(target, "SYSTEM_MODE") == 0) {
      if (strcmp(action, "AUTO") == 0) {
        actuators_setAutoMode(true);
        execSuccess = true;
      } else if (strcmp(action, "MANUAL") == 0) {
        actuators_setAutoMode(false);
        execSuccess = true;
      }
    }

    if (execSuccess && strlen(commandId) > 0) {
      lastCommandId = String(commandId);
    }

    send_ack(commandId, execSuccess, startExec);
  }
}

static void reconnect() {
  while (!client.connected()) {
    if (WiFi.status() != WL_CONNECTED) {
      setup_wifi();
    }

    Serial.print("Dang ket noi MQTT Broker...");
    String clientId = "ESP32FireClient-" + String(random(0xffff), HEX);

    if (client.connect(clientId.c_str(), MQTT_USER, MQTT_PASS, TOPIC_STATUS, 1, true, "{\"status\":\"OFFLINE\"}")) {
      Serial.println("Thanh cong!");
      client.subscribe(TOPIC_COMMAND);
      client.subscribe(TOPIC_CONFIG);
      client.publish(TOPIC_STATUS, "{\"status\":\"ONLINE\"}", true);
    } else {
      Serial.print("Loi rc=");
      Serial.print(client.state());
      Serial.println(" thu lai sau 5 giay...");
      delay(5000);
    }
  }
}

void mqtt_init() {
  setup_wifi();
  client.setServer(MQTT_SERVER, MQTT_PORT);
  client.setCallback(mqtt_callback);
}

void mqtt_loop() {
  if (!client.connected()) {
    reconnect();
  }
  client.loop();
}

void mqtt_publishTelemetry(const SensorData& data) {
  StaticJsonDocument<256> envDoc;
  envDoc["deviceId"]    = ENV_DEVICE_ID;
  envDoc["temperature"] = data.temperature;
  envDoc["smokeLevel"]  = data.smokeLevel;
  envDoc["gasLevel"]    = data.gasLevel;
  envDoc["quality"]     = data.isValid ? "VALID" : "INVALID";
  envDoc["rssi"]        = WiFi.RSSI();

  char envBuffer[256];
  serializeJson(envDoc, envBuffer);
  client.publish(TOPIC_TELEMETRY, envBuffer, false);
}

void mqtt_publishPower(const SensorData& data) {
  StaticJsonDocument<256> pwrDoc;
  pwrDoc["deviceId"]         = CTRL_DEVICE_ID;
  pwrDoc["busVoltageV"]      = data.busVoltageV;
  pwrDoc["batteryCurrentMa"] = 350.0;
  pwrDoc["alarmPowerW"]      = actuators_isAlarmOn() ? 4.2 : 0.5;
  pwrDoc["quality"]          = "VALID";

  char pwrBuffer[256];
  serializeJson(pwrDoc, pwrBuffer);
  client.publish(TOPIC_POWER, pwrBuffer, false);
}

void mqtt_publishHeartbeat() {
  client.publish(TOPIC_STATUS, "{"status":"ONLINE"}", true);
}

unsigned long mqtt_getTelemetryInterval() { return telemetryInterval; }
float mqtt_getTempThreshold()             { return tempThreshold; }
int mqtt_getSmokeThreshold()              { return smokeThreshold; }
int mqtt_getGasThreshold()                { return gasThreshold; }
