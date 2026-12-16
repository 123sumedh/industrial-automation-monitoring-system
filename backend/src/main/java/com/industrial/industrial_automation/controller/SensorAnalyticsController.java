
package com.industrial.industrial_automation.controller;

import com.industrial.industrial_automation.entity.SensorReading;
import com.industrial.industrial_automation.service.SensorReadingService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class SensorAnalyticsController {

    private final SensorReadingService sensorReadingService;

    public SensorAnalyticsController(
            SensorReadingService sensorReadingService) {
        this.sensorReadingService = sensorReadingService;
    }

    // Retrieve all historical readings
    @GetMapping("/history")
    public ResponseEntity<List<SensorReading>> getAllHistory() {
        return ResponseEntity.ok(
                sensorReadingService.getAllReadings()
        );
    }

    // Retrieve readings between two dates
    @GetMapping("/history/range")
    public ResponseEntity<List<SensorReading>> getHistoryByRange(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime start,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime end

    ) {
        return ResponseEntity.ok(
                sensorReadingService.getReadingsBetween(start, end)
        );
    }
}
