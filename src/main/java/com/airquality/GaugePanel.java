
package com.airquality;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class GaugePanel extends JPanel {

    private double ppm = 0;
    private final double MAX_PPM = 1000.0;

    public GaugePanel() {
        setPreferredSize(new Dimension(400, 280));
        setBackground(new Color(30, 35, 45));
    }

    public void setPPM(double ppm) {
        this.ppm = Math.max(0, Math.min(ppm, MAX_PPM));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int centerX = getWidth() / 2;
        int centerY = 190;
        int radius = 125;

        // Gauge background segments
        g2.setStroke(new java.awt.BasicStroke(
            18, java.awt.BasicStroke.CAP_ROUND,
            java.awt.BasicStroke.JOIN_ROUND
        ));

        g2.setColor(new Color(46, 204, 113));
        g2.drawArc(centerX - radius, centerY - radius,
                   radius * 2, radius * 2, 180, -60);

        g2.setColor(new Color(241, 196, 15));
        g2.drawArc(centerX - radius, centerY - radius,
                   radius * 2, radius * 2, 120, -60);

        g2.setColor(new Color(231, 76, 60));
        g2.drawArc(centerX - radius, centerY - radius,
                   radius * 2, radius * 2, 60, -60);

        // Needle position
        double ratio = ppm / MAX_PPM;
        double angle = Math.PI - (Math.PI * ratio);

        int needleX = centerX + (int)(radius * 0.85 * Math.cos(angle));
        int needleY = centerY - (int)(radius * 0.85 * Math.sin(angle));

        g2.setColor(Color.WHITE);
        g2.setStroke(new java.awt.BasicStroke(4));
        g2.drawLine(centerX, centerY, needleX, needleY);

        // Center circle
        g2.setColor(Color.WHITE);
        g2.fillOval(centerX - 9, centerY - 9, 18, 18);

        // PPM value
        g2.setFont(new Font("Arial", Font.BOLD, 28));
        g2.drawString(String.format("%.2f", ppm),
                      centerX - 55, centerY + 45);

        g2.setFont(new Font("Arial", Font.PLAIN, 15));
        g2.drawString("Estimated PPM",
                      centerX - 52, centerY + 70);

        g2.dispose();
    }
}
