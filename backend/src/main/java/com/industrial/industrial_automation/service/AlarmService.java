
package com.industrial.industrial_automation.service;

import com.industrial.industrial_automation.entity.Alarm;
import com.industrial.industrial_automation.enums.AlarmSeverity;
import com.industrial.industrial_automation.repository.AlarmRepository;
import com.industrial.industrial_automation.websocket.WebSocketService;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlarmService {

    private final AlarmRepository alarmRepository;
    private final WebSocketService webSocketService;

    // Demonstration thresholds
    private static final double HIGH_TEMPERATURE = 85.0;
    private static final double NORMAL_TEMPERATURE = 83.0;

    private static final double HIGH_PRESSURE = 8.0;
    private static final double NORMAL_PRESSURE = 7.5;

    public AlarmService(
            AlarmRepository alarmRepository,
            WebSocketService webSocketService
    ) {
        this.alarmRepository = alarmRepository;
        this.webSocketService = webSocketService;
    }

    // Check temperature
    public synchronized void checkTemperature(double temperature) {

        if (temperature > HIGH_TEMPERATURE) {

            activateAlarm(
                    "HIGH_TEMPERATURE",
                    "High temperature detected: " + temperature + " °C",
                    AlarmSeverity.HIGH
            );

        } else if (temperature <= NORMAL_TEMPERATURE) {

            clearAlarm("HIGH_TEMPERATURE");
        }
    }

    // Check pressure
    public synchronized void checkPressure(double pressure) {

        if (pressure > HIGH_PRESSURE) {

            activateAlarm(
                    "HIGH_PRESSURE",
                    "High pressure detected: " + pressure + " bar",
                    AlarmSeverity.HIGH
            );

        } else if (pressure <= NORMAL_PRESSURE) {

            clearAlarm("HIGH_PRESSURE");
        }
    }

    // Check emergency status
    public synchronized void checkEmergency(boolean emergencyStatus) {

        if (emergencyStatus) {

            activateAlarm(
                    "EMERGENCY",
                    "Emergency condition activated!",
                    AlarmSeverity.CRITICAL
            );

        } else {

            clearAlarm("EMERGENCY");
        }
    }

    // Activate alarm
    private void activateAlarm(
            String alarmType,
            String message,
            AlarmSeverity severity
    ) {

        boolean alreadyActive = alarmRepository
                .findByAlarmTypeAndActiveTrue(alarmType)
                .isPresent();

        if (!alreadyActive) {

            Alarm alarm = new Alarm();

            alarm.setAlarmType(alarmType);
            alarm.setMessage(message);
            alarm.setSeverity(severity);
            alarm.setActive(true);

            // Save alarm in MySQL
            Alarm savedAlarm = alarmRepository.save(alarm);

            // Send real-time notification
            webSocketService.sendAlarmUpdate(savedAlarm);

            System.out.println("ALARM ACTIVATED: " + message);
        }
    }

    // Clear alarm
    private void clearAlarm(String alarmType) {

        alarmRepository.findByAlarmTypeAndActiveTrue(alarmType)
                .ifPresent(alarm -> {

                    alarm.setActive(false);
                    alarm.setClearedAt(LocalDateTime.now());

                    // Update alarm in MySQL
                    Alarm clearedAlarm = alarmRepository.save(alarm);

                    // Notify frontend about cleared alarm
                    webSocketService.sendAlarmUpdate(clearedAlarm);

                    System.out.println("ALARM CLEARED: " + alarmType);
                });
    }

    // Retrieve all alarms
    public List<Alarm> getAllAlarms() {
        return alarmRepository.findAll();
    }

    // Retrieve active alarms
    public List<Alarm> getActiveAlarms() {
        return alarmRepository.findByActiveTrue();
    }
}
