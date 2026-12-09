
package com.airquality;

import com.fazecast.jSerialComm.SerialPort;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class SerialManager {

    private SerialPort serialPort;
    private Thread readingThread;
    private volatile boolean running = false;

    public interface DataListener {
        void onDataReceived(int rawValue, double ppm);
        void onError(String message);
    }

    public boolean connect(String portName, DataListener listener) {

        serialPort = SerialPort.getCommPort(portName);
        serialPort.setBaudRate(9600);
        serialPort.setNumDataBits(8);
        serialPort.setNumStopBits(SerialPort.ONE_STOP_BIT);
        serialPort.setParity(SerialPort.NO_PARITY);

        if (!serialPort.openPort()) {
            listener.onError("Unable to open serial port: " + portName);
            return false;
        }

        running = true;

        readingThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(serialPort.getInputStream()))) {

                String line;

                while (running && (line = reader.readLine()) != null) {
                    String[] values = line.trim().split(",");

                    if (values.length == 2) {
                        int raw = Integer.parseInt(values[0].trim());
                        double ppm = Double.parseDouble(values[1].trim());

                        listener.onDataReceived(raw, ppm);
                    }
                }

            } catch (Exception e) {
                if (running) {
                    listener.onError("Serial reading error: " + e.getMessage());
                }
            }
        });

        readingThread.start();
        return true;
    }

    public void disconnect() {
        running = false;

        if (serialPort != null && serialPort.isOpen()) {
            serialPort.closePort();
        }
    }

    public static String[] getAvailablePorts() {
        SerialPort[] ports = SerialPort.getCommPorts();
        String[] names = new String[ports.length];

        for (int i = 0; i < ports.length; i++) {
            names[i] = ports[i].getSystemPortName();
        }

        return names;
    }
}
