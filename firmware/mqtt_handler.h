#ifndef MQTT_HANDLER_H
#define MQTT_HANDLER_H

#include <Arduino.h>
#include "sensors.h"

void mqtt_init();
void mqtt_loop();

void mqtt_publishTelemetry(const SensorData& data);
void mqtt_publishPower(const SensorData& data);
void mqtt_publishHeartbeat();

unsigned long mqtt_getTelemetryInterval();
float mqtt_getTempThreshold();
int mqtt_getSmokeThreshold();
int mqtt_getGasThreshold();

#endif
