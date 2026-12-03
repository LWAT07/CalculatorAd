package Old;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.*;


public class LFrame extends JFrame{
    JLabel closeButton;
    public LFrame(){
        super();
        this.setUndecorated(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(null);
        //this.setShape(new RoundRectangle2D.Double(0, 0, 500, 500, 20, 20));
        this.getRootPane().setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        this.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));

        closeButton = new JLabel("x");
        closeButton.setOpaque(true);
        closeButton.setBackground(Color.RED);
        closeButton.setHorizontalAlignment(SwingConstants.CENTER);
        closeButton.setFont(new Font("Arial", Font.PLAIN, 15));
        this.add(closeButton);
    } 
    @Override
    public void setVisible(boolean b){
        super.setVisible(true);
        closeButton.setBounds(this.getWidth()-42, 0, 40,40);
    }
}
