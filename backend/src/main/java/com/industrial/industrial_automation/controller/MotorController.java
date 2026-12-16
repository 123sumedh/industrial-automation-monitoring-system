
package com.industrial.industrial_automation.controller;

import com.industrial.industrial_automation.opcua.OpcUaClientManager;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/motor")
public class MotorController {

    private final OpcUaClientManager opcUaClientManager;

    public MotorController(OpcUaClientManager opcUaClientManager) {
        this.opcUaClientManager = opcUaClientManager;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startMotor() {
        try {
            opcUaClientManager.startMotor();

            return ResponseEntity.ok(
                    Map.of("message", "Motor start command sent successfully")
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    Map.of("error", e.getMessage())
            );
        }
    }

    @PostMapping("/stop")
    public ResponseEntity<Map<String, String>> stopMotor() {
        try {
            opcUaClientManager.stopMotor();

            return ResponseEntity.ok(
                    Map.of("message", "Motor stop command sent successfully")
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    Map.of("error", e.getMessage())
            );
        }
    }

    @PutMapping("/speed")
    public ResponseEntity<Map<String, String>> setMotorSpeed(
            @RequestParam int value
    ) {
        try {
            opcUaClientManager.setMotorSpeed(value);

            return ResponseEntity.ok(
                    Map.of("message", "Motor speed updated to " + value + " RPM")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    Map.of("error", e.getMessage())
            );
        }
    }
}
