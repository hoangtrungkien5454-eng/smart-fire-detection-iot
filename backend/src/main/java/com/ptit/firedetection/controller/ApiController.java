package com.ptit.firedetection.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ptit.firedetection.entity.*;
import com.ptit.firedetection.mqtt.MqttService;
import com.ptit.firedetection.repository.*;
import com.ptit.firedetection.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final DeviceRepository deviceRepo;
    private final TelemetryRepository telemetryRepo;
    private final CommandRepository commandRepo;
    private final AlertRepository alertRepo;
    private final AuditLogRepository auditRepo;
    private final MqttService mqttService;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Set<String> ALLOWED_TARGETS = Set.of("RELAY_ALARM", "SERVO_DOOR", "SERVO_AUTO", "SYSTEM_MODE");

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");
        Map<String, String> demoRoles = Map.of(
                "admin", "ADMIN",
                "operator", "OPERATOR",
                "viewer", "VIEWER"
        );
        if (demoRoles.containsKey(username) && "123456".equals(password)) {
            String role = demoRoles.get(username);
            String token = jwtUtil.generateToken(username, role);
            return ResponseEntity.ok(Map.of("token", token, "username", username, "role", role));
        }
        return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
    }

    @GetMapping("/devices")
    public List<Device> getDevices() {
        return deviceRepo.findAll();
    }

    @PostMapping("/devices")
    public Device registerDevice(@RequestBody Device device, Authentication auth) {
        device.setStatus("ACTIVE");
        device.setMode("AUTO");
        device.setLastSeenAt(Instant.now());
        Device saved = deviceRepo.save(device);
        logAudit(auth.getName(), "REGISTER_DEVICE", device.getDeviceId(), "SUCCESS");
        return saved;
    }

    @PostMapping("/devices/{id}/lock")
    public ResponseEntity<?> lockDevice(@PathVariable String id, Authentication auth) {
        return deviceRepo.findById(id).map(d -> {
            d.setStatus("LOCKED");
            deviceRepo.save(d);
            logAudit(auth.getName(), "LOCK_DEVICE", id, "SUCCESS");
            return ResponseEntity.ok(d);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/devices/{id}/telemetry")
    public List<Telemetry> getTelemetry(@PathVariable String id) {
        return telemetryRepo.findTop50ByDeviceIdOrderByReceivedAtDesc(id);
    }

    @PostMapping("/devices/{id}/commands")
    public ResponseEntity<?> sendCommand(@PathVariable String id, @RequestBody Map<String, String> req, Authentication auth) {
        String target = req.getOrDefault("target", "");
        String action = req.getOrDefault("action", "");
        String idempotencyKey = req.getOrDefault("idempotencyKey", UUID.randomUUID().toString());

        if (!ALLOWED_TARGETS.contains(target)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Unsupported actuator target"));
        }

        var existing = commandRepo.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return ResponseEntity.ok(existing.get());
        }

        return deviceRepo.findById(id).map(device -> {
            if (!"ACTIVE".equals(device.getStatus())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Device is not ACTIVE"));
            }
            String cmdId = "cmd-" + UUID.randomUUID().toString().substring(0, 8);
            CommandLog cmd = new CommandLog();
            cmd.setCommandId(cmdId);
            cmd.setDeviceId(id);
            cmd.setTarget(target);
            cmd.setAction(action);
            cmd.setStatus("PENDING");
            cmd.setIssuedBy(auth.getName());
            cmd.setIssuedAt(Instant.now());
            cmd.setIdempotencyKey(idempotencyKey);
            commandRepo.save(cmd);

            try {
                String payload = objectMapper.writeValueAsString(Map.of(
                        "commandId", cmdId,
                        "target", target,
                        "action", action
                ));
                mqttService.publishCommand(id, payload);
                logAudit(auth.getName(), target + ":" + action, id, "SUCCESS");
                return ResponseEntity.ok(cmd);
            } catch (Exception e) {
                cmd.setStatus("FAILED");
                commandRepo.save(cmd);
                logAudit(auth.getName(), target + ":" + action, id, "FAILED");
                return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/alerts")
    public List<Alert> getAlerts() {
        return alertRepo.findTop50ByOrderByCreatedAtDesc();
    }

    @PatchMapping("/alerts/{id}/acknowledge")
    public ResponseEntity<?> acknowledgeAlert(@PathVariable Long id, Authentication auth) {
        return alertRepo.findById(id).map(a -> {
            a.setStatus("ACKNOWLEDGED");
            a.setAcknowledgedBy(auth.getName());
            a.setAcknowledgedAt(Instant.now());
            alertRepo.save(a);
            logAudit(auth.getName(), "ACK_ALERT", String.valueOf(id), "SUCCESS");
            return ResponseEntity.ok(a);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> getAuditLogs() {
        return auditRepo.findTop100ByOrderByTimestampDesc();
    }

    private void logAudit(String user, String action, String target, String result) {
        AuditLog log = new AuditLog();
        log.setUsername(user);
        log.setAction(action);
        log.setTarget(target);
        log.setResult(result);
        log.setTimestamp(Instant.now());
        auditRepo.save(log);
    }
}
