#include "sensors.h"
#include "config.h"
#include <DHT.h>

static DHT dht(DHTPIN, DHTTYPE);

void sensors_init() {
  dht.begin();
}

SensorData sensors_read() {
  SensorData data;
  data.isValid = true;

  float temp = dht.readTemperature();
  if (isnan(temp) || temp < -20.0f || temp > 120.0f) {
    data.temperature = 0.0f;
    data.isValid = false; // Danh dau INVALID de Backend phat hien loi cam bien (SENSOR_FAULT)
  } else {
    data.temperature = temp;
  }

  data.smokeLevel = analogRead(MQ2_PIN);
  data.gasLevel   = analogRead(MQ5_PIN);

  int rawBat = analogRead(BATTERY_PIN);
  data.busVoltageV = (rawBat / 4095.0f) * 12.6f;

  return data;
}
