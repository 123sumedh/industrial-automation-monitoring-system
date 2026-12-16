
package com.industrial.industrial_automation.service;

import com.industrial.industrial_automation.entity.Machine;
import com.industrial.industrial_automation.repository.MachineRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MachineService {

    private final MachineRepository machineRepository;

    public MachineService(MachineRepository machineRepository) {
        this.machineRepository = machineRepository;
    }

    // Register a new machine
    public Machine registerMachine(Machine machine) {

        if (machine.getMachineCode() == null ||
                machine.getMachineCode().isBlank()) {

            throw new IllegalArgumentException(
                    "Machine code is required"
            );
        }

        if (machine.getMachineName() == null ||
                machine.getMachineName().isBlank()) {

            throw new IllegalArgumentException(
                    "Machine name is required"
            );
        }

        if (machineRepository.existsByMachineCode(
                machine.getMachineCode())) {

            throw new IllegalArgumentException(
                    "Machine code already exists"
            );
        }

        return machineRepository.save(machine);
    }

    // Retrieve all machines
    public List<Machine> getAllMachines() {
        return machineRepository.findAll();
    }

    // Retrieve machine by database ID
    public Optional<Machine> getMachineById(Long id) {
        return machineRepository.findById(id);
    }

    // Retrieve machine by machine code
    public Optional<Machine> getMachineByCode(String machineCode) {
        return machineRepository.findByMachineCode(machineCode);
    }

    // Update machine information
    public Machine updateMachine(Long id, Machine updatedMachine) {

        Machine existingMachine = machineRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Machine not found with ID: " + id
                        )
                );

        // Update machine code
        if (updatedMachine.getMachineCode() != null &&
                !updatedMachine.getMachineCode().equals(
                        existingMachine.getMachineCode())) {

            if (machineRepository.existsByMachineCode(
                    updatedMachine.getMachineCode())) {

                throw new IllegalArgumentException(
                        "Machine code already exists"
                );
            }

            existingMachine.setMachineCode(
                    updatedMachine.getMachineCode()
            );
        }

        // Update machine name
        if (updatedMachine.getMachineName() != null) {
            existingMachine.setMachineName(
                    updatedMachine.getMachineName()
            );
        }

        // Update machine type
        if (updatedMachine.getMachineType() != null) {
            existingMachine.setMachineType(
                    updatedMachine.getMachineType()
            );
        }

        // Update location
        if (updatedMachine.getLocation() != null) {
            existingMachine.setLocation(
                    updatedMachine.getLocation()
            );
        }

        // Update manufacturer
        if (updatedMachine.getManufacturer() != null) {
            existingMachine.setManufacturer(
                    updatedMachine.getManufacturer()
            );
        }

        // Update model number
        if (updatedMachine.getModelNumber() != null) {
            existingMachine.setModelNumber(
                    updatedMachine.getModelNumber()
            );
        }

        // Update description
        if (updatedMachine.getDescription() != null) {
            existingMachine.setDescription(
                    updatedMachine.getDescription()
            );
        }

        // Update operational status
        if (updatedMachine.getOperational() != null) {
            existingMachine.setOperational(
                    updatedMachine.getOperational()
            );
        }

        // Update installation date
        if (updatedMachine.getInstallationDate() != null) {
            existingMachine.setInstallationDate(
                    updatedMachine.getInstallationDate()
            );
        }

        // Update OPC UA endpoint
        if (updatedMachine.getOpcUaEndpoint() != null) {
            existingMachine.setOpcUaEndpoint(
                    updatedMachine.getOpcUaEndpoint()
            );
        }

        // Update OPC UA namespace URI
        if (updatedMachine.getOpcUaNamespaceUri() != null) {
            existingMachine.setOpcUaNamespaceUri(
                    updatedMachine.getOpcUaNamespaceUri()
            );
        }

        // Update OPC UA enabled status
        if (updatedMachine.getOpcUaEnabled() != null) {
            existingMachine.setOpcUaEnabled(
                    updatedMachine.getOpcUaEnabled()
            );
        }

        return machineRepository.save(existingMachine);
    }

    // Delete a machine
    public void deleteMachine(Long id) {

        if (!machineRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Machine not found with ID: " + id
            );
        }

        machineRepository.deleteById(id);
    }
}
