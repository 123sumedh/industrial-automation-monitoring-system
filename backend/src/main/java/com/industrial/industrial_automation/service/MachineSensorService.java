
package com.industrial.industrial_automation.service;

import com.industrial.industrial_automation.entity.Machine;
import com.industrial.industrial_automation.entity.MachineSensor;
import com.industrial.industrial_automation.repository.MachineRepository;
import com.industrial.industrial_automation.repository.MachineSensorRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MachineSensorService {

    private final MachineSensorRepository sensorRepository;
    private final MachineRepository machineRepository;

    public MachineSensorService(
            MachineSensorRepository sensorRepository,
            MachineRepository machineRepository) {

        this.sensorRepository = sensorRepository;
        this.machineRepository = machineRepository;
    }

    // Register a sensor for a machine
    public MachineSensor registerSensor(
            Long machineId,
            MachineSensor sensor) {

        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Machine not found with ID: " + machineId
                        )
                );

        if (sensor.getSensorName() == null ||
                sensor.getSensorName().isBlank()) {

            throw new IllegalArgumentException(
                    "Sensor name is required"
            );
        }

        if (sensor.getNodeId() == null ||
                sensor.getNodeId().isBlank()) {

            throw new IllegalArgumentException(
                    "OPC UA Node ID is required"
            );
        }

        if (sensorRepository.existsByMachineIdAndSensorName(
                machineId,
                sensor.getSensorName())) {

            throw new IllegalArgumentException(
                    "Sensor already exists for this machine"
            );
        }

        sensor.setMachine(machine);

        return sensorRepository.save(sensor);
    }

    // Retrieve all sensors of a machine
    public List<MachineSensor> getSensorsByMachine(Long machineId) {

        if (!machineRepository.existsById(machineId)) {
            throw new IllegalArgumentException(
                    "Machine not found with ID: " + machineId
            );
        }

        return sensorRepository.findByMachineId(machineId);
    }

    // Retrieve enabled sensors of a machine
    public List<MachineSensor> getEnabledSensors(Long machineId) {

        if (!machineRepository.existsById(machineId)) {
            throw new IllegalArgumentException(
                    "Machine not found with ID: " + machineId
            );
        }

        return sensorRepository.findByMachineIdAndEnabledTrue(machineId);
    }
}
