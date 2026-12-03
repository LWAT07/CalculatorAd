package GUI;
import BackEnd.Constants;
import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

public class ToggleSwitch extends JToggleButton {
    private Color backgroundColor = Color.LIGHT_GRAY;
    private final Color borderColor = Color.DARK_GRAY; // Color for the edges

    public ToggleSwitch() {
        super();
        setPreferredSize(new Dimension(60, 30));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);

        addActionListener((ActionEvent e) -> {
            if (isSelected()) {
                backgroundColor = Constants.Colors.ARROW_COLOR_BUTTON; // Active color
            } else {
                backgroundColor = Color.LIGHT_GRAY; // Inactive color
            }
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill the parent background
        g2d.setColor(Constants.Colors.FUNCTION_COLOR_BUTTON);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Draw the border (outer edges) with rounded corners
        g2d.setColor(borderColor);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

        // Draw the toggle background (inner part) with rounded corners
        g2d.setColor(backgroundColor);
        g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 18, 18);

        // Draw the toggle circle
        int circleSize = getHeight() - 8;
        int circleX = isSelected() ? getWidth() - circleSize - 4 : 4;
        g2d.setColor(Color.WHITE);
        g2d.fillOval(circleX, 4, circleSize, circleSize);

        g2d.dispose();
        super.paintComponent(g);
    }
    public void updateColor(){
        if (isSelected()) {
            backgroundColor = Constants.Colors.ARROW_COLOR_BUTTON; // Active color
        } else {
            backgroundColor = Color.LIGHT_GRAY; // Inactive color
        }
        repaint();
    }
}