package GUI.GaphingTool;

import GUI.FunctionButton;
import GUI.NumberButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class GraphPanel extends JPanel {

    private Point origin;
    private Point destination;
    private Point vector;
    private Point zeroPoint;

    private NumberButton inButton;
    private NumberButton outButton;
    private NumberButton radButton;
    private final GraphFrame gFrame;

    private final int PREF_BOX_SIZE = 100;
    private double sizeOfOne = PREF_BOX_SIZE;
    private double lastSizeOfOne = sizeOfOne;
    private double currentBoxWidth = PREF_BOX_SIZE;
    private double multiplier = 1;
    private double currentInFactor = 2;
    private double currentOutFactor = 2;
    private final Color DARK_COLOR = new Color(10,10,10);

    private volatile boolean isDragged=false;
    private long lastComputeStart;
    private long lastComputeTime;


    public GraphPanel(GraphFrame gFrame) {
        this.gFrame = gFrame;
        this.setLayout(null);
        zeroPoint = new Point();
        zeroPoint.x = (int)(gFrame.bounds.getWidth()-350)/2;
        zeroPoint.y = (int)(gFrame.bounds.getHeight()-38)/2;
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                isDragged = true;
                destination = e.getLocationOnScreen();
                vector = new Point(destination.x - origin.x, destination.y - origin.y);
                zeroPoint = new Point(zeroPoint.x + vector.x, zeroPoint.y + vector.y);
                origin = e.getLocationOnScreen();
                repaint();
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                for(Function f: gFrame.getFunctions()){
                    f.isMain=false;
                }
                gFrame.repaint();
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                origin = e.getLocationOnScreen();
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                isDragged = false;
                repaint();
            }
        });
        this.addMouseWheelListener((MouseWheelEvent e) -> {
            isDragged = true;
            if (e.getPreciseWheelRotation() < 0) {
                int x = e.getLocationOnScreen().x - this.getLocationOnScreen().x;
                int y = e.getLocationOnScreen().y - this.getLocationOnScreen().y;
                double xDistance0 = (x - zeroPoint.x) / sizeOfOne;
                double yDistance0 = (y - zeroPoint.y) / sizeOfOne;
                sizeOfOne*=1.1;
                repaint();
                double xDistance1 = (x - zeroPoint.x) / sizeOfOne;
                double yDistance1 = (y - zeroPoint.y) / sizeOfOne;
                double relativeDistanceX = xDistance0 - xDistance1;
                double relativeDistanceY = yDistance0 - yDistance1;
                double xInPoints = relativeDistanceX * sizeOfOne ;
                double yInPoints = relativeDistanceY * sizeOfOne;
                zeroPoint.x -= xInPoints;
                zeroPoint.y -= yInPoints;
                repaint();
            } else if (e.getPreciseWheelRotation() > 0) {
                int x = e.getLocationOnScreen().x - this.getLocationOnScreen().x;
                int y = e.getLocationOnScreen().y - this.getLocationOnScreen().y;
                double xDistance0 = (x - zeroPoint.x) / sizeOfOne;
                double yDistance0 = (y - zeroPoint.y) / sizeOfOne;
                sizeOfOne*=0.9;
                repaint();
                double xDistance1 = (x - zeroPoint.x) / sizeOfOne;
                double yDistance1 = (y - zeroPoint.y) / sizeOfOne;
                double relativeDistanceX = xDistance0 - xDistance1;
                double relativeDistanceY = yDistance0 - yDistance1;
                double xInPoints = relativeDistanceX * sizeOfOne;
                double yInPoints = relativeDistanceY * sizeOfOne;
                zeroPoint.x -= xInPoints;
                zeroPoint.y -= yInPoints;
                repaint();
            }
            repaint();
            ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
            executorService.schedule(() -> {
                isDragged = false;
                repaint();
            }, 500, TimeUnit.MILLISECONDS);
        });

        inButton = new FunctionButton("+");
        inButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        inButton.setBorder(null);
        inButton.setRadius(20);
        inButton.setFont(new Font("Arial", Font.BOLD, 25));
        inButton.setBackground(Color.WHITE);
        inButton.setSize(50, 50);
        inButton.addActionListener(l -> {
            isDragged=true;
            int x = this.getWidth() / 2;
            int y = this.getHeight() / 2;
            double xDistance0 = (x - zeroPoint.x) / sizeOfOne;
            double yDistance0 = (y - zeroPoint.y) / sizeOfOne;
            sizeOfOne*=1.1;
            repaint();
            double xDistance1 = (x - zeroPoint.x) / sizeOfOne;
            double yDistance1 = (y - zeroPoint.y) / sizeOfOne;
            double relativeDistanceX = xDistance0 - xDistance1;
            double relativeDistanceY = yDistance0 - yDistance1;
            double xInPoints = relativeDistanceX * sizeOfOne;
            double yInPoints = relativeDistanceY * sizeOfOne;
            zeroPoint.x -= xInPoints;
            zeroPoint.y -= yInPoints;
            repaint();
            ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
            executorService.schedule(() -> {
                isDragged = false;
                repaint();
            }, 500, TimeUnit.MILLISECONDS);
        });
        outButton = new NumberButton("-");
        outButton.setRadius(20);
        outButton.setFont(new Font("Arial", Font.BOLD, 28));
        outButton.setBackground(Color.WHITE);
        outButton.setSize(50, 50);
        outButton.addActionListener(l -> {
            isDragged=true;
            int x = this.getWidth() / 2;
            int y = this.getHeight() / 2;
            double xDistance0 = (x - zeroPoint.x) / sizeOfOne;
            double yDistance0 = (y - zeroPoint.y) / sizeOfOne;
            sizeOfOne*=0.9;
            repaint();
            double xDistance1 = (x - zeroPoint.x) / sizeOfOne;
            double yDistance1 = (y - zeroPoint.y) / sizeOfOne;
            double relativeDistanceX = xDistance0 - xDistance1;
            double relativeDistanceY = yDistance0 - yDistance1;
            double xInPoints = relativeDistanceX * sizeOfOne;
            double yInPoints = relativeDistanceY * sizeOfOne;
            zeroPoint.x -= xInPoints;
            zeroPoint.y -= yInPoints;
            repaint();
            ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
            executorService.schedule(() -> {
                isDragged = false;
                repaint();
            }, 500, TimeUnit.MILLISECONDS);
        });
        this.add(inButton);
        this.add(outButton);
        radButton=new NumberButton(gFrame.getFrame().isRadiants()?"rad":"deg");
        radButton.setRadius(10);
        radButton.setFont(new Font("Arial", Font.PLAIN, 15));
        radButton.setBackground(Color.WHITE);
        radButton.setSize(40, 20);
        radButton.addActionListener(l->{
            gFrame.getFrame().setRadiants(!gFrame.getFrame().isRadiants());
            radButton.setText(gFrame.getFrame().isRadiants()?"rad":"deg");
            repaint();
            gFrame.getFrame().getRadLabel().setText(gFrame.getFrame().isRadiants() ? "Rad" : "Deg");
            gFrame.getFrame().getOptionsPanel().resize();
        });
        this.add(radButton);

        addComponentListener((ComponentListener) new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evt) {
                inButton.setLocation(getWidth() - 60, getHeight() - 120);
                outButton.setLocation(getWidth() - 60, getHeight() - 60);
                radButton.setLocation(getWidth()-45, 5);
            }
        });
        repaint();
    }

    public GraphFrame getGraphFrame(){
        return gFrame;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0,0,getWidth(), getHeight());
        boolean isTrig = false;
        for(Function f: gFrame.getFunctions())
            if(f.getFinalEquation().contains("sin")||f.getFinalEquation().contains("cos")||f.getFinalEquation().contains("tan"))
                isTrig = true;
        radButton.setVisible(isTrig);
        radButton.setText(gFrame.getFrame().isRadiants()?"rad":"deg");
        lastComputeStart = System.currentTimeMillis();
        
        currentBoxWidth = sizeOfOne * multiplier;

        if(lastSizeOfOne<sizeOfOne){
            //in
            if(Math.abs(getCurrentBoxIn()-PREF_BOX_SIZE)<Math.abs(currentBoxWidth-PREF_BOX_SIZE))
                changeCurrentMultiplierIn();

        }else if(lastSizeOfOne>sizeOfOne){
            //out
            if(Math.abs(getCurrentBoxOut()-PREF_BOX_SIZE)<Math.abs(currentBoxWidth-PREF_BOX_SIZE))
                changeCurrentMultiplierOut();
        }
        multiplier = removeFloatError(multiplier);
        currentBoxWidth = sizeOfOne * multiplier;
        lastSizeOfOne = sizeOfOne;
        
        drawGridAndFunctions(g2);

        lastComputeTime  = System.currentTimeMillis()-lastComputeStart;
    }
    private void drawGridAndFunctions(Graphics2D g2){
        drawSubGrid(g2);
        drawMainGrid(g2);
        drawMainAxe(g2);
        drawNumbers(g2);
        drawFunctions(g2);
    }
    private double removeFloatError(double input){
        String value = String.valueOf(input);
        if(!value.contains(".")||value.contains("E"))
            return input;
        if(value.length()-value.indexOf(".")>5){
            value = value.substring(0, value.length()-2);
        }
        return Double.parseDouble(value);
    }
    private int getCurrentBoxOut(){
        return (int)(multiplier * sizeOfOne * currentOutFactor);
    }
    private int getCurrentBoxIn(){
        return (int)(multiplier * sizeOfOne / currentInFactor);
    }
    private void changeCurrentMultiplierOut(){
        multiplier*=currentOutFactor;
        if(currentInFactor==2&&currentOutFactor==2){
            currentInFactor = 2.0;
            currentOutFactor = 2.5;
        }else if(currentInFactor==2.5&&currentOutFactor==2){
            currentInFactor = 2.0;
            currentOutFactor = 2.0;
        }else if(currentInFactor==2&&currentOutFactor==2.5){
            currentInFactor = 2.5;
            currentOutFactor = 2.0;
        }
    }
    private void changeCurrentMultiplierIn(){
        multiplier/=currentInFactor;
        if(currentInFactor==2&&currentOutFactor==2){
            currentInFactor = 2.5;
            currentOutFactor = 2.0;
        }else if(currentInFactor==2.5&&currentOutFactor==2){
            currentInFactor = 2.0;
            currentOutFactor = 2.5;
        }else if(currentInFactor==2&&currentOutFactor==2.5){
            currentInFactor = 2.0;
            currentOutFactor = 2.0;
        }
    }

    private void drawMainAxe(Graphics2D g){
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(DARK_COLOR);
        g.drawLine(0, zeroPoint.y , getWidth(), zeroPoint.y );
        g.drawLine(zeroPoint.x, 0, zeroPoint.x, getHeight());
    }

    private void drawMainGrid(Graphics2D g){
        g.setColor(Color.LIGHT_GRAY);
        g.setStroke(new BasicStroke(2f));
        for (double i = zeroPoint.x; i < getWidth(); i += (currentBoxWidth)) {
            g.drawLine((int)i, 0, (int)i, getHeight());
        }
        for (double i = zeroPoint.x; i > 0; i -= (currentBoxWidth)) {
            g.drawLine((int)i, 0, (int)i, getHeight());
        }
        for (double i = zeroPoint.y; i < getHeight(); i += (currentBoxWidth)) {
            g.drawLine(0, (int)i, getWidth(), (int)i);
        }
        for (double i = zeroPoint.y; i > 0; i -= (currentBoxWidth)) {
            g.drawLine(0, (int)i, getWidth(), (int)i);
        }
    }

    private void drawNumbers(Graphics g){
        g.setColor(DARK_COLOR);
        for (double i = zeroPoint.x, j = 0; i < getWidth(); i += currentBoxWidth, j++) {
            String s = "";
            if ((multiplier * j) % 1 == 0) {
                s += (int) (multiplier * j);
            } else {
                s += removeFloatError(multiplier * j);
            }
            int y = zeroPoint.y + 15;
            g.drawString(s, (int)i + 3, y < 15 ? 15 : y > getHeight() - 5 ? getHeight() - 5 : y);
        }
        for (double i = zeroPoint.x, j = 0; i > 0; i -= currentBoxWidth, j--) {
            if (j == 0) {
                continue;
            }
            String s = "";
            if ((multiplier * j) % 1 == 0) {
                s += (int) (multiplier * j);
            } else {
                s += removeFloatError(multiplier * j);
            }
            int y = zeroPoint.y + 15;
            g.drawString(s, (int)i + 3, y < 15 ? 15 : y > getHeight() - 5 ? getHeight() - 5 : y);
        }
        for (double i = zeroPoint.y, j = 0; i < getHeight(); i += currentBoxWidth, j--) {
            String s = "";
            if ((multiplier * j) % 1 == 0) {
                s += (int) (multiplier * j);
            } else {
                s += removeFloatError(multiplier * j);
            }
            int x = zeroPoint.x + 3;
            g.drawString(s, x < 3 ? 3 : x > getWidth() - 15 ? getWidth() - 15 : x, (int)i + 15);
        }
        for (double i = zeroPoint.y, j = 0; i > 0; i -= currentBoxWidth, j++) {
            if (j == 0) {
                continue;
            }
            String s = "";
            if ((multiplier * j) % 1 == 0) {
                s += (int) (multiplier * j);
            } else {
                s += removeFloatError(multiplier * j);
            }
            int x = zeroPoint.x + 3;
            g.drawString(s, x < 3 ? 3 : x > getWidth() - 15 ? getWidth() - 15 : x, (int)i + 15);
        }
    }

    private void drawSubGrid(Graphics2D g){
        g.setStroke(new BasicStroke((float) 0.8));
        g.setColor(Color.LIGHT_GRAY);
        for (double i = zeroPoint.x; i < getWidth(); i += currentBoxWidth) {
            for(int j=1; j<5; j++){
                g.drawLine((int)(i+currentBoxWidth/5.0*j), 0, (int)(i+currentBoxWidth/5.0*j), getHeight());
            }
        }
        for (double i = zeroPoint.x; i > 0; i -= currentBoxWidth) {
            for(int j=1; j<5; j++){
                g.drawLine((int)(i-currentBoxWidth/5.0*j), 0, (int)(i-currentBoxWidth/5.0*j), getHeight());
            }
        }
        for (double i = zeroPoint.y; i < getHeight(); i += currentBoxWidth) {
            for(int j=1; j<5; j++){
                g.drawLine(0,(int)(i+currentBoxWidth/5.0*j),getWidth(), (int)(i+currentBoxWidth/5.0*j));
            }
        }
        for (double i = zeroPoint.y; i > 0; i -= currentBoxWidth) {
            for(int j=1; j<5; j++){
                g.drawLine(0,(int)(i-currentBoxWidth/5.0*j),getWidth(), (int)(i-currentBoxWidth/5.0*j));
            }
        }
    }

    private void drawFunctions(Graphics g){
        g.setColor(DARK_COLOR);
        for (Function f : gFrame.getFunctions()) {
            if (f.enabledSwitch.isSelected()) {
                if(isDragged){
                    f.paintTemp(g, sizeOfOne, zeroPoint, lastComputeTime);
                }else{
                    f.paint(g, sizeOfOne, zeroPoint);
                }
            }
        }
    }
}
