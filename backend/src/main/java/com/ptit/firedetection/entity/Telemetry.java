package com.ptit.firedetection.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "telemetry")
@Data
public class Telemetry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "telemetry_id")
    private Long telemetryId;

    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    private Double temperature;

    @Column(name = "smoke_level")
    private Integer smokeLevel;

    @Column(name = "gas_level")
    private Integer gasLevel;

    private String quality; // VALID, INVALID
    private Integer rssi;
}
