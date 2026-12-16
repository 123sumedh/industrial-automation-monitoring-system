
package com.industrial.industrial_automation.repository;

import com.industrial.industrial_automation.entity.MachineSensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MachineSensorRepository
        extends JpaRepository<MachineSensor, Long> {

    // Retrieve all sensors belonging to a machine
    List<MachineSensor> findByMachineId(Long machineId);

    // Retrieve enabled sensors belonging to a machine
    List<MachineSensor> findByMachineIdAndEnabledTrue(Long machineId);

    // Check whether a sensor already exists for a machine
    boolean existsByMachineIdAndSensorName(
            Long machineId,
            String sensorName
    );
}
