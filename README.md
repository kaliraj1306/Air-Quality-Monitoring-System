# Air Quality Monitoring System

## Project Overview
An Arduino-based air quality monitoring project using the MQ-135 gas sensor and a Java Swing desktop application.

## Features
- Real-time estimated sensor readings
- Speedometer-style PPM gauge
- Live graphical visualization
- Raw ADC value display
- Arduino serial communication
- Simulation mode for testing without hardware

## Technologies Used
- Java
- Java Swing
- Maven
- jSerialComm
- Arduino
- MQ-135 Sensor

## Project Structure
- `src/` – Java application source code
- `ArduinoCode/` – Arduino sketch
- `pom.xml` – Maven dependency configuration

## Running the Java Application
1. Clone or download this repository.
2. Import the project into Eclipse as an existing Maven project.
3. Allow Maven to download dependencies.
4. Run `Main.java`.
5. Click **Start Simulation** to test without hardware.

## Hardware Mode
Arduino Uno and MQ-135 hardware are required for actual sensor readings through serial communication.

## Important Note
Simulation values are generated for demonstration. MQ-135 readings are estimates and require suitable calibration; they should not be treated as verified CO2 measurements or official AQI values.
