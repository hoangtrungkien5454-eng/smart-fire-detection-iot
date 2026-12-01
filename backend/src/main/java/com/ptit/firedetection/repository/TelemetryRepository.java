package com.ptit.firedetection.repository;

import com.ptit.firedetection.entity.Telemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface TelemetryRepository extends JpaRepository<Telemetry, Long> {
    List<Telemetry> findTop50ByDeviceIdOrderByReceivedAtDesc(String deviceId);
    List<Telemetry> findByDeviceIdAndReceivedAtBetweenOrderByReceivedAtAsc(String deviceId, Instant from, Instant to);
}
