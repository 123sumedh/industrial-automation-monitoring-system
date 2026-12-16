
import React, { useState } from "react";

import Dashboard from "./pages/Dashboard";
import Analytics from "./pages/Analytics";
import Alarms from "./pages/Alarms";
import MachineManagement from "./pages/MachineManagement";

function App() {
    const [activePage, setActivePage] = useState("dashboard");

    const navButtonStyle = (page) => ({
        padding: "10px 20px",
        cursor: "pointer",
        backgroundColor:
            activePage === page ? "#2563eb" : "#334155",
        color: "#ffffff",
        border: "none",
        borderRadius: "6px",
        fontWeight: "bold",
        fontSize: "14px"
    });

    return (
        <div style={{ minHeight: "100vh", backgroundColor: "#0f172a" }}>

            {/* Navigation */}
            <nav
                style={{
                    display: "flex",
                    gap: "12px",
                    padding: "15px 24px",
                    backgroundColor: "#172554",
                    flexWrap: "wrap"
                }}
            >
                <button
                    style={navButtonStyle("dashboard")}
                    onClick={() => setActivePage("dashboard")}
                >
                    Dashboard
                </button>

                <button
                    style={navButtonStyle("analytics")}
                    onClick={() => setActivePage("analytics")}
                >
                    Analytics
                </button>

                <button
                    style={navButtonStyle("alarms")}
                    onClick={() => setActivePage("alarms")}
                >
                    Alarm Management
                </button>

                <button
                    style={navButtonStyle("machines")}
                    onClick={() => setActivePage("machines")}
                >
                    Machine Management
                </button>
            </nav>

            {/* Page Rendering */}
            {activePage === "dashboard" && <Dashboard />}

            {activePage === "analytics" && <Analytics />}

            {activePage === "alarms" && <Alarms />}

            {activePage === "machines" && <MachineManagement />}

        </div>
    );
}

export default App;
