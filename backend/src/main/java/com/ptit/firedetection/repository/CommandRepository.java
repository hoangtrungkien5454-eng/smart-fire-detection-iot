package com.ptit.firedetection.repository;

import com.ptit.firedetection.entity.CommandLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CommandRepository extends JpaRepository<CommandLog, String> {
    Optional<CommandLog> findByIdempotencyKey(String idempotencyKey);
}
