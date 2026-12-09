
package com.airquality;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

public class GraphPanel extends JPanel {

    private final List<Double> readings = new ArrayList<>();
    private static final int MAX_POINTS = 50;
    private static final double MAX_PPM = 1000.0;

    public GraphPanel() {
        setPreferredSize(new Dimension(600, 280));
        setBackground(new Color(30, 35, 45));
    }

    public synchronized void addReading(double ppm) {

        readings.add(Math.max(0, Math.min(ppm, MAX_PPM)));

        if (readings.size() > MAX_POINTS) {
            readings.remove(0);
        }

        repaint();
    }

    @Override
    protected synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int left = 60;
        int top = 35;
        int right = getWidth() - 25;
        int bottom = getHeight() - 45;

        int width = right - left;
        int height = bottom - top;

        // Graph title
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 17));
        g2.drawString("Live Air Quality Graph", left, 23);

        // Grid lines and Y-axis labels
        g2.setFont(new Font("Arial", Font.PLAIN, 11));

        for (int i = 0; i <= 5; i++) {

            int y = bottom - (i * height / 5);
            int value = i * 200;

            g2.setColor(new Color(65, 72, 85));
            g2.drawLine(left, y, right, y);

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawString(String.valueOf(value), 20, y + 5);
        }

        // Axis labels
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("PPM", 20, top - 10);
        g2.drawString("Recent readings", left + width / 2 - 45,
                      getHeight() - 12);

        // Draw graph line
        if (readings.size() > 1) {

            g2.setColor(new Color(46, 204, 113));
            g2.setStroke(new java.awt.BasicStroke(2.5f));

            for (int i = 1; i < readings.size(); i++) {

                int x1 = left + (i - 1) * width / (MAX_POINTS - 1);
                int x2 = left + i * width / (MAX_POINTS - 1);

                int y1 = bottom -
                    (int)(readings.get(i - 1) / MAX_PPM * height);

                int y2 = bottom -
                    (int)(readings.get(i) / MAX_PPM * height);

                g2.drawLine(x1, y1, x2, y2);
            }
        }

        g2.dispose();
    }
}
