package GUI.GaphingTool;

import GUI.FunctionButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.Timer;

public class Slider extends JPanel{
    private final JSlider slider;
    private final JButton removeButton;
    private final JButton editButton;

    private final int DEFAULT_WIDTH = 250;
    private final int DEFAULT_HEIGHT = 40;
    private Point lastLocation;
    private final String name;

    private final Rectangle playButtonHitBox = new Rectangle(40, 10,20, 20);
    private boolean showPlayButton = false;

    private int maximum = 5;
    private int minimum = -5;
    private double step = 0.1;
    private double value = 0;

    private Timer timer;
    private int directionGiving = 1;

    public Slider(String name, Point startLocation, GraphPanel gPanel){
        this.setBounds((int)startLocation.getX(), (int)startLocation.getY(), DEFAULT_WIDTH, DEFAULT_HEIGHT);
        this.setOpaque(false);
        this.setLayout(null);

        this.name = name;

        ImageIcon icon;
        if (new File("bin.png").exists()) {
            icon = new ImageIcon("bin.png");
        } else {
            icon = new ImageIcon("app/bin.png");
        }
        removeButton = new JButton(icon);
        removeButton.setBorderPainted(true);
        removeButton.setContentAreaFilled(false);
        removeButton.setFocusPainted(true);
        removeButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        removeButton.setBounds(DEFAULT_WIDTH-DEFAULT_HEIGHT/2, 5, (DEFAULT_HEIGHT-10)/2, (DEFAULT_HEIGHT-10)/2);
        removeButton.addActionListener(l->{
            if(gPanel.getGraphFrame().getSliders().indexOf(this)>=0)
                gPanel.getGraphFrame().removeSlider(gPanel.getGraphFrame().getSliders().indexOf(this));
        });
        this.add(removeButton);

        if (new File("editPen.png").exists()) {
            icon = new ImageIcon("editPen.png");
        } else {
            icon = new ImageIcon("app/editPen.png");
        }
        editButton = new JButton(icon);
        editButton.setBorderPainted(true);
        editButton.setContentAreaFilled(false);
        editButton.setFocusPainted(true);
        editButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        editButton.setBounds(DEFAULT_WIDTH-DEFAULT_HEIGHT/2, DEFAULT_HEIGHT/2, (DEFAULT_HEIGHT-10)/2, (DEFAULT_HEIGHT-10)/2);
        editButton.addActionListener(l->
            new EditDialog(getMinimum(), getMaximum(), step, (int)getLocationOnScreen().getX()+10, (int)getLocationOnScreen().getY()+DEFAULT_HEIGHT+10)
        );
        this.add(editButton);

        slider = new JSlider();
        slider.setBounds(70, 0, DEFAULT_WIDTH-DEFAULT_HEIGHT/2-70, DEFAULT_HEIGHT);
        slider.setOpaque(false);
        slider.setMinimum(-50);
        slider.setMaximum(50);
        slider.setValue(0);
        slider.addChangeListener(l->{
            value = slider.getValue()*step;
            repaint();
            gPanel.repaint();
        });
        this.add(slider);

        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if(e.getLocationOnScreen().getX()>gPanel.getLocationOnScreen().getX()&&
                e.getLocationOnScreen().getY()>gPanel.getLocationOnScreen().getY()&&
                e.getLocationOnScreen().getX()+getWidth()<gPanel.getLocationOnScreen().getX()+gPanel.getWidth()&&
                e.getLocationOnScreen().getY()+getHeight()<gPanel.getLocationOnScreen().getY()+gPanel.getHeight()
                ){
                    int gapX = e.getLocationOnScreen().x-lastLocation.x;
                    int gapY = e.getLocationOnScreen().y-lastLocation.y;
                    setLocation(getX()+gapX, getY()+gapY);
                    if(getLocation().getX()<0)
                        setLocation(0,(int) getLocation().getY());
                    if(getLocation().getY()<0)
                        setLocation((int) getLocation().getX(), 0);
                    lastLocation = e.getLocationOnScreen();
                }
            }
            @Override 
            public void mouseMoved(MouseEvent e){
                showPlayButton = isInside(e.getPoint(), playButtonHitBox);
                repaint();
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastLocation = e.getLocationOnScreen();
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                showPlayButton = false;
                repaint();
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e){
                if(isInside(e.getPoint(), playButtonHitBox)){
                    if(!timer.isRunning())
                        timer.start();
                    else
                        timer.stop();
                    repaint();
                }
            }
        });

        timer = new Timer(100, l->{
            if(value+step * directionGiving > maximum||value+step * directionGiving < minimum)
                directionGiving*=-1;
            value +=step * directionGiving;
            slider.setValue((int)(value/step));
            gPanel.repaint();
        });
        
    }
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponents(g);
        Graphics2D g2= (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, DEFAULT_WIDTH-1, DEFAULT_HEIGHT-1, 20, 20);
        g.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(0, 0, DEFAULT_WIDTH-1, DEFAULT_HEIGHT-1, 20, 20);
        g2.setStroke(new BasicStroke(1));

        g.setFont(new Font("Arial", Font.BOLD, 20));
        

        if(showPlayButton){
            g2.setStroke(new BasicStroke(2));
            if(!timer.isRunning()){            
                int xpoints[] = {(int)playButtonHitBox.getX(), (int)playButtonHitBox.getX()+(int)playButtonHitBox.getWidth()-5, (int)playButtonHitBox.getX()};
                int ypoints[] = {(int)playButtonHitBox.getY(), (int)playButtonHitBox.getY()+(int)playButtonHitBox.getHeight()/2, (int)playButtonHitBox.getY()+(int)playButtonHitBox.getHeight()};
                int npoints = 3;

                g.drawPolygon(xpoints, ypoints, npoints);
                
            }else{
                g.drawRect((int)playButtonHitBox.getX(), (int)playButtonHitBox.getY(), 7, (int)playButtonHitBox.getHeight());
                g.drawRect((int)playButtonHitBox.getX()+(int)playButtonHitBox.getWidth()-7, (int)playButtonHitBox.getY(), 7, (int)playButtonHitBox.getHeight());
            }
            g2.setStroke(new BasicStroke(1));
            g.drawString(name , 10, 25);
        }else{
            g.drawString(name+": " + getStringValue() , 10, 25);
        }
    }
    public double getValue(){
        return value;
    }

    @Override
    public String getName(){
        return name;
    }

    public String getStringValue(){
        if(value%1==0)
            return ""+(int)value;
        return (value+"                              ").substring(0,(value+"").indexOf(".")+(step+"").length()-(step+"").indexOf("."));
    }

    public int getMaximum(){
        return maximum;
    }

    public int getMinimum(){
        return minimum;
    }

    public double getStep(){
        return step;
    }
    public void setValues(double step, int minimum, int maximum){
        if(minimum<maximum){
            this.minimum = minimum;
            this.maximum = maximum;
        }else{
            throw new NumberFormatException();
        }
        this.step = step;
        slider.setMaximum((int)(maximum/step));
        slider.setMinimum((int)(minimum/step));
    }
    private boolean isInside(Point p, Rectangle r){
        return p.x>r.getX()&&p.y>r.getY()&&p.x<r.getX()+r.getWidth()&&p.y<r.getY()+r.getHeight();
    }
    private class EditDialog extends JDialog{
        private final JTextField maxField;
        private final JTextField minField;
        private final JTextField stepField;
        private final FunctionButton cancelButton;
        private final FunctionButton applyButton;
        public EditDialog(int min, int max, double step, int x, int y){
            setBounds(x, y,300,200);
            setResizable(false);
            setTitle("Edit Slider");
            setLayout(null);
            
            minField = new JTextField(""+min);
            minField.setBounds(230-25,10,60,30);
            minField.setFont(new Font("Arial", Font.BOLD, 18));
            minField.setHorizontalAlignment(JTextField.CENTER);
            add(minField);

            maxField = new JTextField(""+max);
            maxField.setBounds(230-25,50,60,30);
            maxField.setFont(new Font("Arial", Font.BOLD, 18));
            maxField.setHorizontalAlignment(JTextField.CENTER);
            add(maxField);

            stepField = new JTextField(""+step);
            stepField.setBounds(230-25,90,60,30);
            stepField.setFont(new Font("Arial", Font.BOLD, 18));
            stepField.setHorizontalAlignment(JTextField.CENTER);
            add(stepField);

            cancelButton = new FunctionButton("Cancel");
            cancelButton.setBounds(60,130,80,20);
            cancelButton.setBackground(Color.WHITE);
            cancelButton.setRadius(5);
            cancelButton.addActionListener(l->{
                dispose();
            });
            add(cancelButton);

            applyButton = new FunctionButton("Apply");
            applyButton.setBounds(160,130,80,20);
            applyButton.setBackground(Color.WHITE);
            applyButton.setRadius(5);
            applyButton.addActionListener(l->{
                try {
                    setValues(Double.parseDouble(stepField.getText()), Integer.parseInt(minField.getText()),Integer.parseInt(maxField.getText()));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Illegal Values Entered", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
                dispose();
            });
            add(applyButton);

            minField.addActionListener(l->{
                applyButton.doClick();
            });
            maxField.addActionListener(l->{
                applyButton.doClick();
            });
            stepField.addActionListener(l->{
                applyButton.doClick();
            });


            setModal(true);
            setVisible(true);
        }

        @Override
        public void paint(Graphics g){
            super.paint(g);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString("Minimum:",25,65);
            g.drawString("Maximum:",25,105);
            g.drawString("Steps:",25,145);
        }
    }
}
