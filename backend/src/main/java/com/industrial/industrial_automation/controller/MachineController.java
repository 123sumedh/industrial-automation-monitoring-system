
package com.industrial.industrial_automation.controller;

import com.industrial.industrial_automation.entity.Machine;
import com.industrial.industrial_automation.service.MachineService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/machines")
public class MachineController {

    private final MachineService machineService;

    public MachineController(MachineService machineService) {
        this.machineService = machineService;
    }

    // Register a new machine
    @PostMapping
    public ResponseEntity<?> registerMachine(
            @RequestBody Machine machine) {

        try {
            Machine savedMachine =
                    machineService.registerMachine(machine);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedMachine);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Get all machines
    @GetMapping
    public ResponseEntity<List<Machine>> getAllMachines() {

        return ResponseEntity.ok(
                machineService.getAllMachines()
        );
    }

    // Get machine by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getMachineById(
            @PathVariable Long id) {

        return machineService.getMachineById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    // Get machine by machine code
    @GetMapping("/code/{machineCode}")
    public ResponseEntity<?> getMachineByCode(
            @PathVariable String machineCode) {

        return machineService.getMachineByCode(machineCode)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    // Update machine
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMachine(
            @PathVariable Long id,
            @RequestBody Machine machine) {

        try {
            Machine updatedMachine =
                    machineService.updateMachine(id, machine);

            return ResponseEntity.ok(updatedMachine);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Delete machine
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMachine(
            @PathVariable Long id) {

        try {
            machineService.deleteMachine(id);

            return ResponseEntity.ok(
                    Map.of("message", "Machine deleted successfully")
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
