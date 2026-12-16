
import { useEffect, useState } from "react";
import { Client } from "@stomp/stompjs";

const useSensorWebSocket = (machineId = 1) => {
    const [sensorData, setSensorData] = useState({});
    const [connected, setConnected] = useState(false);

    useEffect(() => {
        const client = new Client({
            brokerURL: "ws://localhost:8080/ws",
            reconnectDelay: 5000,

            onConnect: () => {
                console.log("WebSocket Connected!");
                setConnected(true);

                client.subscribe(
                    `/topic/machines/${machineId}/sensors`,
                    (message) => {
                        const data = JSON.parse(message.body);

                        console.log("Live Sensor Update:", data);

                        setSensorData((previousData) => ({
                            ...previousData,
                            [data.sensorName]: data.value
                        }));
                    }
                );
            },

            onDisconnect: () => setConnected(false),
            onWebSocketClose: () => setConnected(false),

            onStompError: (frame) => {
                console.error("STOMP Error:", frame.headers.message);
            }
        });

        client.activate();

        return () => {
            client.deactivate();
            setConnected(false);
        };
    }, [machineId]);

    return { sensorData, connected };
};

export default useSensorWebSocket;
