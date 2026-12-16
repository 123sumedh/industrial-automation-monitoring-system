
import { useEffect, useState, useCallback } from "react";
import axios from "axios";
import { Client } from "@stomp/stompjs";

const API_URL = "http://localhost:8080/api/alarms";

const severityColors = {
    CRITICAL: "#ef4444",
    HIGH: "#f97316",
    MEDIUM: "#eab308",
    LOW: "#22c55e"
};

// Reusable statistics card
const AlarmCard = ({ title, value, color }) => (
    <div
        style={{
            backgroundColor: "#1e293b",
            padding: "20px",
            borderRadius: "12px",
            border: "1px solid #334155",
            flex: "1",
            minWidth: "150px"
        }}
    >
        <p style={{ color: "#94a3b8", margin: 0 }}>{title}</p>

        <h2
            style={{
                color,
                fontSize: "30px",
                margin: "12px 0 0"
            }}
        >
            {value}
        </h2>
    </div>
);

const Alarms = () => {
    const [alarms, setAlarms] = useState([]);
    const [filter, setFilter] = useState("ALL");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [notification, setNotification] = useState(null);
    const [wsConnected, setWsConnected] = useState(false);

    // Fetch all alarms from backend
    const fetchAlarms = useCallback(async () => {
        try {
            setLoading(true);
            setError("");

            const response = await axios.get(API_URL);

            setAlarms(response.data);
        } catch (err) {
            console.error("Alarm API error:", err);

            setError(
                "Unable to load alarms. Please check whether Spring Boot is running."
            );
        } finally {
            setLoading(false);
        }
    }, []);

    // Initial alarm history
    useEffect(() => {
        fetchAlarms();
    }, [fetchAlarms]);

    // WebSocket connection for real-time alarm updates
    useEffect(() => {
        const client = new Client({
            brokerURL: "ws://localhost:8080/ws",

            reconnectDelay: 5000,

            onConnect: () => {
                console.log("Alarm WebSocket Connected!");

                setWsConnected(true);

                client.subscribe("/topic/alarms", (message) => {
                    try {
                        const updatedAlarm = JSON.parse(message.body);

                        console.log("Real-time alarm received:", updatedAlarm);

                        // Update or insert alarm in the existing list
                        setAlarms((previousAlarms) => {
                            const exists = previousAlarms.some(
                                (alarm) => alarm.id === updatedAlarm.id
                            );

                            if (exists) {
                                return previousAlarms.map((alarm) =>
                                    alarm.id === updatedAlarm.id
                                        ? updatedAlarm
                                        : alarm
                                );
                            }

                            return [updatedAlarm, ...previousAlarms];
                        });

                        // Display notification
                        setNotification({
                            id: updatedAlarm.id,
                            message: updatedAlarm.message,
                            severity: updatedAlarm.severity,
                            active: updatedAlarm.active
                        });

                    } catch (err) {
                        console.error("Unable to process alarm message:", err);
                    }
                });
            },

            onDisconnect: () => {
                setWsConnected(false);
                console.log("Alarm WebSocket Disconnected");
            },

            onWebSocketClose: () => {
                setWsConnected(false);
            },

            onStompError: (frame) => {
                console.error(
                    "STOMP Error:",
                    frame.headers.message
                );
            }
        });

        client.activate();

        return () => {
            client.deactivate();
            setWsConnected(false);
        };
    }, []);

    // Alarm statistics
    const activeAlarms = alarms.filter(
        (alarm) => alarm.active === true
    );

    const clearedAlarms = alarms.filter(
        (alarm) => alarm.active === false
    );

    const criticalAlarms = activeAlarms.filter(
        (alarm) => alarm.severity === "CRITICAL"
    );

    // Filter alarms
    const filteredAlarms = alarms.filter((alarm) => {
        if (filter === "ACTIVE") {
            return alarm.active === true;
        }

        if (filter === "CLEARED") {
            return alarm.active === false;
        }

        if (filter === "CRITICAL") {
            return alarm.severity === "CRITICAL";
        }

        if (filter === "HIGH") {
            return alarm.severity === "HIGH";
        }

        return true;
    });

    // Format timestamps
    const formatDate = (date) => {
        if (!date) return "-";

        return new Date(date).toLocaleString();
    };

    return (
        <div
            style={{
                minHeight: "100vh",
                padding: "28px",
                backgroundColor: "#0f172a",
                color: "#f8fafc",
                fontFamily: "Arial, sans-serif",
                boxSizing: "border-box"
            }}
        >

            {/* Page Heading */}
            <div
                style={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                    flexWrap: "wrap",
                    gap: "15px"
                }}
            >
                <div>
                    <h2
                        style={{
                            color: "#ffffff",
                            fontSize: "28px",
                            marginBottom: "8px"
                        }}
                    >
                        Alarm Management
                    </h2>

                    <p style={{ color: "#94a3b8", margin: 0 }}>
                        Monitor, review and track industrial system alarms
                    </p>

                    {/* WebSocket Connection Status */}
                    <p
                        style={{
                            color: wsConnected ? "#4ade80" : "#f87171",
                            fontSize: "13px",
                            marginTop: "10px"
                        }}
                    >
                        ● {wsConnected ? "Live Alarm Connection Connected" : "Live Alarm Connection Disconnected"}
                    </p>
                </div>

                <button
                    onClick={fetchAlarms}
                    disabled={loading}
                    style={{
                        padding: "11px 20px",
                        backgroundColor: "#2563eb",
                        color: "#ffffff",
                        border: "none",
                        borderRadius: "7px",
                        cursor: loading ? "not-allowed" : "pointer",
                        fontWeight: "bold"
                    }}
                >
                    {loading ? "Refreshing..." : "Refresh Alarms"}
                </button>
            </div>

            {/* Real-Time Notification */}
            {notification && (
                <div
                    style={{
                        marginTop: "20px",
                        padding: "18px",
                        borderRadius: "10px",
                        backgroundColor: notification.active
                            ? "#450a0a"
                            : "#14532d",
                        border: `1px solid ${
                            notification.active ? "#ef4444" : "#22c55e"
                        }`,
                        color: "#ffffff"
                    }}
                >
                    <div
                        style={{
                            display: "flex",
                            justifyContent: "space-between",
                            alignItems: "center",
                            gap: "12px"
                        }}
                    >
                        <strong style={{ fontSize: "16px" }}>
                            {notification.active
                                ? "🚨 NEW ALARM ACTIVATED"
                                : "✓ ALARM CLEARED"}
                        </strong>

                        <button
                            onClick={() => setNotification(null)}
                            style={{
                                backgroundColor: "transparent",
                                color: "#ffffff",
                                border: "1px solid #94a3b8",
                                padding: "6px 12px",
                                borderRadius: "5px",
                                cursor: "pointer"
                            }}
                        >
                            Dismiss
                        </button>
                    </div>

                    <p style={{ marginBottom: "8px" }}>
                        {notification.message}
                    </p>

                    <p style={{ margin: 0, fontSize: "13px" }}>
                        Severity: {notification.severity}
                        {" | "}
                        Alarm ID: {notification.id}
                    </p>
                </div>
            )}

            {/* Error Message */}
            {error && (
                <p
                    style={{
                        color: "#fca5a5",
                        backgroundColor: "#450a0a",
                        padding: "12px",
                        borderRadius: "8px",
                        marginTop: "20px"
                    }}
                >
                    {error}
                </p>
            )}

            {/* Statistics Cards */}
            <div
                style={{
                    display: "flex",
                    flexWrap: "wrap",
                    gap: "16px",
                    marginTop: "28px"
                }}
            >
                <AlarmCard
                    title="Total Alarms"
                    value={alarms.length}
                    color="#60a5fa"
                />

                <AlarmCard
                    title="Active Alarms"
                    value={activeAlarms.length}
                    color="#f87171"
                />

                <AlarmCard
                    title="Critical Active"
                    value={criticalAlarms.length}
                    color="#ef4444"
                />

                <AlarmCard
                    title="Cleared Alarms"
                    value={clearedAlarms.length}
                    color="#4ade80"
                />
            </div>

            {/* Alarm Filters */}
            <div
                style={{
                    display: "flex",
                    gap: "10px",
                    flexWrap: "wrap",
                    marginTop: "30px"
                }}
            >
                {["ALL", "ACTIVE", "CLEARED", "CRITICAL", "HIGH"].map(
                    (item) => (
                        <button
                            key={item}
                            onClick={() => setFilter(item)}
                            style={{
                                padding: "10px 18px",
                                borderRadius: "7px",
                                border: "1px solid #475569",
                                backgroundColor:
                                    filter === item ? "#2563eb" : "#1e293b",
                                color: "#ffffff",
                                cursor: "pointer",
                                fontWeight: filter === item ? "bold" : "normal"
                            }}
                        >
                            {item}
                        </button>
                    )
                )}
            </div>

            {/* Alarm History Table */}
            <div
                style={{
                    marginTop: "22px",
                    backgroundColor: "#1e293b",
                    borderRadius: "12px",
                    border: "1px solid #334155",
                    overflowX: "auto"
                }}
            >
                <h3
                    style={{
                        padding: "20px",
                        margin: 0,
                        color: "#f8fafc"
                    }}
                >
                    Alarm History
                </h3>

                {loading ? (
                    <p style={{ padding: "20px", color: "#cbd5e1" }}>
                        Loading alarms...
                    </p>
                ) : filteredAlarms.length === 0 ? (
                    <p style={{ padding: "20px", color: "#94a3b8" }}>
                        No alarms found for this filter.
                    </p>
                ) : (
                    <table
                        style={{
                            width: "100%",
                            borderCollapse: "collapse",
                            minWidth: "900px"
                        }}
                    >
                        <thead>
                        <tr style={{ backgroundColor: "#334155" }}>
                            {[
                                "ID",
                                "Alarm Type",
                                "Message",
                                "Severity",
                                "Status",
                                "Created At",
                                "Cleared At"
                            ].map((heading) => (
                                <th
                                    key={heading}
                                    style={{
                                        padding: "14px",
                                        textAlign: "left",
                                        color: "#f8fafc",
                                        fontSize: "13px"
                                    }}
                                >
                                    {heading}
                                </th>
                            ))}
                        </tr>
                        </thead>

                        <tbody>
                        {filteredAlarms.map((alarm) => (
                            <tr
                                key={alarm.id}
                                style={{
                                    borderBottom: "1px solid #334155"
                                }}
                            >
                                <td style={cellStyle}>{alarm.id}</td>

                                <td style={cellStyle}>
                                    {alarm.alarmType}
                                </td>

                                <td
                                    style={{
                                        ...cellStyle,
                                        maxWidth: "250px"
                                    }}
                                >
                                    {alarm.message}
                                </td>

                                <td style={cellStyle}>
                    <span
                        style={{
                            color:
                                severityColors[alarm.severity] ||
                                "#cbd5e1",
                            fontWeight: "bold"
                        }}
                    >
                      {alarm.severity}
                    </span>
                                </td>

                                <td style={cellStyle}>
                    <span
                        style={{
                            color: alarm.active
                                ? "#f87171"
                                : "#4ade80",
                            fontWeight: "bold"
                        }}
                    >
                      {alarm.active ? "ACTIVE" : "CLEARED"}
                    </span>
                                </td>

                                <td style={cellStyle}>
                                    {formatDate(alarm.createdAt)}
                                </td>

                                <td style={cellStyle}>
                                    {formatDate(alarm.clearedAt)}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </div>
        </div>
    );
};

const cellStyle = {
    padding: "14px",
    color: "#e2e8f0",
    fontSize: "13px"
};

export default Alarms;
