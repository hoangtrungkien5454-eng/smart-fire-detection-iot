package com.ptit.firedetection.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "command")
@Data
public class CommandLog {
    @Id
    @Column(name = "command_id")
    private String commandId;

    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(nullable = false)
    private String target; // RELAY_ALARM, SERVO_DOOR, SERVO_AUTO, SYSTEM_MODE

    @Column(nullable = false)
    private String action; // ON, OFF, OPEN, CLOSE, AUTO, MANUAL

    @Column(nullable = false)
    private String status; // PENDING, SUCCESS, FAILED, TIMEOUT

    @Column(name = "issued_by")
    private String issuedBy;

    @Column(name = "issued_at")
    private Instant issuedAt;

    @Column(name = "ack_at")
    private Instant ackAt;

    @Column(name = "latency_ms")
    private Integer latencyMs;

    @Column(name = "idempotency_key", unique = true)
    private String idempotencyKey;
}
