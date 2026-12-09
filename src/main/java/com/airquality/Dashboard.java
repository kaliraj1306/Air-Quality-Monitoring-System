
package com.airquality;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Random;

public class Dashboard extends JFrame {

    private GaugePanel gaugePanel;
    private GraphPanel graphPanel;

    private JLabel ppmLabel;
    private JLabel rawLabel;
    private JLabel statusLabel;
    private JLabel connectionLabel;

    private JComboBox<String> portCombo;
    private JButton connectButton;
    private JButton simulationButton;

    private SerialManager serialManager;
    private Timer simulationTimer;
    private Random random = new Random();

    private double simulatedPPM = 350;
    private boolean simulationRunning = false;
    private boolean arduinoConnected = false;

    public Dashboard() {

        setTitle("Air Quality Monitoring System");
        setSize(1100, 700);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        serialManager = new SerialManager();

        createDashboard();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopSimulation();
                serialManager.disconnect();
            }
        });
    }

    private void createDashboard() {

        Color background = new Color(22, 27, 38);
        Color panelColor = new Color(30, 35, 45);
        Color textColor = Color.WHITE;

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(background);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel heading = new JLabel(
            "AIR QUALITY MONITORING SYSTEM",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(textColor);
        mainPanel.add(heading, BorderLayout.NORTH);

        // Gauge and graph
        JPanel displayPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        displayPanel.setBackground(background);

        gaugePanel = new GaugePanel();
        graphPanel = new GraphPanel();

        displayPanel.add(gaugePanel);
        displayPanel.add(graphPanel);

        // Information panel
        JPanel infoPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        infoPanel.setBackground(background);

        ppmLabel = createInfoLabel("Estimated PPM: 0.00", textColor);
        rawLabel = createInfoLabel("Raw ADC: --", textColor);
        statusLabel = createInfoLabel("Status: Waiting", Color.LIGHT_GRAY);

        infoPanel.add(ppmLabel);
        infoPanel.add(rawLabel);
        infoPanel.add(statusLabel);

        // Connection controls
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        controlPanel.setBackground(panelColor);

        portCombo = new JComboBox<>();
        portCombo.setPreferredSize(new Dimension(110, 30));
        refreshPorts();

        JButton refreshButton = new JButton("Refresh Ports");
        connectButton = new JButton("Connect Arduino");
        simulationButton = new JButton("Start Simulation");

        connectionLabel = new JLabel("Disconnected");
        connectionLabel.setForeground(Color.ORANGE);

        refreshButton.addActionListener(e -> refreshPorts());

        connectButton.addActionListener(e -> connectArduino());

        simulationButton.addActionListener(e -> {
            if (simulationRunning) {
                stopSimulation();
            } else {
                startSimulation();
            }
        });

        controlPanel.add(new JLabel("COM Port:"));
        controlPanel.add(portCombo);
        controlPanel.add(refreshButton);
        controlPanel.add(connectButton);
        controlPanel.add(simulationButton);
        controlPanel.add(connectionLabel);

        // Bottom layout
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 10));
        bottomPanel.setBackground(background);
        bottomPanel.add(infoPanel, BorderLayout.NORTH);
        bottomPanel.add(controlPanel, BorderLayout.CENTER);

        mainPanel.add(displayPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JLabel createInfoLabel(String text, Color color) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(color);

        return label;
    }

    private void refreshPorts() {

        portCombo.removeAllItems();

        String[] ports = SerialManager.getAvailablePorts();

        for (String port : ports) {
            portCombo.addItem(port);
        }

        if (ports.length == 0) {
            portCombo.addItem("No ports found");
        }
    }

    private void connectArduino() {
    	
    	if (arduinoConnected) {
    	    disconnectArduino();
    	    return;
    	}

        if (simulationRunning) {
            stopSimulation();
        }

        String selectedPort = (String) portCombo.getSelectedItem();

        if (selectedPort == null ||
            selectedPort.equals("No ports found")) {

            JOptionPane.showMessageDialog(
                this,
                "No COM port available. Connect Arduino or use Simulation Mode."
            );

            return;
        }

        connectButton.setEnabled(false);
        connectionLabel.setText("Connecting...");

        boolean connected = serialManager.connect(
            selectedPort,
            new SerialManager.DataListener() {

                @Override
                public void onDataReceived(int rawValue, double ppm) {

                    SwingUtilities.invokeLater(() -> {
                        updateDashboard(rawValue, ppm);
                    });
                }

                @Override
                public void onError(String message) {

                    SwingUtilities.invokeLater(() -> {
                        connectionLabel.setText("Connection error");
                        connectButton.setEnabled(true);

                        JOptionPane.showMessageDialog(
                            Dashboard.this, message
                        );
                    });
                }
            }
        );

        if (connected) {
            connectionLabel.setText("Arduino Connected");
            connectionLabel.setForeground(Color.GREEN);
            arduinoConnected = true;
            connectButton.setText("Disconnect");

        } else {
            connectionLabel.setText("Connection Failed");
            connectButton.setEnabled(true);
        }
    }

    private void disconnectArduino() {
    	
    	arduinoConnected = false;

        serialManager.disconnect();

        connectionLabel.setText("Disconnected");
        connectionLabel.setForeground(Color.ORANGE);

        connectButton.setText("Connect Arduino");
        connectButton.setEnabled(true);

        // Recreate the button action
        
    }

    private void startSimulation() {

        serialManager.disconnect();

        connectButton.setText("Connect Arduino");
        connectButton.setEnabled(true);

        connectionLabel.setText("Simulation Mode");
        connectionLabel.setForeground(Color.CYAN);

        simulationRunning = true;
        simulationButton.setText("Stop Simulation");

        simulationTimer = new Timer(1000, e -> {

            simulatedPPM += random.nextDouble() * 50 - 25;

            simulatedPPM = Math.max(
                100, Math.min(simulatedPPM, 900)
            );

            int simulatedRaw = random.nextInt(1024);

            updateDashboard(simulatedRaw, simulatedPPM);
        });

        simulationTimer.start();
    }

    private void stopSimulation() {

        if (simulationTimer != null) {
            simulationTimer.stop();
        }

        simulationRunning = false;
        simulationButton.setText("Start Simulation");

        connectionLabel.setText("Disconnected");
        connectionLabel.setForeground(Color.ORANGE);
    }

    private void updateDashboard(int rawValue, double ppm) {

        ppmLabel.setText(
            String.format("Estimated PPM: %.2f", ppm)
        );

        rawLabel.setText("Raw ADC: " + rawValue);

        gaugePanel.setPPM(ppm);
        graphPanel.addReading(ppm);

        // Provisional display categories only
        if (ppm < 400) {
            statusLabel.setText("Status: Low");
            statusLabel.setForeground(new Color(46, 204, 113));
        } else if (ppm < 700) {
            statusLabel.setText("Status: Moderate");
            statusLabel.setForeground(new Color(241, 196, 15));
        } else {
            statusLabel.setText("Status: High");
            statusLabel.setForeground(new Color(231, 76, 60));
        }
    }
}
