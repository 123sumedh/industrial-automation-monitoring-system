
package com.industrial.industrial_automation.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double temperature;

    private Double pressure;

    private Integer motorSpeed;

    private Double voltage;

    private Boolean motorStatus;

    private Boolean emergencyStatus;

    private Boolean startCommand;

    private Boolean stopCommand;

    private Integer speedSetpoint;

    private LocalDateTime timestamp;

    public SensorReading() {
    }

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getPressure() {
        return pressure;
    }

    public void setPressure(Double pressure) {
        this.pressure = pressure;
    }

    public Integer getMotorSpeed() {
        return motorSpeed;
    }

    public void setMotorSpeed(Integer motorSpeed) {
        this.motorSpeed = motorSpeed;
    }

    public Double getVoltage() {
        return voltage;
    }

    public void setVoltage(Double voltage) {
        this.voltage = voltage;
    }

    public Boolean getMotorStatus() {
        return motorStatus;
    }

    public void setMotorStatus(Boolean motorStatus) {
        this.motorStatus = motorStatus;
    }

    public Boolean getEmergencyStatus() {
        return emergencyStatus;
    }

    public void setEmergencyStatus(Boolean emergencyStatus) {
        this.emergencyStatus = emergencyStatus;
    }

    public Boolean getStartCommand() {
        return startCommand;
    }

    public void setStartCommand(Boolean startCommand) {
        this.startCommand = startCommand;
    }

    public Boolean getStopCommand() {
        return stopCommand;
    }

    public void setStopCommand(Boolean stopCommand) {
        this.stopCommand = stopCommand;
    }

    public Integer getSpeedSetpoint() {
        return speedSetpoint;
    }

    public void setSpeedSetpoint(Integer speedSetpoint) {
        this.speedSetpoint = speedSetpoint;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
