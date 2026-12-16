
import { useState } from "react";
import axios from "axios";

import {
    ResponsiveContainer,
    LineChart,
    Line,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    Legend
} from "recharts";

const Analytics = () => {
    const today = new Date().toLocaleDateString("en-CA");

    const [startDate, setStartDate] = useState(today);
    const [endDate, setEndDate] = useState(today);
    const [readings, setReadings] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const fetchReadings = async () => {
        if (!startDate || !endDate || startDate > endDate) {
            setError("Please select a valid date range.");
            return;
        }

        try {
            setLoading(true);
            setError("");

            const response = await axios.get(
                "http://localhost:8080/api/analytics/history/range",
                {
                    params: {
                        start: `${startDate}T00:00:00`,
                        end: `${endDate}T23:59:59`
                    }
                }
            );

            const formattedData = response.data.map((item) => ({
                ...item,
                time: new Date(item.timestamp).toLocaleTimeString([], {
                    hour: "2-digit",
                    minute: "2-digit"
                })
            }));

            setReadings(formattedData);

            if (formattedData.length === 0) {
                setError("No sensor readings found for the selected dates.");
            }

        } catch (err) {
            console.error("Analytics error:", err);
            setError("Unable to load historical sensor readings.");
        } finally {
            setLoading(false);
        }
    };

    // Calculate sensor statistics
    const getStatistics = (key) => {
        const values = readings
            .map((item) => item[key])
            .filter((value) => typeof value === "number" && Number.isFinite(value));

        if (values.length === 0) {
            return { min: "-", max: "-", avg: "-" };
        }

        const min = Math.min(...values);
        const max = Math.max(...values);
        const avg = values.reduce((sum, value) => sum + value, 0) / values.length;

        return {
            min: min.toFixed(2),
            max: max.toFixed(2),
            avg: avg.toFixed(2)
        };
    };

    // Statistics card
    const StatisticsCard = ({ title, value, unit }) => (
        <div
            style={{
                backgroundColor: "#1e293b",
                padding: "16px",
                borderRadius: "10px",
                border: "1px solid #334155",
                flex: "1",
                minWidth: "130px"
            }}
        >
            <p style={{ color: "#94a3b8", margin: "0 0 8px" }}>
                {title}
            </p>

            <h3 style={{ color: "#f8fafc", margin: 0, fontSize: "23px" }}>
                {value} {unit}
            </h3>
        </div>
    );

    // Sensor statistics section
    const SensorStatistics = ({ title, dataKey, unit }) => {
        const stats = getStatistics(dataKey);

        return (
            <div
                style={{
                    marginTop: "20px",
                    backgroundColor: "#1e293b",
                    padding: "20px",
                    borderRadius: "12px",
                    border: "1px solid #334155"
                }}
            >
                <h3 style={{ color: "#f8fafc", marginTop: 0 }}>
                    {title} Statistics
                </h3>

                <div style={{ display: "flex", gap: "12px", flexWrap: "wrap" }}>
                    <StatisticsCard title="Minimum" value={stats.min} unit={unit} />
                    <StatisticsCard title="Maximum" value={stats.max} unit={unit} />
                    <StatisticsCard title="Average" value={stats.avg} unit={unit} />
                </div>
            </div>
        );
    };

    // Reusable chart
    const SensorChart = ({ title, dataKey, color, unit }) => (
        <div
            style={{
                backgroundColor: "#1e293b",
                padding: "22px",
                borderRadius: "12px",
                marginTop: "24px",
                border: "1px solid #334155"
            }}
        >
            <h3 style={{ color: "#f8fafc", marginTop: 0 }}>
                {title}
            </h3>

            <ResponsiveContainer width="100%" height={320}>
                <LineChart
                    data={readings}
                    margin={{ top: 10, right: 25, left: 10, bottom: 10 }}
                >
                    <CartesianGrid
                        strokeDasharray="3 3"
                        stroke="#475569"
                    />

                    <XAxis
                        dataKey="time"
                        stroke="#cbd5e1"
                        tick={{ fill: "#cbd5e1", fontSize: 11 }}
                        minTickGap={60}
                        interval="preserveStartEnd"
                    />

                    <YAxis
                        stroke="#cbd5e1"
                        tick={{ fill: "#cbd5e1", fontSize: 12 }}
                    />

                    <Tooltip
                        labelFormatter={(label) => `Time: ${label}`}
                        formatter={(value) => [
                            `${Number(value).toFixed(2)} ${unit}`,
                            title
                        ]}
                        contentStyle={{
                            backgroundColor: "#0f172a",
                            border: "1px solid #475569",
                            borderRadius: "8px",
                            color: "#ffffff"
                        }}
                        labelStyle={{ color: "#ffffff" }}
                    />

                    <Legend />

                    <Line
                        type="monotone"
                        dataKey={dataKey}
                        name={title}
                        stroke={color}
                        strokeWidth={2}
                        dot={false}
                        activeDot={{ r: 5 }}
                        isAnimationActive={false}
                    />
                </LineChart>
            </ResponsiveContainer>
        </div>
    );

    return (
        <div
            style={{
                padding: "28px",
                minHeight: "100vh",
                backgroundColor: "#0f172a",
                color: "#f8fafc",
                fontFamily: "Arial, sans-serif",
                boxSizing: "border-box"
            }}
        >
            <h2 style={{ color: "#ffffff", fontSize: "28px" }}>
                Sensor Analytics
            </h2>

            <p style={{ color: "#94a3b8" }}>
                Historical monitoring and sensor performance
            </p>

            {/* Date filters */}
            <div
                style={{
                    backgroundColor: "#1e293b",
                    padding: "22px",
                    borderRadius: "12px",
                    border: "1px solid #334155",
                    display: "flex",
                    gap: "20px",
                    alignItems: "end",
                    flexWrap: "wrap"
                }}
            >
                <div>
                    <label style={{ display: "block", color: "#cbd5e1", marginBottom: "8px" }}>
                        Start Date
                    </label>

                    <input
                        type="date"
                        value={startDate}
                        max={endDate}
                        onChange={(e) => setStartDate(e.target.value)}
                    />
                </div>

                <div>
                    <label style={{ display: "block", color: "#cbd5e1", marginBottom: "8px" }}>
                        End Date
                    </label>

                    <input
                        type="date"
                        value={endDate}
                        min={startDate}
                        onChange={(e) => setEndDate(e.target.value)}
                    />
                </div>

                <button
                    onClick={fetchReadings}
                    disabled={loading}
                    style={{
                        padding: "11px 24px",
                        backgroundColor: "#2563eb",
                        color: "#ffffff",
                        border: "none",
                        borderRadius: "6px",
                        cursor: loading ? "not-allowed" : "pointer",
                        fontWeight: "bold"
                    }}
                >
                    {loading ? "Loading..." : "Load Analytics"}
                </button>
            </div>

            {/* Error message */}
            {error && (
                <p style={{ color: "#fca5a5", marginTop: "20px" }}>
                    {error}
                </p>
            )}

            {/* Record count */}
            <div
                style={{
                    marginTop: "24px",
                    backgroundColor: "#1e293b",
                    padding: "20px",
                    borderRadius: "10px",
                    border: "1px solid #334155"
                }}
            >
                <p style={{ color: "#cbd5e1", margin: 0 }}>
                    Total Historical Records
                </p>

                <h2 style={{ color: "#60a5fa", fontSize: "30px", marginBottom: 0 }}>
                    {readings.length.toLocaleString()}
                </h2>
            </div>

            {readings.length > 0 && (
                <>
                    {/* Temperature */}
                    <SensorChart
                        title="Temperature"
                        dataKey="temperature"
                        color="#f87171"
                        unit="°C"
                    />

                    <SensorStatistics
                        title="Temperature"
                        dataKey="temperature"
                        unit="°C"
                    />

                    {/* Pressure */}
                    <SensorChart
                        title="Pressure"
                        dataKey="pressure"
                        color="#60a5fa"
                        unit="bar"
                    />

                    <SensorStatistics
                        title="Pressure"
                        dataKey="pressure"
                        unit="bar"
                    />

                    {/* Motor Speed */}
                    <SensorChart
                        title="Motor Speed"
                        dataKey="motorSpeed"
                        color="#4ade80"
                        unit="RPM"
                    />

                    <SensorStatistics
                        title="Motor Speed"
                        dataKey="motorSpeed"
                        unit="RPM"
                    />

                    {/* Voltage */}
                    <SensorChart
                        title="Voltage"
                        dataKey="voltage"
                        color="#fbbf24"
                        unit="V"
                    />

                    <SensorStatistics
                        title="Voltage"
                        dataKey="voltage"
                        unit="V"
                    />
                </>
            )}
        </div>
    );
};

export default Analytics;
