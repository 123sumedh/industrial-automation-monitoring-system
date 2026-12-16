
package com.industrial.industrial_automation.opcua;

import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.StatusCode;
import org.eclipse.milo.opcua.stack.core.types.builtin.Variant;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.Unsigned;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OpcUaWriteService {

    private static final int NAMESPACE_INDEX = 2;

    private void writeNode(
            OpcUaClient client,
            int identifier,
            Object value
    ) throws Exception {

        NodeId nodeId = new NodeId(
                NAMESPACE_INDEX,
                Unsigned.uint(identifier)
        );

        DataValue dataValue = DataValue.valueOnly(
                new Variant(value)
        );
        List<StatusCode> results = client.writeValues(
                List.of(nodeId),
                List.of(dataValue)
        );
        if (results == null || results.isEmpty()) {
            throw new IllegalStateException(
                    "No OPC UA write response received for " + nodeId
            );
        }

        StatusCode statusCode = results.get(0);

        if (!statusCode.isGood()) {
            throw new RuntimeException(
                    "OPC UA write failed for " + nodeId
                            + ". Status: " + statusCode
            );
        }

        System.out.println(
                "OPC UA WRITE SUCCESS: " + nodeId + " = " + value
        );
    }

    public void startMotor(OpcUaClient client) throws Exception {
        writeNode(client, 8, true);
        System.out.println("START command written successfully.");
    }

    public void stopMotor(OpcUaClient client) throws Exception {
        writeNode(client, 9, true);
        System.out.println("STOP command written successfully.");
    }

    public void setSpeed(
            OpcUaClient client,
            int speed
    ) throws Exception {

        if (speed < 1 || speed > 1450) {
            throw new IllegalArgumentException(
                    "Speed must be between 1 and 1450 RPM."
            );
        }

        writeNode(client, 10, speed);

        System.out.println(
                "Speed setpoint updated to " + speed + " RPM."
        );
    }
}
