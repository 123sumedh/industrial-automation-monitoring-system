
import React from "react";
import useSensorWebSocket from "../hooks/useSensorWebSocket";
import MotorControl from "../components/MotorControl";

import {
    Box,
    Grid,
    Paper,
    Typography,
    AppBar,
    Toolbar,
    Avatar,
    Chip
} from "@mui/material";

import {
    Thermostat,
    Speed,
    Compress,
    Bolt,
    Dashboard as DashboardIcon,
    Factory,
    Sensors,
    Settings,
    Warning,
    Analytics
} from "@mui/icons-material";

const menuItems = [
    { name: "Overview", icon: <DashboardIcon /> },
    { name: "Machines", icon: <Factory /> },
    { name: "Live Monitoring", icon: <Sensors /> },
    { name: "Analytics", icon: <Analytics /> },
    { name: "Alarms", icon: <Warning /> },
    { name: "Settings", icon: <Settings /> }
];

export default function Dashboard() {

    const { sensorData, connected } = useSensorWebSocket(1);

    const motorStatus = sensorData.MotorStatus;
    const motorRunning = motorStatus === true;

    const sensors = [
        {
            title: "Temperature",
            value: sensorData.Temperature,
            unit: "°C",
            icon: <Thermostat sx={{ fontSize: 32, color: "#f87171" }} />
        },
        {
            title: "Pressure",
            value: sensorData.Pressure,
            unit: "bar",
            icon: <Compress sx={{ fontSize: 32, color: "#60a5fa" }} />
        },
        {
            title: "Motor Speed",
            value: sensorData.MotorSpeed,
            unit: "RPM",
            icon: <Speed sx={{ fontSize: 32, color: "#4ade80" }} />
        },
        {
            title: "Voltage",
            value: sensorData.Voltage,
            unit: "V",
            icon: <Bolt sx={{ fontSize: 32, color: "#fbbf24" }} />
        }
    ];

    return (
        <Box
            sx={{
                display: "flex",
                minHeight: "100vh",
                bgcolor: "#0b1220"
            }}
        >

            {/* Sidebar */}
            <Box
                sx={{
                    width: 250,
                    bgcolor: "#111c2e",
                    color: "white",
                    p: 2,
                    display: "flex",
                    flexDirection: "column"
                }}
            >

                <Typography variant="h6" fontWeight="bold" mb={1}>
                    INDUSTRIAL
                </Typography>

                <Typography
                    color="#8fa3bf"
                    variant="body2"
                    mb={4}
                >
                    AUTOMATION SYSTEM
                </Typography>

                {menuItems.map((item) => (
                    <Box
                        key={item.name}
                        sx={{
                            display: "flex",
                            alignItems: "center",
                            gap: 2,
                            p: 1.5,
                            mb: 1,
                            borderRadius: 2,
                            cursor: "pointer",
                            bgcolor:
                                item.name === "Overview"
                                    ? "#1976d2"
                                    : "transparent",
                            "&:hover": {
                                bgcolor: "#263b59"
                            }
                        }}
                    >
                        {item.icon}

                        <Typography variant="body2">
                            {item.name}
                        </Typography>

                    </Box>
                ))}

            </Box>

            {/* Main Content */}
            <Box
                sx={{
                    flexGrow: 1,
                    minWidth: 0,
                    color: "white"
                }}
            >

                {/* Header */}
                <AppBar
                    position="static"
                    elevation={0}
                    sx={{ bgcolor: "#111c2e" }}
                >

                    <Toolbar>

                        <Typography
                            variant="h6"
                            sx={{ flexGrow: 1 }}
                        >
                            Industrial Monitoring Dashboard
                        </Typography>

                        <Chip
                            label={
                                connected
                                    ? "WebSocket Connected"
                                    : "Disconnected"
                            }
                            color={connected ? "success" : "error"}
                            variant="outlined"
                            sx={{ mr: 2 }}
                        />

                        <Avatar sx={{ bgcolor: "#1976d2" }}>
                            IA
                        </Avatar>

                    </Toolbar>

                </AppBar>

                {/* Dashboard Body */}
                <Box sx={{ p: { xs: 2, md: 4 } }}>

                    <Typography
                        variant="h4"
                        fontWeight="bold"
                    >
                        Dashboard Overview
                    </Typography>

                    <Typography
                        color="#8fa3bf"
                        mt={1}
                        mb={4}
                    >
                        Monitor your industrial machine and sensor performance.
                    </Typography>

                    {/* Sensor Cards */}
                    <Grid container spacing={3}>

                        {sensors.map((sensor) => (

                            <Grid
                                item
                                xs={12}
                                sm={6}
                                lg={3}
                                key={sensor.title}
                            >

                                <Paper
                                    sx={{
                                        p: 3,
                                        bgcolor: "#172438",
                                        color: "white",
                                        borderRadius: 3,
                                        height: "100%",
                                        border: "1px solid #263b59",
                                        transition: "0.3s",
                                        "&:hover": {
                                            transform: "translateY(-4px)",
                                            borderColor: "#3b82f6",
                                            boxShadow: "0 8px 24px rgba(0,0,0,0.25)"
                                        }
                                    }}
                                >

                                    <Box
                                        display="flex"
                                        justifyContent="space-between"
                                        alignItems="center"
                                        mb={2}
                                    >
                                        {sensor.icon}

                                        <Chip
                                            label="LIVE"
                                            size="small"
                                            color="success"
                                            variant="outlined"
                                        />
                                    </Box>

                                    <Typography color="#8fa3bf">
                                        {sensor.title}
                                    </Typography>

                                    <Typography
                                        variant="h4"
                                        fontWeight="bold"
                                        mt={2}
                                    >
                                        {sensor.value !== undefined &&
                                        sensor.value !== null
                                            ? `${sensor.value} ${sensor.unit}`
                                            : `-- ${sensor.unit}`}
                                    </Typography>

                                    <Typography
                                        color="#8fa3bf"
                                        variant="caption"
                                    >
                                        {sensor.value !== undefined &&
                                        sensor.value !== null
                                            ? "Live sensor data"
                                            : "Waiting for sensor data"}
                                    </Typography>

                                </Paper>

                            </Grid>

                        ))}

                    </Grid>

                    {/* Machine Status */}
                    <Paper
                        sx={{
                            mt: 4,
                            p: 3,
                            bgcolor: "#172438",
                            color: "white",
                            borderRadius: 3,
                            border: "1px solid #263b59"
                        }}
                    >

                        <Typography variant="h6">
                            Machine Status
                        </Typography>

                        <Typography
                            color="#8fa3bf"
                            mt={2}
                        >
                            Conveyor Machine
                        </Typography>

                        <Chip
                            label={
                                motorStatus === undefined ||
                                motorStatus === null
                                    ? "Waiting for motor status"
                                    : motorRunning
                                        ? "Motor Running"
                                        : "Motor Stopped"
                            }
                            color={
                                motorStatus === undefined ||
                                motorStatus === null
                                    ? "warning"
                                    : motorRunning
                                        ? "success"
                                        : "error"
                            }
                            sx={{ mt: 2 }}
                        />

                    </Paper>

                    {/* Motor Control Panel */}
                    <MotorControl
                        motorRunning={motorRunning}
                        motorSpeed={sensorData.MotorSpeed}
                    />

                </Box>

            </Box>

        </Box>
    );
}
