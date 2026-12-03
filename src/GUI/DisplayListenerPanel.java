package GUI;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.io.IOError;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class DisplayListenerPanel extends JPanel {
    private ArrayList<Field> alFields = new ArrayList<>();

    public void pressButton(String s) {
        System.out.println("Hello World " + s);
    }

    public void addField(Field f) {
        alFields.add(f);
    }

    @Override
    public void paintComponent(Graphics g) {
        for (Field f : alFields) {
            f.draw(g);
        }
    }

    public class Field {
        Dimension dimension;
        ArrayList<Field> children;

        public void draw(Graphics g) {
            for (Field c : children) {
                c.draw(g);
            }
        }

        public Dimension getChildDimension(int index)         {
            return children.get(index).getDimension();
        }

        public Dimension getDimension() {
            return dimension;
        }

        public void setDimension(Dimension dimension) {
            this.dimension = dimension;
        }
    }

    public class BasicText extends Field {
        String text = "moin";

        @Override
        public void draw(Graphics g) {
            g.setColor(Color.BLACK);
            FontMetrics fm = g.getFontMetrics();
            while (fm.stringWidth(text) > getDimension().getWidth() * 3 / 4) {
                fm = g.getFontMetrics();
                g.setFont(new Font(g.getFont().getName(), g.getFont().getStyle(), g.getFont().getSize() - 1));
            }
            g.setColor(getForeground());
            g.drawString(text, (int) (getDimension().getWidth() / 2 - fm.stringWidth(text) / 2),
                    (int) (getDimension().getHeight() / 2 + fm.getHeight() / 4));
        }

        public void setText(String text) {
            this.text = text;
        }

    }

    public static void main(String[] args) {
        JFrame f = new JFrame();
        f.setBounds(50, 50, 612, 636);
        f.setLayout(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        DisplayListenerPanel dlp = new DisplayListenerPanel();
        dlp.setBounds(0, 0, 600, 200);
        dlp.addField(dlp.new BasicText());
        System.out.println("Hello world");

        FunctionKeypad k = new FunctionKeypad(dlp);
        k.setBackground(Color.DARK_GRAY);
        k.setEqualColor(new Color(20, 20, 250));
        k.setBounds(0, 200, 600, 200);

        NumberKeypad k2 = new NumberKeypad(dlp);
        k2.setBackground(Color.DARK_GRAY);
        k2.setEqualColor(new Color(20, 20, 250));
        k2.setBounds(0, 400, 600, 200);

        f.add(dlp);
        f.add(k);
        f.add(k2);
        f.setVisible(true);
    }
}
