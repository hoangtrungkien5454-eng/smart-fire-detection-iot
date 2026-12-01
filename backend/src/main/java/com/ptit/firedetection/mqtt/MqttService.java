package com.ptit.firedetection.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ptit.firedetection.entity.*;
import com.ptit.firedetection.repository.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class MqttService implements MqttCallback {

    @Value("${mqtt.broker-url}")
    private String brokerUrl;

    @Value("${mqtt.client-id}")
    private String clientId;

    @Value("${mqtt.username}")
    private String username;

    @Value("${mqtt.password}")
    private String password;

    private final DeviceRepository deviceRepo;
    private final TelemetryRepository telemetryRepo;
    private final CommandRepository commandRepo;
    private final AlertRepository alertRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MqttClient client;

    @PostConstruct
    public void connect() {
        try {
            client = new MqttClient(brokerUrl, clientId);
            MqttConnectOptions opts = new MqttConnectOptions();
            opts.setAutomaticReconnect(true);
            opts.setCleanSession(true);
            if (username != null && !username.isBlank()) {
                opts.setUserName(username);
                opts.setPassword(password.toCharArray());
            }
            client.setCallback(this);
            client.connect(opts);
            client.subscribe("fire/+/telemetry", 1);
            client.subscribe("fire/+/power", 1);
            client.subscribe("fire/+/status", 1);
            client.subscribe("fire/+/ack", 1);
            log.info("Connected to MQTT Broker at {}", brokerUrl);
        } catch (Exception e) {
            log.error("Failed to connect to MQTT Broker: {}", e.getMessage());
        }
    }

    public void publishCommand(String deviceId, String payloadJson) throws MqttException {
        String topic = "fire/" + deviceId + "/command";
        MqttMessage msg = new MqttMessage(payloadJson.getBytes(StandardCharsets.UTF_8));
        msg.setQos(1);
        client.publish(topic, msg);
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.warn("MQTT connection lost: {}", cause.getMessage());
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        try {
            String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
            JsonNode json = objectMapper.readTree(payload);
            String[] parts = topic.split("/");
            if (parts.length < 3) return;
            String deviceId = parts[1];
            String channel = parts[2];

            deviceRepo.findById(deviceId).ifPresent(device -> {
                if ("LOCKED".equals(device.getStatus()) || "DECOMMISSIONED".equals(device.getStatus())) {
                    log.warn("Ignored message from revoked/locked device: {}", deviceId);
                    return;
                }
                device.setLastSeenAt(Instant.now());

                if ("telemetry".equals(channel)) {
                    device.setStatus("ACTIVE");
                    deviceRepo.save(device);
                    handleTelemetry(device, json);
                } else if ("status".equals(channel)) {
                    String st = json.path("status").asText("ONLINE");
                    device.setStatus("OFFLINE".equals(st) ? "OFFLINE" : "ACTIVE");
                    deviceRepo.save(device);
                } else if ("ack".equals(channel)) {
                    handleAck(json);
                }
            });
        } catch (Exception e) {
            log.error("Error processing MQTT message on {}: {}", topic, e.getMessage());
        }
    }

    private void handleTelemetry(Device device, JsonNode json) {
        Telemetry t = new Telemetry();
        t.setDeviceId(device.getDeviceId());
        t.setReceivedAt(Instant.now());
        t.setTemperature(json.path("temperature").asDouble());
        t.setSmokeLevel(json.path("smokeLevel").asInt());
        t.setGasLevel(json.path("gasLevel").asInt());
        t.setQuality(json.path("quality").asText("VALID"));
        t.setRssi(json.path("rssi").asInt());
        telemetryRepo.save(t);

        if (!"VALID".equals(t.getQuality())) {
            createAlert("SENSOR_FAULT", "MEDIUM", device, t.getTemperature(), 0.0);
            return;
        }
        if (t.getTemperature() > 50.0 && t.getSmokeLevel() > 910) {
            createAlert("FIRE_ALARM_CRITICAL", "CRITICAL", device, t.getTemperature(), 50.0);
        } else if (t.getTemperature() > 50.0) {
            createAlert("TEMP_HIGH", "MEDIUM", device, t.getTemperature(), 50.0);
        }
        if (t.getGasLevel() > 1400) {
            createAlert("GAS_LEAK", "HIGH", device, t.getGasLevel().doubleValue(), 1400.0);
        }
    }

    private void handleAck(JsonNode json) {
        String cmdId = json.path("commandId").asText();
        commandRepo.findById(cmdId).ifPresent(cmd -> {
            cmd.setStatus(json.path("status").asText("SUCCESS"));
            cmd.setLatencyMs(json.path("latencyMs").asInt(0));
            cmd.setAckAt(Instant.now());
            commandRepo.save(cmd);
        });
    }

    private void createAlert(String type, String severity, Device device, Double val, Double threshold) {
        Alert alert = new Alert();
        alert.setType(type);
        alert.setSeverity(severity);
        alert.setStatus("OPEN");
        alert.setDeviceId(device.getDeviceId());
        alert.setRoomId(device.getRoomId());
        alert.setValue(val);
        alert.setThreshold(threshold);
        alert.setCreatedAt(Instant.now());
        alertRepo.save(alert);
    }

    @Scheduled(fixedRate = 15000)
    public void checkOfflineDevices() {
        Instant now = Instant.now();
        for (Device d : deviceRepo.findByStatus("ACTIVE")) {
            if (d.getLastSeenAt() != null && Duration.between(d.getLastSeenAt(), now).getSeconds() > 45) {
                d.setStatus("OFFLINE");
                deviceRepo.save(d);
                createAlert("DEVICE_OFFLINE", "HIGH", d, 45.0, 45.0);
            }
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {}
}
