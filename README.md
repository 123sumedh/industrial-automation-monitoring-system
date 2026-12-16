# Industrial Automation Monitoring System

A full-stack industrial monitoring prototype built with **Java Spring Boot, React, Python, OPC UA, WebSocket/STOMP and MySQL**. The application simulates a conveyor machine, collects sensor values, displays live readings, stores historical data and provides basic motor commands and alarm monitoring.

> **Project scope:** This is a software prototype. A Python `asyncua` server simulates the machine and its sensors. It has not been connected to a physical PLC, motor or factory equipment.

## Dashboard Preview
<img width="1906" height="1070" alt="image" src="https://github.com/user-attachments/assets/a70d2ff6-43d5-4ca1-aee3-d86d8c973953" />


The dashboard screenshot shows live temperature, pressure and voltage readings, along with the motor control panel. Motor speed feedback is not currently displayed reliably in the dashboard; this is a known limitation.

## Features

- **Machine management:** register, view, update and delete machine records; configure OPC UA connection details.
- **OPC UA communication:** Java backend connects to a Python OPC UA simulator using Eclipse Milo.
- **Sensor monitoring:** simulator exposes temperature, pressure, motor speed, voltage, motor status and emergency status.
- **Real-time updates:** backend publishes sensor updates to the React application using WebSocket and STOMP.
- **Motor command simulation:** send start, stop and speed-setpoint commands through REST APIs and OPC UA writes.
- **Alarm management:** track high-temperature, high-pressure and emergency alarms, including active and cleared states.
- **Historical analytics:** persist sensor readings and view historical trends with date filters and charts.
- **MySQL persistence:** store machine details, sensor mappings, readings and alarm records.

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React, JavaScript, Material UI, Axios |
| Charts | Recharts |
| Backend | Java, Spring Boot |
| Database access | Spring Data JPA, Hibernate |
| Database | MySQL |
| Industrial communication | OPC UA, Eclipse Milo |
| OPC UA simulator | Python, `asyncua` |
| Real-time messaging | WebSocket, STOMP |
| Development tools | IntelliJ IDEA, VS Code, MySQL Workbench |

## Architecture

```text
Python OPC UA Simulator (asyncua)
        |
        | OPC UA TCP
        v
Java Spring Boot Backend (Eclipse Milo client)
        |
        +------ MySQL
        |       - machines
        |       - machine_sensors
        |       - sensor_readings
        |       - alarms
        |
        +------ WebSocket / STOMP
                    |
                    v
              React Frontend
              - Dashboard
              - Analytics
              - Alarm Management
              - Machine Management
```

### Sensor data flow

1. The Python simulator generates changing sensor values and exposes them as OPC UA nodes.
2. The Spring Boot application connects to the configured OPC UA endpoint.
3. Eclipse Milo reads values and subscribes to the configured sensor nodes.
4. The backend processes readings, evaluates alarm conditions and persists historical data.
5. The backend publishes live updates to machine-specific STOMP topics.
6. The React frontend receives the messages and updates the dashboard.

### Motor command flow

1. An operator chooses a speed and clicks Start or Stop in the React interface.
2. React calls the Spring Boot motor REST endpoint.
3. The backend writes the command or speed setpoint to the corresponding OPC UA node.
4. The Python simulator processes the command and updates its simulated motor status and speed.

## OPC UA Simulator Nodes

The simulator uses namespace URI `http://industrialautomation.local`. The namespace index shown in the local setup is `2`; namespace indexes can differ between servers, so verify the index when connecting to another OPC UA server.

| Variable | Node ID in current simulator | Type |
|---|---|---|
| Temperature | `ns=2;i=2` | Double |
| Pressure | `ns=2;i=3` | Double |
| MotorSpeed | `ns=2;i=4` | Int32 |
| Voltage | `ns=2;i=5` | Double |
| MotorStatus | `ns=2;i=6` | Boolean |
| EmergencyStatus | `ns=2;i=7` | Boolean |
| StartCommand | `ns=2;i=8` | Boolean |
| StopCommand | `ns=2;i=9` | Boolean |
| SpeedSetpoint | `ns=2;i=10` | Int32 |

Default local OPC UA endpoint:

```text
opc.tcp://127.0.0.1:4840/industrial/server/
```

## Alarm Conditions

| Condition | Alarm type | Severity | Clearing condition |
|---|---|---|---|
| Temperature above 85°C | `HIGH_TEMPERATURE` | HIGH | Temperature at or below 83°C |
| Pressure above 8 bar | `HIGH_PRESSURE` | HIGH | Pressure at or below 7.5 bar |
| Emergency status is true | `EMERGENCY` | CRITICAL | Emergency status becomes false |

Separate activation and clearing thresholds (hysteresis) help avoid repeated alarm toggling around a single threshold.
<img width="1915" height="1092" alt="image" src="https://github.com/user-attachments/assets/2c3f0dbe-36e9-41a6-9e35-297318cf26e8" />

## Getting Started

### Prerequisites

Install the following before running the application:

- Java JDK (the project was developed with Java 21; use the Java version configured in your Maven project)
- Maven or the included Maven Wrapper
- Python 3
- Node.js and npm
- MySQL Server and MySQL Workbench (optional)
- IntelliJ IDEA and VS Code (recommended)

### 1. Clone the repository

```bash
git clone https://github.com/<YOUR_GITHUB_USERNAME>/industrial-automation-monitoring-system.git
cd industrial-automation-monitoring-system
```

### 2. Create the MySQL database

```sql
CREATE DATABASE industrial_automation;
```

Configure the backend database connection in your local Spring Boot configuration. Example only—replace the username and password with your own local MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/industrial_automation
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Do not commit real database passwords or other credentials to GitHub. Keep local secrets out of version control.

### 3. Start the Python OPC UA simulator

Open a terminal in the simulator folder. Create and activate a virtual environment if one is not already present, then install the dependency:

```bash
python -m venv venv
```

Windows PowerShell:

```powershell
.\venv\Scripts\Activate.ps1
pip install asyncua
```

Start the simulator:

```powershell
python opcua_server.py
```

The server should report that the OPC UA server is running and show its endpoint. If your project uses a different simulator folder or dependency file, follow that folder's setup.

### 4. Start the Spring Boot backend

Open the backend project in IntelliJ IDEA and run `IndustrialAutomationApplication.java`.

Alternatively, from the backend directory, use the Maven Wrapper if it is included:

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

The backend is configured for `http://localhost:8080`. Ensure the machine record in MySQL has the correct OPC UA endpoint and is enabled for OPC UA before expecting a connection.

### 5. Start the React frontend

Open a terminal in the frontend directory:

```bash
npm install
npm run dev
```

Open the Vite URL shown in the terminal, normally:

```text
http://localhost:5173
```

### Startup order

1. Start MySQL.
2. Start the Python OPC UA simulator.
3. Start the Spring Boot backend.
4. Start the React frontend.

## Main API Endpoints

The following endpoints are implemented in the application:

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/machines` | List machines |
| `POST` | `/api/machines` | Register a machine |
| `GET` | `/api/machines/{id}` | Get a machine by ID |
| `PUT` | `/api/machines/{id}` | Update a machine |
| `DELETE` | `/api/machines/{id}` | Delete a machine |
| `POST` | `/api/motor/start` | Send simulated motor start command |
| `POST` | `/api/motor/stop` | Send simulated motor stop command |
| `PUT` | `/api/motor/speed?value=1000` | Set simulated motor speed |
| `GET` | `/api/alarms` | Retrieve alarm records |
| `GET` | `/api/alarms/active` | Retrieve active alarms |
| `GET` | `/api/analytics/history/range` | Retrieve historical readings for a date range |

WebSocket endpoint: `ws://localhost:8080/ws`  
Sensor topic for machine 1: `/topic/machines/1/sensors`  
Alarm topic: `/topic/alarms`

## Database Tables

The local MySQL schema includes these main tables:

- `machines` — machine identity and OPC UA configuration.
- `machine_sensors` — sensor-to-machine mappings, NodeIds, data types and units.
- `sensor_readings` — historical sensor values and timestamps.
- `alarms` — alarm type, message, severity, active state and timestamps.

## Current Scope and Known Limitations

- The OPC UA device is simulated in Python; no physical PLC or production machine is connected.
- The current backend connection/subscription workflow is configured around the first enabled OPC UA machine. Independent simultaneous connections for multiple machines are not yet implemented.
- Motor commands operate on the simulator only. They have not been validated against a physical motor or drive.
- MotorSpeed and MotorStatus dashboard feedback has a known display/subscription limitation and may not appear consistently, even though the simulator exposes those OPC UA variables.
- Reconnection was manually tested by restarting the simulator and observing a successful backend connection after restart. A production-grade retry/backoff and connection-health strategy remains future work.
- Authentication, authorization, deployment hardening, industrial network security and safety-rated control are outside the current prototype scope.

## Future Improvements

- Integrate with a physical PLC or industrial OPC UA server.
- Add independent multi-machine OPC UA client connections.
- Improve reconnection handling, health monitoring and logging.
- Resolve all sensor feedback display issues.
- Add authentication and role-based access control.
- Add automated backend, frontend and OPC UA integration tests.
- Add deployment configuration and production security hardening.

## Testing Performed

The local prototype was manually tested for:

- Python OPC UA server startup and Java client connection.
- Live temperature, pressure and voltage updates.
- Simulated motor Start and Stop commands.
- Machine registration and status display.
- Historical analytics and date filtering.
- MySQL persistence of machine, sensor and reading records.
- OPC UA server disconnection and subsequent reconnection after restarting the simulator.
- Alarm generation; automatic clearing should be rechecked after restoring the normal simulator temperature behavior.

## Repository Structure

The exact folder names may differ in your local project. A suggested layout is:

```text
industrial-automation-monitoring-system/
├── backend/                 # Spring Boot application
│   ├── src/
│   ├── pom.xml
│   └── ...
├── frontend/                # React + Vite application
│   ├── src/
│   ├── package.json
│   └── ...
├── opcua-simulator/         # Python asyncua server
│   ├── opcua_server.py
│   └── requirements.txt
├── assets/
│   └── dashboard.webp
└── README.md
```

## Author

**Your Name**  
Sumedh S K 

This project was developed as a learning prototype to explore the integration of backend software engineering with industrial communication and monitoring concepts.
