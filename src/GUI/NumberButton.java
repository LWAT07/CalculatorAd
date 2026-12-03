package GUI;

import BackEnd.Constants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseListener;
import javax.swing.BorderFactory;


public class NumberButton extends javax.swing.JButton{
    private Color oldColor;
    public NumberButton(String text){
        super();
        this.setText(text);
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        this.setBackground(Constants.Colors.BUTTON_DEFAULT_COLOR);
        if(text.trim().equals("="))
            this.setBackground(Constants.Colors.BLUE_BUTTON_COLOR);
        this.setOpaque(false);
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setFocusPainted(false);
        this.setVerticalAlignment(CENTER);
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                setBackgroundTemp(addToColor(getBackground(), 50));
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                setBackgroundTemp(oldColor);
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
            }
        });
    }
    protected int radius = 20;


    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background color
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // Draw text
/*         g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent()) / 2 - 2;
        g2.drawString(getText(), x, y); */

        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(1));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Border color
        //g2.setColor(getForeground());
        g2.setColor(Constants.Colors.BORDER_COLOR);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, 40);
    }

    @Override
    public final void setBackground(Color bg){
        oldColor = bg;
        super.setBackground(bg);
    }

    public void setBackgroundTemp(Color bg){
        super.setBackground(bg);
    }

    public void updateTextSize(){
        radius = (int)(Constants.Sizes.BUTTON_RADIUS*this.getHeight());
        double coef = 1.4/this.getText().length();
        if(this.getHeight()<this.getWidth()*coef)
            this.setFont(new Font(Constants.FONT_NAME, Font.PLAIN, (int)(this.getHeight()*0.6)));
        else
            this.setFont(new Font(Constants.FONT_NAME, Font.PLAIN, (int)(this.getWidth()*coef*0.6)));
    }
    public void setRadius(int radius){
        this.radius = radius;
    }
    private int toByte(int num){
        return num<0?0:num>255?255:num;
    }
    private Color addToColor(Color c, int i){
        if(c.equals(Color.WHITE)){
            i*=-1;
        }
        return new Color(
            toByte(c.getRed()+i),
            toByte(c.getGreen()+i),
            toByte(c.getBlue()+i)
        );
    }
}


