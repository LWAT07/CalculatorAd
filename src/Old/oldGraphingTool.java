package Old;

import BackEnd.Calculator.StringCalculator;
import GUI.MainFrame;
import GUI.NumberButton;
import GUI.ToggleSwitch;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;

public class oldGraphingTool extends JFrame {

    private final MainFrame frame;
    private final JSplitPane splitPane;
    private Point zeroPoint;
    private final ArrayList<Function> functions;

    public oldGraphingTool(MainFrame frame) {
        this.frame = frame;
        this.setBounds(frame.getX() + 50, frame.getY() + 50, 800, 800);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        this.setLayout(new BorderLayout());

        GraphPanel graphPanel = new GraphPanel();
        SidePanel sidePanel = new SidePanel();
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidePanel, graphPanel);
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerLocation(50);
        splitPane.setMinimumSize(new Dimension(50, 50));
        this.getContentPane().add(splitPane);

        this.setVisible(true);

        if (new File("Graph.png").exists()) {
            ImageIcon image = new ImageIcon("Graph.png");
            this.setIconImage(image.getImage());
        } else {
            ImageIcon image = new ImageIcon("app/Graph.png");
            this.setIconImage(image.getImage());
        }

        functions = new ArrayList<>();
        this.setTitle("Calculating graph");
        functions.add(new Function(frame.getInputTextField().getText(), Color.RED));

        zeroPoint = new Point();
        zeroPoint.x = this.getWidth() / 2;
        zeroPoint.y = this.getHeight() / 2;
        this.setTitle("Graph: " + frame.getInputTextField().getText());
    }

    public class GraphPanel extends JPanel {

        private Point origin;
        private Point destination;
        private Point vector;

        private final int BOX_SCALE = 50;
        private int scale = BOX_SCALE;
        private double multiplier = 1;

        public GraphPanel() {

            this.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    destination = e.getLocationOnScreen();
                    vector = new Point(destination.x - origin.x, destination.y - origin.y);
                    zeroPoint = new Point(zeroPoint.x + vector.x, zeroPoint.y + vector.y);
                    origin = e.getLocationOnScreen();
                    repaint();
                }
            });
            this.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    origin = e.getLocationOnScreen();
                }
            });
            this.addMouseWheelListener((MouseWheelEvent e) -> {
                int xDistance = e.getLocationOnScreen().x - (zeroPoint.x + this.getLocationOnScreen().x);
                int yDistance = e.getLocationOnScreen().y - (zeroPoint.y + this.getLocationOnScreen().y);

                if (e.getPreciseWheelRotation() < 0) {
                    scale++;
                    zeroPoint.x -= xDistance / scale;
                    zeroPoint.y -= yDistance / scale;
                } else if (e.getPreciseWheelRotation() > 0) {
                    zeroPoint.x += xDistance / scale;
                    zeroPoint.y += yDistance / scale;
                    scale--;
                }

                repaint();
            });
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Color.BLACK);
            g.fillRect(0, zeroPoint.y - 1, getWidth(), 2);

            g.fillRect(zeroPoint.x - 1, 0, 2, getHeight());

            if (scale < BOX_SCALE) {
                scale = BOX_SCALE * 2;
                multiplier *= 2;
            } else if (scale > BOX_SCALE * 2) {
                scale = BOX_SCALE;
                multiplier /= 2;
            }
            for (int i = zeroPoint.x, j = 0; i < getWidth(); i += scale, j++) {
                g.drawLine(i, 0, i, getHeight());
                String s = "";
                if ((multiplier * j) % 1 == 0) {
                    s += (int) (multiplier * j);
                } else {
                    s += (multiplier * j);
                }
                int y = zeroPoint.y + 15;
                g.drawString(s, i + 3, y < 15 ? 15 : y > getHeight() - 5 ? getHeight() - 5 : y);
            }
            for (int i = zeroPoint.x, j = 0; i > 0; i -= scale, j--) {
                g.drawLine(i, 0, i, getHeight());
                if (j == 0) {
                    continue;
                }
                String s = "";
                if ((multiplier * j) % 1 == 0) {
                    s += (int) (multiplier * j);
                } else {
                    s += (multiplier * j);
                }
                int y = zeroPoint.y + 15;
                g.drawString(s, i + 3, y < 15 ? 15 : y > getHeight() - 5 ? getHeight() - 5 : y);
            }
            for (int i = zeroPoint.y, j = 0; i < getHeight(); i += scale, j--) {
                g.drawLine(0, i, getWidth(), i);
                String s = "";
                if ((multiplier * j) % 1 == 0) {
                    s += (int) (multiplier * j);
                } else {
                    s += (multiplier * j);
                }
                int x = zeroPoint.x + 3;
                g.drawString(s, x < 3 ? 3 : x > getWidth() - 15 ? getWidth() - 15 : x, i + 15);
            }
            for (int i = zeroPoint.y, j = 0; i > 0; i -= scale, j++) {
                g.drawLine(0, i, getWidth(), i);
                if (j == 0) {
                    continue;
                }
                String s = "";
                if ((multiplier * j) % 1 == 0) {
                    s += (int) (multiplier * j);
                } else {
                    s += (multiplier * j);
                }
                int x = zeroPoint.x + 3;
                g.drawString(s, x < 3 ? 3 : x > getWidth() - 15 ? getWidth() - 15 : x, i + 15);
            }
            for (Function f : functions) {
                f.paint(g, scale, multiplier, zeroPoint);
            }
        }
    }

    public class SidePanel extends JPanel {

        NumberButton openButton;
        NumberButton addButton;
        JScrollPane scrollPane;
        JPanel bPanel;

        public SidePanel() {
            this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            this.setLayout(null);
            this.setMinimumSize(new Dimension(50, 50));

            addButton = new NumberButton("+");
            addButton.setRadius(10);
            addButton.setFont(new Font("Arial", Font.PLAIN, 20));
            addButton.setBackground(Color.WHITE);
            addButton.addActionListener(l->{

            });
            this.add(addButton);
            
            openButton = new NumberButton("→");
            openButton.setRadius(10);
            openButton.setBounds(5, 5, 40, 40);
            openButton.setBackground(Color.WHITE);
            openButton.setFont(new Font("Arial", Font.PLAIN, 20));
            openButton.addActionListener(l -> {
                splitPane.setDividerLocation(splitPane.getDividerLocation() < 55 ? 250 : 50);
                openButton.setText(splitPane.getDividerLocation() > 55 ? "←" : "→");
            });
            this.add(openButton);

            bPanel = new JPanel();
            scrollPane = new JScrollPane(bPanel);
            scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            scrollPane.setHorizontalScrollBar(null);
            scrollPane.setBounds(10, 70, this.getWidth() - 20, 500);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.getVerticalScrollBar().setUnitIncrement(5);
            this.add(scrollPane);

            addComponentListener((ComponentListener) new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent evt) {
                    openButton.setText(splitPane.getDividerLocation() > 55 ? "←" : "→");
                    scrollPane.setBounds(5, 50, getWidth() - 10, getHeight() - 100);
                    addButton.setBounds(5,getHeight() - 45, 40,40);
                    if (splitPane.getDividerLocation() < 55) {
                        scrollPane.setVisible(false);
                        addButton.setVisible(false);
                    } else {
                        scrollPane.setVisible(true);
                        addButton.setVisible(true);
                    }
                }
            });

        }
    }

    public class VisualFunction extends JPanel {
        private ToggleSwitch enabledSwitch;
        private JTextField textField;
        private Function function;

        public VisualFunction(String text) {
            function = new Function(text, Color.RED);
            this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            textField = new JTextField(text);
            this.add(textField);
            enabledSwitch = new ToggleSwitch();
            this.add(enabledSwitch);
            
            addComponentListener((ComponentListener) new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent evt) {
                    textField.setBounds(10,10,getWidth()-50, 50);
                    enabledSwitch.setLocation(textField.getWidth()+15, 10);
                }
            });
        }
    }

    public class Function {

        private Color color;
        private final String leftPart;
        private final String rightPart;
        private final String finalEquation;
        private final ArrayList<ArrayList<Double>> functionPoints;

        public Function(String equation, Color color) {
            this.color = color;
            if (!equation.equals("")) {
                int equalPosition = 0;
                for (int i = 0; i < equation.length(); i++) {
                    if (equation.charAt(i) == '=') {
                        equalPosition = i;
                    }
                }
                leftPart = equation.substring(0, equalPosition);
                rightPart = equation.substring(equalPosition + 1, equation.length());
                finalEquation = leftPart + "-(" + rightPart + ")";
            } else {
                leftPart = "";
                rightPart = "";
                finalEquation = "";
            }
            functionPoints = new ArrayList<>();
            if (!equation.equals("")) {
                for (double d = frame.getEqMin() / frame.getEqPrecision(); d < frame.getEqMax() / frame.getEqPrecision(); d++) {
                    Double temporaryResult;
                    try {
                        temporaryResult = new StringCalculator(finalEquation.replaceAll("x", "(" + d * frame.getEqPrecision() + ")"), 20, "", frame.isRadiants(),frame. getSavedFunction()).getDoubleResult();
                    } catch (Exception e) {
                        temporaryResult = null;
                    }
                    if (temporaryResult != null) {
                        ArrayList<Double> tempList = new ArrayList<>();
                        tempList.add(d * frame.getEqPrecision());
                        tempList.add(temporaryResult);
                        functionPoints.add(tempList);
                    }
                }
            }
        }


        public void paint(Graphics g, int scale, double multiplier, Point zeroPoint) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setStroke(new BasicStroke(2));
            g2.setColor(color);

            int j = functionPoints.size();
            ArrayList<ArrayList<Integer>> xArrays = new ArrayList<>();
            ArrayList<ArrayList<Integer>> yArrays = new ArrayList<>();
            xArrays.add(new ArrayList<>());
            yArrays.add(new ArrayList<>());
            for (int i = 0, l = 0; i < j; i++) {
                //testvalue: (2x-4)sqrt(x^2+x-6)=0
                yArrays.get(l).add((int) (-functionPoints.get(i).get(1) * scale / multiplier) + zeroPoint.y);
                xArrays.get(l).add((int) (functionPoints.get(i).get(0) * scale / multiplier) + zeroPoint.x);
                if (i < j - 1 && functionPoints.get(i + 1).get(0) - functionPoints.get(i).get(0) > frame.getEqPrecision() * 1.1) {
                    l++;
                    xArrays.add(new ArrayList<>());
                    yArrays.add(new ArrayList<>());
                }
            }
            for (int i = 0; i < xArrays.size(); i++) {
                int[] xPoints = new int[xArrays.get(i).size()];
                int[] yPoints = new int[xArrays.get(i).size()];
                for (int k = 0; k < xArrays.get(i).size(); k++) {
                    xPoints[k] = xArrays.get(i).get(k);
                    yPoints[k] = yArrays.get(i).get(k);
                }
                g2.drawPolyline(xPoints, yPoints, xPoints.length);
            }
        }
    }
}
