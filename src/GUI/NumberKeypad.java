package GUI;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;




public class NumberKeypad extends JPanel{
    private final ArrayList<Key> keys = new ArrayList<>();
    public NumberKeypad(DisplayListenerPanel listener){
        this.setLayout(new GridLayout(4,5, 8, 8));
        for (int i = 20; i>0; i--) {
            keys.add(new Key(listener));
            keys.getLast().setBackground(new Color(100, 100, 100));
            keys.getLast().setForeground(Color.WHITE);
            this.add(keys.getLast());
        }
        keys.get(0).setText("7");
        keys.get(1).setText("8");
        keys.get(2).setText("9");
        keys.get(3).setText("⌫");
        keys.get(4).setText("AC");
        keys.get(5).setText("4"); 
        keys.get(6).setText("5");
        keys.get(7).setText("6");
        keys.get(8).setText("×");
        keys.get(9).setText("÷");
        keys.get(10).setText("1");
        keys.get(11).setText("2");
        keys.get(12).setText("3");
        keys.get(13).setText("+");
        keys.get(14).setText("-");
        keys.get(15).setText("0");
        keys.get(16).setText(",");
        keys.get(17).setText("×10ˣ");
        keys.get(18).setText("Ans");
        keys.get(19).setText("=");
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
        keys.get(19).setBackground(c);
    }

    public static void main(String[] args) {
        JFrame f = new JFrame();
        f.setBounds(50, 50, 600, 600);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        FunctionKeypad k  = new FunctionKeypad(new DisplayListenerPanel());
        k.setBackground(Color.DARK_GRAY);
        k.setEqualColor(new Color( 20, 20, 250));

        f.add(k);
        f.setVisible(true);
    } 

}
