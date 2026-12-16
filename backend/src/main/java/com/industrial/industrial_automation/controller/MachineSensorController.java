
package com.industrial.industrial_automation.controller;

import com.industrial.industrial_automation.entity.MachineSensor;
import com.industrial.industrial_automation.service.MachineSensorService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/machines/{machineId}/sensors")
@CrossOrigin(origins = "http://localhost:5173")
public class MachineSensorController {

    private final MachineSensorService sensorService;

    public MachineSensorController(MachineSensorService sensorService) {
        this.sensorService = sensorService;
    }

    // Register a sensor for a machine
    @PostMapping
    public ResponseEntity<?> registerSensor(
            @PathVariable Long machineId,
            @RequestBody MachineSensor sensor) {

        try {
            MachineSensor savedSensor =
                    sensorService.registerSensor(machineId, sensor);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedSensor);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Get all sensors of a machine
    @GetMapping
    public ResponseEntity<?> getSensors(
            @PathVariable Long machineId) {

        try {
            List<MachineSensor> sensors =
                    sensorService.getSensorsByMachine(machineId);

            return ResponseEntity.ok(sensors);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Get enabled sensors of a machine
    @GetMapping("/enabled")
    public ResponseEntity<?> getEnabledSensors(
            @PathVariable Long machineId) {

        try {
            List<MachineSensor> sensors =
                    sensorService.getEnabledSensors(machineId);

            return ResponseEntity.ok(sensors);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}

