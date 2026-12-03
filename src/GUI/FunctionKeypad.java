package GUI;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;




public class FunctionKeypad extends JPanel{
    private final ArrayList<Key> keys = new ArrayList<>();
    public FunctionKeypad(DisplayListenerPanel listener){
        this.setLayout(new GridLayout(4,6, 8, 8));
        for (int i = 24; i>0; i--) {
            keys.add(new Key(listener));
            keys.getLast().setBackground(new Color(100, 100, 100));
            keys.getLast().setForeground(Color.WHITE);
            this.add(keys.getLast());
        }
        keys.get(0).setText("x/x");
        keys.get(1).setText("x²");
        keys.get(2).setText("xˣ");
        keys.get(3).setText("logₓ");
        keys.get(4).setText("log");
        keys.get(5).setText("ln"); 
        keys.get(6).setText("!");
        keys.get(7).setText("xrootx");
        keys.get(8).setText("rootx");
        keys.get(9).setText("sin⁻¹");
        keys.get(10).setText("cos⁻¹");
        keys.get(11).setText("tan⁻¹");
        keys.get(12).setText("f(x)=");
        keys.get(13).setText("e");
        keys.get(14).setText("π");
        keys.get(15).setText("sin");
        keys.get(16).setText("cos");
        keys.get(17).setText("tan");
        keys.get(18).setText("x⁻¹");
        keys.get(19).setText("x");
        keys.get(20).setText("(");
        keys.get(21).setText(")");
        keys.get(22).setText("|x|"); 
        keys.get(23).setText("S<=>D");   
    }

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0 , getWidth(), getHeight());
        repaint();
    }

    public void setEqualColor(Color c){
        if(keys.get(19).getText().equals("="))
            keys.get(19).setBackground(c);
    }
}
