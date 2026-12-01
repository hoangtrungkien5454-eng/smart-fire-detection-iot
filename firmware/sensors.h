#ifndef SENSORS_H
#define SENSORS_H

#include <Arduino.h>

struct SensorData {
  float temperature;
  int smokeLevel;
  int gasLevel;
  float busVoltageV;
  bool isValid;
};

void sensors_init();
SensorData sensors_read();

#endif
