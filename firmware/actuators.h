#ifndef ACTUATORS_H
#define ACTUATORS_H

#include <Arduino.h>
#include "sensors.h"

void actuators_init();
void actuators_setAlarm(bool on);
void actuators_setDoor(bool open);
void actuators_setAutoSweep(bool enable);
void actuators_setAutoMode(bool isAuto);

bool actuators_isAlarmOn();
bool actuators_isDoorOpen();
bool actuators_isAutoMode();

void actuators_evaluateFailsafe(const SensorData& data, float tempThresh, int smokeThresh, int gasThresh);
void actuators_update();
void display_update(const SensorData& data);

#endif
