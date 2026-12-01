package com.ptit.firedetection.repository;

import com.ptit.firedetection.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, String> {
    List<Device> findByStatus(String status);
}
