
import React, { useState } from "react";

import {
    Box,
    Paper,
    Typography,
    Button,
    Slider,
    Stack,
    Alert,
    CircularProgress
} from "@mui/material";

import axios from "axios";

export default function MotorControl({ motorRunning, motorSpeed }) {

    const [speed, setSpeed] = useState(1450);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    // Start and Stop Motor
    const sendCommand = async (action) => {

        try {
            setLoading(true);
            setMessage("");
            setError("");

            const response = await axios.post(
                `http://localhost:8080/api/motor/${action}`
            );

            setMessage(
                response.data?.message ||
                `${action.toUpperCase()} command sent successfully`
            );

        } catch (err) {

            console.error("Motor command error:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                err.message ||
                "Unable to send motor command"
            );

        } finally {
            setLoading(false);
        }
    };

    // Update Motor Speed
    const updateSpeed = async () => {

        try {
            setLoading(true);
            setMessage("");
            setError("");

            const response = await axios.put(
                "http://localhost:8080/api/motor/speed",
                null,
                {
                    params: {
                        value: speed
                    }
                }
            );

            setMessage(
                response.data?.message ||
                "Motor speed updated successfully"
            );

        } catch (err) {

            console.error("Motor speed error:", err);

            setError(
                err.response?.data?.error ||
                err.response?.data?.message ||
                err.message ||
                "Unable to update motor speed"
            );

        } finally {
            setLoading(false);
        }
    };

    return (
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

            <Typography variant="h6" mb={3}>
                Motor Control Panel
            </Typography>

            <Typography color="#8fa3bf">
                Conveyor Motor
            </Typography>

            <Typography variant="h4" mt={1}>
                {motorSpeed ?? "--"} RPM
            </Typography>

            <Typography mt={1} mb={3}>
                Status: {motorRunning ? "Running" : "Stopped / Unknown"}
            </Typography>

            {/* Motor Buttons */}
            <Stack direction="row" spacing={2} mb={4}>

                <Button
                    variant="contained"
                    color="success"
                    disabled={loading || motorRunning}
                    onClick={() => sendCommand("start")}
                >
                    {loading ? (
                        <CircularProgress size={20} color="inherit" />
                    ) : (
                        "Start Motor"
                    )}
                </Button>

                <Button
                    variant="contained"
                    color="error"
                    disabled={loading}
                    onClick={() => sendCommand("stop")}
                >
                    {loading ? (
                        <CircularProgress size={20} color="inherit" />
                    ) : (
                        "Stop Motor"
                    )}
                </Button>

            </Stack>

            {/* Speed Control */}
            <Typography mb={2}>
                Motor Speed Setpoint: {speed} RPM
            </Typography>

            <Slider
                value={speed}
                onChange={(event, newValue) => setSpeed(newValue)}
                min={0}
                max={1450}
                step={50}
                valueLabelDisplay="auto"
                disabled={loading}
            />

            <Button
                variant="contained"
                disabled={loading}
                onClick={updateSpeed}
                sx={{ mt: 2 }}
            >
                Apply Speed
            </Button>

            {/* Success Message */}
            {message && (
                <Alert severity="success" sx={{ mt: 2 }}>
                    {message}
                </Alert>
            )}

            {/* Error Message */}
            {error && (
                <Alert severity="error" sx={{ mt: 2 }}>
                    {error}
                </Alert>
            )}

        </Paper>
    );
}
