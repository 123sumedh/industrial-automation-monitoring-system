
package com.industrial.industrial_automation.opcua;

import com.industrial.industrial_automation.entity.Machine;
import com.industrial.industrial_automation.repository.MachineRepository;

import jakarta.annotation.PreDestroy;

import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.UaException;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OpcUaClientManager implements CommandLineRunner {

    private final OpcUaReadService opcUaReadService;
    private final OpcUaWriteService opcUaWriteService;
    private final OpcUaSubscriptionService opcUaSubscriptionService;
    private final MachineRepository machineRepository;

    private OpcUaClient client;

    private Long connectedMachineId;

    public OpcUaClientManager(
            OpcUaReadService opcUaReadService,
            OpcUaWriteService opcUaWriteService,
            OpcUaSubscriptionService opcUaSubscriptionService,
            MachineRepository machineRepository) {

        this.opcUaReadService = opcUaReadService;
        this.opcUaWriteService = opcUaWriteService;
        this.opcUaSubscriptionService = opcUaSubscriptionService;
        this.machineRepository = machineRepository;
    }

    @Override
    public void run(String... args) {

        try {

            System.out.println("================================");
            System.out.println("SEARCHING FOR OPC UA MACHINES...");

            // Find the first machine with OPC UA enabled
            Optional<Machine> machineOptional =
                    machineRepository.findAll()
                            .stream()
                            .filter(machine ->
                                    Boolean.TRUE.equals(
                                            machine.getOpcUaEnabled()
                                    ))
                            .findFirst();

            if (machineOptional.isEmpty()) {

                System.out.println(
                        "No OPC UA-enabled machine found."
                );

                return;
            }

            Machine machine = machineOptional.get();

            // Read endpoint from database
            String endpointUrl = machine.getOpcUaEndpoint();

            if (endpointUrl == null || endpointUrl.isBlank()) {

                throw new IllegalStateException(
                        "OPC UA endpoint is missing for machine: "
                                + machine.getMachineCode()
                );
            }

            connectedMachineId = machine.getId();

            System.out.println(
                    "Machine: " + machine.getMachineName()
            );

            System.out.println(
                    "Machine Code: " + machine.getMachineCode()
            );

            System.out.println(
                    "Connecting to: " + endpointUrl
            );

            // Create OPC UA client
            client = OpcUaClient.create(endpointUrl);

            // Establish connection
            client.connect();

            System.out.println("OPC UA CONNECTION SUCCESSFUL!");
            System.out.println("Status: CONNECTED");
            System.out.println("================================");

            // Read initial sensor values
            opcUaReadService.readAllSensors(client);

            // Start database-driven subscriptions
            opcUaSubscriptionService.subscribeToSensors(client);

        } catch (Exception e) {

            System.err.println("OPC UA CONNECTION FAILED!");
            e.printStackTrace();
        }
    }

    @PreDestroy
    public void disconnect() throws UaException {

        opcUaSubscriptionService.stopSubscription();

        if (client != null) {

            try {

                client.disconnect();

                System.out.println(
                        "OPC UA Client Disconnected."
                );

            } catch (Exception e) {

                e.printStackTrace();
            }
        }
    }

    public OpcUaClient getClient() {
        return client;
    }

    public Long getConnectedMachineId() {
        return connectedMachineId;
    }

    // Start motor
    public void startMotor() throws Exception {

        if (client == null) {
            throw new IllegalStateException(
                    "OPC UA client is not connected."
            );
        }

        opcUaWriteService.startMotor(client);
    }

    // Stop motor
    public void stopMotor() throws Exception {

        if (client == null) {
            throw new IllegalStateException(
                    "OPC UA client is not connected."
            );
        }

        opcUaWriteService.stopMotor(client);
    }

    // Set motor speed
    public void setMotorSpeed(int speed) throws Exception {

        if (client == null) {
            throw new IllegalStateException(
                    "OPC UA client is not connected."
            );
        }

        opcUaWriteService.setSpeed(client, speed);
    }
}
