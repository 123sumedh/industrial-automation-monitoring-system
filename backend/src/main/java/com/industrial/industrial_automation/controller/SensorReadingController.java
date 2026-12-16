
package com.industrial.industrial_automation.controller;

import com.industrial.industrial_automation.entity.SensorReading;
import com.industrial.industrial_automation.service.SensorReadingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sensors")
public class SensorReadingController {

    private final SensorReadingService sensorReadingService;

    public SensorReadingController(
            SensorReadingService sensorReadingService
    ) {
        this.sensorReadingService = sensorReadingService;
    }

    // Get all sensor readings
    @GetMapping("/history")
    public ResponseEntity<List<SensorReading>> getAllReadings() {

        List<SensorReading> readings =
                sensorReadingService.getAllReadings();

        return ResponseEntity.ok(readings);
    }

    // Get sensor reading by ID
    @GetMapping("/{id}")
    public ResponseEntity<SensorReading> getReadingById(
            @PathVariable Long id
    ) {

        return sensorReadingService.getReadingById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
