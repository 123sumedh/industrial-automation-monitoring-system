
package com.industrial.industrial_automation.opcua;

import com.industrial.industrial_automation.entity.Machine;
import com.industrial.industrial_automation.entity.MachineSensor;

import com.industrial.industrial_automation.repository.MachineRepository;
import com.industrial.industrial_automation.repository.MachineSensorRepository;

import com.industrial.industrial_automation.service.AlarmService;
import com.industrial.industrial_automation.service.SensorReadingService;
import com.industrial.industrial_automation.websocket.WebSocketService;

import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.sdk.client.subscriptions.OpcUaSubscription;
import org.eclipse.milo.opcua.sdk.client.subscriptions.OpcUaMonitoredItem;

import org.eclipse.milo.opcua.stack.core.UaException;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OpcUaSubscriptionService {

    private OpcUaSubscription subscription;

    private final SensorReadingService sensorReadingService;
    private final AlarmService alarmService;
    private final WebSocketService webSocketService;

    private final MachineRepository machineRepository;
    private final MachineSensorRepository machineSensorRepository;

    public OpcUaSubscriptionService(
            SensorReadingService sensorReadingService,
            AlarmService alarmService,
            WebSocketService webSocketService,
            MachineRepository machineRepository,
            MachineSensorRepository machineSensorRepository) {

        this.sensorReadingService = sensorReadingService;
        this.alarmService = alarmService;
        this.webSocketService = webSocketService;
        this.machineRepository = machineRepository;
        this.machineSensorRepository = machineSensorRepository;
    }

    // Subscribe using the first OPC UA-enabled machine
    public void subscribeToSensors(OpcUaClient client) throws Exception {

        Optional<Machine> machineOptional =
                machineRepository.findAll()
                        .stream()
                        .filter(machine ->
                                Boolean.TRUE.equals(machine.getOpcUaEnabled()))
                        .findFirst();

        if (machineOptional.isEmpty()) {
            System.out.println(
                    "No machine has OPC UA monitoring enabled."
            );
            return;
        }

        Machine machine = machineOptional.get();

        System.out.println(
                "Connecting sensor subscriptions for: "
                        + machine.getMachineCode()
        );

        // Retrieve enabled sensor mappings from MySQL
        List<MachineSensor> sensors =
                machineSensorRepository.findByMachineIdAndEnabledTrue(
                        machine.getId()
                );

        if (sensors.isEmpty()) {
            System.out.println(
                    "No enabled sensors found for machine: "
                            + machine.getMachineCode()
            );
            return;
        }

        // Create subscription with 500 ms publishing interval
        subscription = new OpcUaSubscription(client, 500.0);

        // Create monitored items using database NodeIds
        for (MachineSensor sensor : sensors) {
            monitorNode(machine.getId(), sensor);
        }
        // Create subscription on OPC UA server
        subscription.create();

        // Create monitored items on server
        subscription.synchronizeMonitoredItems();

        System.out.println("=================================");
        System.out.println("OPC UA SUBSCRIPTION STARTED");
        System.out.println("Machine: " + machine.getMachineCode());
        System.out.println("Sensors monitored: " + sensors.size());
        System.out.println("=================================");
    }

    // Monitor an individual sensor using its database mapping
    private void monitorNode(Long machineId, MachineSensor sensor) {

        NodeId nodeId = NodeId.parse(sensor.getNodeId());

        String name = sensor.getSensorName();

        OpcUaMonitoredItem item =
                OpcUaMonitoredItem.newDataItem(nodeId);

        item.setSamplingInterval(500.0);

        item.setDataValueListener((monitoredItem, value) -> {

            if (value.getStatusCode().isGood()
                    && value.getValue() != null) {

                Object sensorValue =
                        value.getValue().getValue();

                System.out.println(
                        name + " = " + sensorValue
                );

                // Broadcast live sensor update through WebSocket
                webSocketService.sendSensorUpdate(
                        machineId,
                        name,
                        sensorValue
                );

                // Store the latest sensor value in MySQL
                sensorReadingService.updateReading(
                        name,
                        sensorValue
                );

                // Automatic alarm detection
                switch (name) {

                    case "Temperature":
                        alarmService.checkTemperature(
                                ((Number) sensorValue).doubleValue()
                        );
                        break;

                    case "Pressure":
                        alarmService.checkPressure(
                                ((Number) sensorValue).doubleValue()
                        );
                        break;

                    case "EmergencyStatus":
                        alarmService.checkEmergency(
                                (Boolean) sensorValue
                        );
                        break;
                }
            }
        });

        subscription.addMonitoredItem(item);
    }

    // Stop the active subscription
    public void stopSubscription() throws UaException {

        if (subscription != null) {
            subscription.delete();
            subscription = null;

            System.out.println(
                    "OPC UA Subscription stopped."
            );
        }
    }
}
