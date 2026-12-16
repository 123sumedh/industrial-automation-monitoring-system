
package com.industrial.industrial_automation.service;

import com.industrial.industrial_automation.entity.SensorReading;
import com.industrial.industrial_automation.repository.SensorReadingRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@Service
public class SensorReadingService {

    private final SensorReadingRepository repository;

    private final Map<String, Object> latestValues = new HashMap<>();

    public SensorReadingService(SensorReadingRepository repository) {
        this.repository = repository;
    }

    // Called whenever an OPC UA subscription receives an update
    public synchronized void updateReading(String name, Object value) {

        latestValues.put(name, value);

        // Wait until all nine variables have been received
        if (latestValues.size() < 9) {
            return;
        }

        SensorReading reading = new SensorReading();

        reading.setTemperature(
                ((Number) latestValues.get("Temperature")).doubleValue()
        );

        reading.setPressure(
                ((Number) latestValues.get("Pressure")).doubleValue()
        );

        reading.setMotorSpeed(
                ((Number) latestValues.get("MotorSpeed")).intValue()
        );

        reading.setVoltage(
                ((Number) latestValues.get("Voltage")).doubleValue()
        );

        reading.setMotorStatus(
                (Boolean) latestValues.get("MotorStatus")
        );

        reading.setEmergencyStatus(
                (Boolean) latestValues.get("EmergencyStatus")
        );

        reading.setStartCommand(
                (Boolean) latestValues.get("StartCommand")
        );

        reading.setStopCommand(
                (Boolean) latestValues.get("StopCommand")
        );

        reading.setSpeedSetpoint(
                ((Number) latestValues.get("SpeedSetpoint")).intValue()
        );

        repository.save(reading);

        System.out.println("Sensor reading saved to MySQL.");
    }
    // Retrieve all sensor readings
    public List<SensorReading> getAllReadings() {
        return repository.findAll();
    }

    // Retrieve a sensor reading by ID
    public Optional<SensorReading> getReadingById(Long id) {
        return repository.findById(id);
    }
    // Retrieve historical readings within a date/time range
    public List<SensorReading> getReadingsBetween(
            LocalDateTime start,
            LocalDateTime end
    ) {
        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Start and end dates are required"
            );
        }

        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        return repository
                .findByTimestampBetweenOrderByTimestampAsc(start, end);
    }
}
