#include "actuators.h"
#include "config.h"
#include <ESP32Servo.h>
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>

static Servo doorServo;
static Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, -1);

static bool alarmState     = false;
static bool doorOpenState  = false;
static bool autoSweepServo = false;
static bool autoMode       = true; // Mac dinh che do AUTO (Edge Fail-safe hoat dong)

static unsigned long lastSweepTime = 0;
static bool sweepToggle = false;

void actuators_init() {
  pinMode(RELAY1_ALARM, OUTPUT);
  pinMode(BUZZER_PIN, OUTPUT);

  // Trang thai an toan mac dinh khi khoi dong: Tat coi, dong cua thoat hiem
  digitalWrite(RELAY1_ALARM, LOW);
  digitalWrite(BUZZER_PIN, LOW);

  doorServo.attach(SERVO_PIN);
  doorServo.write(0);

  if (display.begin(SSD1306_SWITCHCAPVCC, OLED_ADDR)) {
    display.clearDisplay();
    display.setTextColor(WHITE);
    display.setTextSize(1);
    display.setCursor(0, 10);
    display.println("HE THONG BAO CHAY");
    display.println("Dang khoi dong...");
    display.display();
  }
}

void actuators_setAlarm(bool on) {
  alarmState = on;
  if (on) {
    digitalWrite(RELAY1_ALARM, HIGH);
    tone(BUZZER_PIN, 2500);
  } else {
    digitalWrite(RELAY1_ALARM, LOW);
    noTone(BUZZER_PIN);
    digitalWrite(BUZZER_PIN, LOW);
  }
}

void actuators_setDoor(bool open) {
  autoSweepServo = false;
  doorOpenState = open;
  doorServo.write(open ? 90 : 0);
}

void actuators_setAutoSweep(bool enable) {
  autoSweepServo = enable;
  if (!enable) {
    doorOpenState = false;
    doorServo.write(0);
  }
}

void actuators_setAutoMode(bool isAuto) {
  autoMode = isAuto;
}

bool actuators_isAlarmOn()   { return alarmState; }
bool actuators_isDoorOpen()  { return doorOpenState; }
bool actuators_isAutoMode()  { return autoMode; }

void actuators_evaluateFailsafe(const SensorData& data, float tempThresh, int smokeThresh, int gasThresh) {
  if (!autoMode) return;

  bool isDanger = (data.smokeLevel > smokeThresh) ||
                  (data.isValid && data.temperature > tempThresh) ||
                  (data.gasLevel > gasThresh);

  if (isDanger) {
    actuators_setAlarm(true);
    actuators_setDoor(true);
  } else if (!autoSweepServo) {
    actuators_setAlarm(false);
    actuators_setDoor(false);
  }
}

void actuators_update() {
  if (autoSweepServo) {
    unsigned long now = millis();
    if (now - lastSweepTime >= 600) {
      lastSweepTime = now;
      sweepToggle = !sweepToggle;
      doorOpenState = sweepToggle;
      doorServo.write(sweepToggle ? 90 : 0);
    }
  }
}

void display_update(const SensorData& data) {
  display.clearDisplay();
  display.setCursor(0, 0);
  display.println("=== HE THONG PCCC ===");
  display.print("Nhiet do : "); display.print(data.temperature, 1); display.println(" C");
  display.print("Khoi MQ2 : "); display.println(data.smokeLevel);
  display.print("Khi Gas  : "); display.println(data.gasLevel);
  display.print("Dien ap  : "); display.print(data.busVoltageV, 1); display.println(" V");
  display.print("Che do   : "); display.println(autoMode ? "AUTO" : "MANUAL");
  display.display();
}
