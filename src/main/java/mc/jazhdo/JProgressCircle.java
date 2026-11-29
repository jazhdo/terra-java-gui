package mc.jazhdo;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

import javax.swing.JPanel;

public class JProgressCircle extends JPanel {
    private Color doneColor, leftColor;
    private double current;

    public JProgressCircle(Color doneColor, Color leftColor, double current) {
        this.doneColor = doneColor;
        this.leftColor = leftColor;
        this.current = current;
    }

    public void setDoneColor(Color doneColor) {
        this.doneColor = doneColor;
        repaint();
    }
    public void setLeftColor(Color leftColor) {
        this.leftColor = leftColor;
        repaint();
    }
    public void setCurrent(double current) {
        this.current = current;
        repaint();
    }

    public Color getDoneColor() {
        return doneColor;
    }
    public Color getLeftColor() {
        return leftColor;
    }
    public double getCurrent() {
        return current;
    }

    @Override 
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(leftColor);
        g2.fillOval(0, 0, getWidth(), getHeight());

        if (current > 0.0) {
            g2.setColor(doneColor);
            g2.fill(new Arc2D.Double(0.0, 0.0, (double) getWidth(), (double) getHeight(), -90.0, (360.0 * current), Arc2D.PIE));
        }

        g2.dispose();
    }
}
