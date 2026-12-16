
package com.industrial.industrial_automation.controller;

import com.industrial.industrial_automation.entity.Alarm;
import com.industrial.industrial_automation.service.AlarmService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alarms")
public class AlarmController {

    private final AlarmService alarmService;

    public AlarmController(AlarmService alarmService) {
        this.alarmService = alarmService;
    }

    // Get all alarms: active and cleared
    @GetMapping
    public ResponseEntity<List<Alarm>> getAllAlarms() {
        return ResponseEntity.ok(alarmService.getAllAlarms());
    }

    // Get only active alarms
    @GetMapping("/active")
    public ResponseEntity<List<Alarm>> getActiveAlarms() {
        return ResponseEntity.ok(alarmService.getActiveAlarms());
    }
}
