#include <Arduino.h>
#include "config.h"
#include "sensors.h"
#include "actuators.h"
#include "mqtt_handler.h"

unsigned long lastTelemetryTime = 0;
unsigned long lastHeartbeatTime = 0;

void setup() {
  Serial.begin(115200);

  actuators_init();
  sensors_init();
  mqtt_init();
}

void loop() {
  mqtt_loop();
  actuators_update();

  unsigned long now = millis();

  if (now - lastTelemetryTime >= mqtt_getTelemetryInterval()) {
    lastTelemetryTime = now;

    SensorData data = sensors_read();

    display_update(data);
    actuators_evaluateFailsafe(
      data,
      mqtt_getTempThreshold(),
      mqtt_getSmokeThreshold(),
      mqtt_getGasThreshold()
    );

    mqtt_publishTelemetry(data);
    mqtt_publishPower(data);
  }

  if (now - lastHeartbeatTime >= HEARTBEAT_INTERVAL) {
    lastHeartbeatTime = now;
    mqtt_publishHeartbeat();
  }
}
