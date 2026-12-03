package GUI;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseListener;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.JButton;

public class Key extends JButton {
    private Color tempColor = Color.BLACK;
    private int hoverColor = 20;
    private int clickColor = 50;

    public Key(DisplayListenerPanel li) {
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                tempColor = addToColor(getBackground(), clickColor);
                repaint();
                ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
                executorService.schedule(() -> {
                    tempColor = Color.BLACK;
                    repaint();
                }, 100, TimeUnit.MILLISECONDS);
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                tempColor = addToColor(getBackground(), clickColor);
                repaint();
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                tempColor = Color.BLACK;
                repaint();
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                tempColor = addToColor(getBackground(), hoverColor);
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                tempColor = Color.BLACK;
                repaint();
            }
        });
        addActionListener(l -> {
            li.pressButton(getText());
        });

    }

    @Override
    public void paintComponent(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight() / 3, getHeight() / 3);
        g.setColor(tempColor.equals(Color.BLACK) ? getBackground() : tempColor);
        g.fillRoundRect(1, 1, getWidth()-2, getHeight()-2, (getHeight()-3) / 3, (getHeight()-3) / 3);
        g.setColor(Color.BLACK);
        Graphics2D g2 = (Graphics2D) g;        
        g2.setStroke(new BasicStroke(1));

        // extra cases
        boolean drawText = true;
        switch (getText()) {
            case "⌫" ->
                g.setFont(new Font("Default", Font.BOLD, (int) (getHeight() * 0.6)));
            case "rootx" -> {
                g.setColor(getForeground());
                Graphics2D g22 = (Graphics2D)g;    
                int sizeRoot = Math.min(getHeight(), getWidth());
                int yOffset = (getHeight()-sizeRoot)/2;
                int xOffset = (getWidth()-sizeRoot)/2;
                g22.setStroke(new BasicStroke(sizeRoot/18));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.2*sizeRoot+yOffset), (int)(0.8*sizeRoot+xOffset), (int)(0.2*sizeRoot+yOffset));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.2*sizeRoot+yOffset), (int)(0.3*sizeRoot+xOffset), (int)(0.8*sizeRoot+yOffset));
                g.drawLine((int)(0.2*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset), (int)(0.3*sizeRoot+xOffset), (int)(0.8*sizeRoot+yOffset));
                g.drawLine((int)(0.5*sizeRoot+xOffset), (int)(0.4*sizeRoot+yOffset), (int)(0.7*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset));
                g.drawLine((int)(0.5*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset), (int)(0.7*sizeRoot+xOffset), (int)(0.4*sizeRoot+yOffset));
                drawText = false;
            }

            case "xrootx" -> {
                g.setColor(getForeground());
                Graphics2D g22 = (Graphics2D)g;
                int sizeRoot = Math.min(getHeight(), getWidth());
                int yOffset = (getHeight()-sizeRoot)/2;
                int xOffset = (getWidth()-sizeRoot)/2;
                g22.setStroke(new BasicStroke(sizeRoot/18));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.2*sizeRoot+yOffset), (int)(0.8*sizeRoot+xOffset), (int)(0.2*sizeRoot+yOffset));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.2*sizeRoot+yOffset), (int)(0.3*sizeRoot+xOffset), (int)(0.8*sizeRoot+yOffset));
                g.drawLine((int)(0.2*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset), (int)(0.3*sizeRoot+xOffset), (int)(0.8*sizeRoot+yOffset));
                g.drawLine((int)(0.5*sizeRoot+xOffset), (int)(0.4*sizeRoot+yOffset), (int)(0.7*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset));
                g.drawLine((int)(0.5*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset), (int)(0.7*sizeRoot+xOffset), (int)(0.4*sizeRoot+yOffset));
                g.drawLine((int)(0.15*sizeRoot+xOffset), (int)(0.35*sizeRoot+yOffset), (int)(0.25*sizeRoot+xOffset), (int)(0.45*sizeRoot+yOffset));
                g.drawLine((int)(0.15*sizeRoot+xOffset), (int)(0.45*sizeRoot+yOffset), (int)(0.25*sizeRoot+xOffset), (int)(0.35*sizeRoot+yOffset));
                drawText = false;
            }

            case "x/x"->{
                g.setColor(getForeground());
                Graphics2D g22 = (Graphics2D)g;
                int sizeRoot = Math.min(getHeight(), getWidth());
                int yOffset = (getHeight()-sizeRoot)/2;
                int xOffset = (getWidth()-sizeRoot)/2;
                g22.setStroke(new BasicStroke(sizeRoot/18));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.15*sizeRoot+yOffset), (int)(0.6*sizeRoot+xOffset), (int)(0.4*sizeRoot+yOffset));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.4*sizeRoot+yOffset), (int)(0.6*sizeRoot+xOffset), (int)(0.15*sizeRoot+yOffset));
                g.drawLine((int)(0.2*sizeRoot+xOffset), (int)(0.5*sizeRoot+yOffset), (int)(0.8*sizeRoot+xOffset), (int)(0.5*sizeRoot+yOffset));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset), (int)(0.6*sizeRoot+xOffset), (int)(0.85*sizeRoot+yOffset));
                g.drawLine((int)(0.4*sizeRoot+xOffset), (int)(0.85*sizeRoot+yOffset), (int)(0.6*sizeRoot+xOffset), (int)(0.6*sizeRoot+yOffset));
                drawText = false;
            }

            default -> g.setFont(new Font("Calibri", Font.BOLD, (int) (getHeight() * 0.6)));
        }

        FontMetrics fm = g.getFontMetrics();
        while (fm.stringWidth(getText()) > getWidth() * 3 / 4) {
            fm = g.getFontMetrics();
            g.setFont(new Font(g.getFont().getName(), g.getFont().getStyle(), g.getFont().getSize() - 1));
        }
        g.setColor(getForeground());
        if(drawText)
            g.drawString(getText(), getWidth() / 2 - fm.stringWidth(getText()) / 2, getHeight() / 2 + fm.getHeight() / 4);
        g2.dispose();
        super.paintComponent(g);
    }

    private Color addToColor(Color c, int i) {
        if (c.equals(Color.WHITE)) {
            i *= -1;
        }
        return new Color(
                toByte(c.getRed() + i),
                toByte(c.getGreen() + i),
                toByte(c.getBlue() + i));
    }

    private int toByte(int num) {
        return num < 0 ? 0 : num > 255 ? 255 : num;
    }
}
