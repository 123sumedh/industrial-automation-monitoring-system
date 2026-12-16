
import asyncio
import random
import logging

from asyncua import Server, ua


# ==========================================
# 1. CONFIGURATION
# ==========================================

logging.basicConfig(level=logging.WARNING)

logger = logging.getLogger(__name__)

ENDPOINT = "opc.tcp://127.0.0.1:4840/industrial/server/"

NAMESPACE_URI = "http://industrialautomation.local"

MIN_TEMPERATURE = 25.0
MAX_TEMPERATURE = 95.0

MIN_PRESSURE = 1.0
MAX_PRESSURE = 10.0

MIN_SPEED = 1
MAX_SPEED = 1450

UPDATE_INTERVAL = 1


async def main():

    # ==========================================
    # 2. INITIALIZE OPC UA SERVER
    # ==========================================

    server = Server()

    await server.init()

    server.set_endpoint(ENDPOINT)

    idx = await server.register_namespace(NAMESPACE_URI)

    # ==========================================
    # 3. CREATE INDUSTRIAL MACHINE
    # ==========================================

    machine = await server.nodes.objects.add_object(
        idx, "ConveyorMachine"
    )

    # ==========================================
    # 4. CREATE SENSOR VARIABLES
    # ==========================================

    temperature = await machine.add_variable(
        idx, "Temperature", 65.0, ua.VariantType.Double
    )

    pressure = await machine.add_variable(
        idx, "Pressure", 5.5, ua.VariantType.Double
    )

    motor_speed = await machine.add_variable(
        idx, "MotorSpeed", 0, ua.VariantType.Int32
    )

    voltage = await machine.add_variable(
        idx, "Voltage", 230.0, ua.VariantType.Double
    )

    motor_status = await machine.add_variable(
        idx, "MotorStatus", False, ua.VariantType.Boolean
    )

    emergency_status = await machine.add_variable(
        idx, "EmergencyStatus", False, ua.VariantType.Boolean
    )

    # ==========================================
    # 5. CREATE CONTROL COMMAND VARIABLES
    # ==========================================

    start_command = await machine.add_variable(
        idx, "StartCommand", False, ua.VariantType.Boolean
    )

    stop_command = await machine.add_variable(
        idx, "StopCommand", False, ua.VariantType.Boolean
    )

    speed_setpoint = await machine.add_variable(
        idx, "SpeedSetpoint", 1450, ua.VariantType.Int32
    )

    # ==========================================
    # 6. SET WRITE PERMISSIONS
    # ==========================================

    await start_command.set_writable()

    await stop_command.set_writable()

    await speed_setpoint.set_writable()

    # Writable for local simulation/testing only
    await emergency_status.set_writable()

    # ==========================================
    # 7. DISPLAY SERVER INFORMATION
    # ==========================================

    print("\n========================================")
    print("       INDUSTRIAL OPC UA SERVER")
    print("========================================")

    print("Endpoint:", ENDPOINT)

    print("Namespace URI:", NAMESPACE_URI)

    print("Namespace Index:", idx)

    print("\nRegistered Variables:")

    variables = {
        "Temperature": temperature,
        "Pressure": pressure,
        "MotorSpeed": motor_speed,
        "Voltage": voltage,
        "MotorStatus": motor_status,
        "EmergencyStatus": emergency_status,
        "StartCommand": start_command,
        "StopCommand": stop_command,
        "SpeedSetpoint": speed_setpoint
    }

    for name, node in variables.items():
        print(f"{name}: {node.nodeid}")

    # ==========================================
    # 8. INITIAL MACHINE STATE
    # ==========================================

    running = False

    previous_message = None

    # ==========================================
    # 9. START SERVER
    # ==========================================

    async with server:

        print("\nOPC UA SERVER RUNNING")
        print("Waiting for client commands...\n")

        try:

            while True:

                # ==================================
                # 10. READ CONTROL COMMANDS
                # ==================================

                emergency = await emergency_status.get_value()

                start = await start_command.get_value()

                stop = await stop_command.get_value()

                target = await speed_setpoint.get_value()

                # ==================================
                # 11. PROCESS EMERGENCY
                # ==================================

                if emergency:

                    running = False

                    if start:
                        await start_command.write_value(False)

                    if stop:
                        await stop_command.write_value(False)

                # ==================================
                # 12. PROCESS STOP COMMAND
                # ==================================

                elif stop:

                    running = False

                    await stop_command.write_value(False)

                    # Clear simultaneous start request
                    if start:
                        await start_command.write_value(False)

                # ==================================
                # 13. PROCESS START COMMAND
                # ==================================

                elif start:

                    await start_command.write_value(False)

                    if MIN_SPEED <= target <= MAX_SPEED:

                        running = True

                    else:

                        running = False

                        print("INVALID SPEED SETPOINT!")

                # ==================================
                # 14. VALIDATE RUNNING STATE
                # ==================================

                if emergency:
                    running = False

                if running and not (MIN_SPEED <= target <= MAX_SPEED):

                    running = False

                    print("MOTOR STOPPED: Invalid speed setpoint")

                # ==================================
                # 15. GENERATE TEMPERATURE
                # ==================================

                current_temp = await temperature.get_value()

                if current_temp > 80.0:
                    current_temp-= random.uniform(0.5,1.0)
                else:
                    
                    current_temp += random.uniform(-0.5, 0.8)    

                current_temp = max(
                    MIN_TEMPERATURE,
                    min(MAX_TEMPERATURE, current_temp)
                )


                await temperature.write_value(
                    round(current_temp, 2)
                )

                # ==================================
                # 16. GENERATE PRESSURE
                # ==================================

                current_pressure = await pressure.get_value()

                current_pressure += random.uniform(-0.1, 0.1)

                current_pressure = max(
                    MIN_PRESSURE,
                    min(MAX_PRESSURE, current_pressure)
                )

                await pressure.write_value(
                    round(current_pressure, 2)
                )

                # ==================================
                # 17. UPDATE MOTOR SPEED
                # ==================================

                current_rpm = target if running else 0

                await motor_speed.write_value(
                    ua.Variant(
                        current_rpm,
                        ua.VariantType.Int32
                    )
                )

                # ==================================
                # 18. UPDATE MOTOR STATUS
                # ==================================

                await motor_status.write_value(
                    ua.Variant(
                        running,
                        ua.VariantType.Boolean
                    )
                )

                # ==================================
                # 19. GENERATE VOLTAGE
                # ==================================

                current_voltage = round(
                    random.uniform(228, 232), 2
                )

                await voltage.write_value(current_voltage)

                # ==================================
                # 20. DISPLAY MACHINE DATA
                # ==================================

                status_message = (
                    "RUNNING" if running else "STOPPED"
                )

                current_message = (
                    running,
                    emergency,
                    current_rpm
                )

                if current_message != previous_message:

                    print("\nMACHINE STATE CHANGED")
                    print("Motor Status:", status_message)
                    print("Motor Speed:", current_rpm, "RPM")
                    print("Emergency:", emergency)

                    previous_message = current_message

                print(
                    f"Temperature: {current_temp:.2f} C | "
                    f"Pressure: {current_pressure:.2f} bar | "
                    f"Voltage: {current_voltage:.2f} V | "
                    f"Motor: {status_message} | "
                    f"Speed: {current_rpm} RPM"
                )

                await asyncio.sleep(UPDATE_INTERVAL)

        except asyncio.CancelledError:

            print("\nOPC UA SERVER STOPPING...")

            raise

        finally:

            print("OPC UA SERVER STOPPED")


# ==========================================
# 21. APPLICATION ENTRY POINT
# ==========================================

if __name__ == "__main__":

    try:

        asyncio.run(main())

    except KeyboardInterrupt:

        print("\nServer stopped by user.")


