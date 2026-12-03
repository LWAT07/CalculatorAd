package GUI;

import java.awt.Rectangle;
import java.util.ArrayList;
import javax.swing.*;

public class DisplayPanel extends JPanel {

    //private MainFrame frame;
    private final ArrayList<JPanel> baseComponents;

    public DisplayPanel(/* MainFrame frame */) {
        //this.frame = frame;
        baseComponents = new ArrayList<>();
        baseComponents.add(new NumberPanel(this.getBounds()));
        //this.setBackground(Color.RED);
        this.setLayout(null);

        drawNewFractions();

    }

    private void drawNewFractions() {
        this.removeAll();
        for (JPanel comp : baseComponents) {
            this.add(comp);
        }
    }

    public void fractionButtonAction() {
        /*    int j = -1;
        for (int i = 0; i < baseComponents.size(); i++) {
            if (baseComponents.get(i).hasFocus()) {
                j = i;
                break;
            }
        } */
        //JPanel temp;
/*         if (j == -1) {
            temp = baseComponents.getLast();
        } else {
            temp = baseComponents.get(j);
        } */
        //FractionPanel frac = new FractionPanel(temp, new NumberPanel(this.getBounds()), this.getBounds());

        /*         if (j == -1) {
            baseComponents.set(baseComponents.size() - 1, frac);
        } else {
            baseComponents.set(j, frac);
        }
        drawNewFractions(); */
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        for (JPanel comp : baseComponents) {
            comp.setBounds(0, 0, width, height);
        }
    }

    public class NumberPanel extends JPanel {

        private final JTextField numberTextField;

        public NumberPanel(Rectangle rec) {
            numberTextField = new JTextField();
            this.add(numberTextField);
            this.setLayout(null);
            this.setBounds(rec);
        }

        @Override
        public void setBounds(int x, int y, int width, int height) {
            super.setBounds(x, y, width, height);
            numberTextField.setBounds(x, y, width, height);
        }
    }

    /*     public class FractionPanel extends JPanel {

        private JPanel numerator;
        private JPanel denominator;

        public FractionPanel(JPanel numerator, JPanel denominator, Rectangle rec) {
            this.numerator = numerator;
            this.denominator = denominator;
            this.setLayout(null);
            this.setBounds(rec);
            this.add(numerator);
            this.add(denominator);
        }

        @Override
        public void setBounds(int x, int y, int width, int height) {
            super.setBounds(x, y, width, height);
            numerator.setBounds(x, y, width, height / 2);
            denominator.setBounds(x, height / 2, width, height / 2);
        }
    } */

 /*     public class PowerPanel extends JPanel {

        private JPanel base;
        private JPanel exponent;

        public PowerPanel(JPanel base, JPanel exponent) {
            this.base = base;
            this.exponent = exponent;
        }
    } */
 /*    public static void main(String[] args) {
        JFrame f = new JFrame("TestFrame");
        f.setBounds(100, 100, 500, 500);
        f.setLayout(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        DisplayPanel dpa = new DisplayPanel();
        dpa.setBounds(10, 10, 400, 400);

        JButton fb = new JButton("/");
        fb.addActionListener(l -> {
            dpa.fractionButtonAction();
        });
        f.add(fb);

        f.add(dpa);

        f.setVisible(true);

        while (true) {
            dpa.setBounds(10, 10, f.getWidth() - 40, f.getHeight() - 110);
            fb.setBounds(10, f.getHeight() - 70, 40, 20);
        }

    } */
}
