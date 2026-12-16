
package com.industrial.industrial_automation.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class WebSocketService {

    private final SimpMessagingTemplate simpMessagingTemplate;

    public WebSocketService(
            SimpMessagingTemplate simpMessagingTemplate) {

        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    // Broadcast sensor updates for a specific machine
    public void sendSensorUpdate(
            Long machineId,
            String sensorName,
            Object value) {

        Map<String, Object> sensorData = new HashMap<>();

        sensorData.put("machineId", machineId);
        sensorData.put("sensorName", sensorName);
        sensorData.put("value", value);
        sensorData.put("timestamp", LocalDateTime.now().toString());

        String destination =
                "/topic/machines/" + machineId + "/sensors";

        simpMessagingTemplate.convertAndSend(
                destination,
                (Object) sensorData
        );

        System.out.println(
                "Machine " + machineId
                        + " | " + sensorName
                        + " = " + value
        );
    }

    // Broadcast alarm notifications
    public void sendAlarmUpdate(Object alarmData) {

        simpMessagingTemplate.convertAndSend(
                "/topic/alarms",
                alarmData
        );
    }
}
