package Old;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.JComponent;

public class Drawtester extends JComponent {

    public String leftPart;
    public String rightPart;
    public long min;
    public long max;
    public double precision;
    public ArrayList<Double> solutions;
    public ArrayList<Integer> correctSolutions;
    public ArrayList<Integer> incorrectSolutions;

    public Drawtester(String equationToSolve, long min, long max, double precision) {
        super();
        this.min = min;
        this.max = max;
        this.precision = precision;
        solutions = new ArrayList<>();
        correctSolutions = new ArrayList<>();
        incorrectSolutions = new ArrayList<>();
        int counter = 0;
        int equalPosition = 0;
        if (!equationToSolve.contains("x")) {
            throw new IllegalArgumentException("Equation has no variable x");
        }
        for (int i = 0; i < equationToSolve.length(); i++) {
            if (equationToSolve.charAt(i) == '=') {
                counter++;
                equalPosition = i;
            }
        }
        if (counter == 0) {
            throw new IllegalArgumentException("Equation has no = ");
        } else if (counter > 1) {
            throw new IllegalArgumentException("Equation has more = signs");
        }
        leftPart = equationToSolve.substring(0, equalPosition);
        rightPart = equationToSolve.substring(equalPosition + 1, equationToSolve.length());
        String finalEquation = leftPart + "-(" + rightPart + ")";
    }

    @Override
    public void paintComponent(Graphics g) {
        //w is x, and h is y (as in x/y values in a graph)
        int w = this.getWidth() / 2;
        int h = this.getHeight() / 2;

 /* Graphics2D g1 = (Graphics2D) g;
        g1.setStroke(new BasicStroke(2));
        g1.setColor(Color.black);
        g1.drawLine(0, h, w * 2, h);
        g1.drawLine(w, 0, w, h * 2);
        g1.drawString("0", w - 7, h + 13); */
        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(2));
        g2.setColor(Color.red);
        //line1
        Polygon p = new Polygon();
        for (int x = -w; x <= w; x++) {
            //p.addPoint(x+w, -1*(int) new StringCalculator(leftPart.replaceAll("x", "(" + (x + w) + ")")).getDoubleResult());
            //p.addPoint(x+w)
        }
        p.addPoint(10,10);
        p.addPoint(20,15);
        p.addPoint(30,30);
        p.addPoint(40,70);
        g2.drawPolyline(p.xpoints, p.ypoints, p.npoints);
    }

/*     public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setSize(1200, 600);
        frame.setResizable(false);
        frame.setTitle("Graphs");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        Drawtester draw = new Drawtester("xx-3=0", -50, 50, 0.1);
        frame.add(draw);
        frame.setVisible(true);
    } */
}
