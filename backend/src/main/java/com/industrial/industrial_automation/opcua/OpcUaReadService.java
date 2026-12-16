
package com.industrial.industrial_automation.opcua;

import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.Unsigned;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;

import org.springframework.stereotype.Service;

@Service
public class OpcUaReadService {

    // Read a single OPC UA node
    private Object readNode(OpcUaClient client, int identifier) {

        try {

            NodeId nodeId = new NodeId(
                    2,
                    Unsigned.uint(identifier)
            );

            DataValue dataValue = client.readValue(
                    0.0,
                    TimestampsToReturn.Both,
                    nodeId
            );

            if (dataValue.getStatusCode().isGood()
                    && dataValue.getValue() != null) {

                return dataValue.getValue().getValue();
            }

            System.out.println(
                    "Bad status for NodeId: " + nodeId
            );

        } catch (Exception e) {

            System.err.println(
                    "Error reading NodeId: ns=2;i=" + identifier
            );

            e.printStackTrace();
        }

        return null;
    }


    // Read all nine industrial variables
    public void readAllSensors(OpcUaClient client) {

        System.out.println("\n");
        System.out.println("======================================");
        System.out.println("       INDUSTRIAL SENSOR DATA         ");
        System.out.println("======================================");

        Object temperature = readNode(client, 2);
        Object pressure = readNode(client, 3);
        Object motorSpeed = readNode(client, 4);
        Object voltage = readNode(client, 5);

        Object motorStatus = readNode(client, 6);
        Object emergencyStatus = readNode(client, 7);
        Object startCommand = readNode(client, 8);
        Object stopCommand = readNode(client, 9);

        Object speedSetpoint = readNode(client, 10);

        System.out.println("Temperature    : " + temperature + " °C");
        System.out.println("Pressure       : " + pressure + " bar");
        System.out.println("Motor Speed    : " + motorSpeed + " RPM");
        System.out.println("Voltage        : " + voltage + " V");

        System.out.println("--------------------------------------");

        System.out.println("Motor Status   : " + motorStatus);
        System.out.println("Emergency      : " + emergencyStatus);
        System.out.println("Start Command  : " + startCommand);
        System.out.println("Stop Command   : " + stopCommand);

        System.out.println("--------------------------------------");

        System.out.println("Speed Setpoint : " + speedSetpoint + " RPM");

        System.out.println("======================================");
    }
}
