package GUI.GaphingTool;

import BackEnd.Constants;
import GUI.MainFrame;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.File;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JSplitPane;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;

public class GraphFrame extends JFrame {

    private final JSplitPane splitPane;
    private final MainFrame frame;
    private final ArrayList<Function> functions;
    private final ArrayList<Slider> sliders;
    private final SidePanel sidePanel;
    private final GraphPanel graphPanel;
    public final Rectangle bounds;
    public boolean saveFunctions;

    public GraphFrame(MainFrame frame, Rectangle bounds, int extendedState, ArrayList<Function.saveFunction> savedFunctions, boolean saveFunctions) {

        if (extendedState != 6) {
            this.setBounds(bounds);
        } else {
            this.setBounds(Constants.Sizes.DEFAULT_GBOUNDS);
        }
        updateStartBounds();
        this.frame = frame;
        this.bounds = bounds;
        this.setExtendedState(extendedState);
        this.saveFunctions = saveFunctions;
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        this.setLayout(new BorderLayout());

        addWindowListener((WindowListener) new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                frame.setGraphFrame(null);
            }
        });

        sliders = new ArrayList<>();
        functions = new ArrayList<>();
        if(savedFunctions!=null)
            for(Function.saveFunction f: savedFunctions){
                functions.add(new Function(f, frame));
            }
        this.setTitle("Calculating graph");
        if (frame.getInputTextField().getText().contains("x")) {
            if(frame.getGraphFrame()!=null){
                functions.add(new Function(frame.getInputTextField().getText(), Color.RED, Function.getNameFromLastName(!frame.getGraphFrame().getFunctions().isEmpty()?frame.getGraphFrame().getFunctions().getLast().getName():null), frame));
            }else{
                functions.add(new Function(frame.getInputTextField().getText(), Color.RED, Function.getNameFromLastName(!functions.isEmpty()?functions.getLast().getName():null), frame));
            }
            
        }
        this.setTitle("Graphing tool");

        graphPanel = new GraphPanel(this);
        sidePanel = new SidePanel(this);
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidePanel, graphPanel);
        splitPane.setOneTouchExpandable(false);
        splitPane.setContinuousLayout(true);
        splitPane.setResizeWeight(0.0);
        splitPane.setDividerLocation(50);
        splitPane.setMinimumSize(new Dimension(50, 50));
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void setBorder(Border b) {}

                    @Override
                    public void paint(Graphics g) {
                        g.setColor(new Color(230, 230, 230));
                        g.fillRect(0, 0, getSize().width, getSize().height);
                        g.setColor(Color.BLACK);
                        g.drawRect(-1, -1, getSize().width, getSize().height+2);
                        super.paint(g);
                    }
                };
            }
        });
        this.getContentPane().add(splitPane);

        this.setVisible(true);

        if (new File("Graph.png").exists()) {
            ImageIcon image = new ImageIcon("Graph.png");
            this.setIconImage(image.getImage());
        } else {
            ImageIcon image = new ImageIcon("app/Graph.png");
            this.setIconImage(image.getImage());
        }
        
        sidePanel.openButton.doClick();
        if(functions.isEmpty()){
            sidePanel.addButton.doClick();
        }

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                saveOnClose();
            }
        });
    }  

    public void saveOnClose(){
        frame.setgExtendedState(getExtendedState());
        frame.setgBounds(getBounds());
        frame.setSaveFunctions(saveFunctions);
        if(!saveFunctions){
            frame.setSavedFunctions(new ArrayList<>());
            return;
        }   
        ArrayList<Function.saveFunction> al = new ArrayList<>();
        for(Function f: functions){
            if(!f.getEquation().equals(""))
                al.add(f.getSavedFunction());
        }
        frame.setSavedFunctions(al);
    }

    private void updateStartBounds() {
        //checks if the given bounds from the properties File even fit on the screen
        boolean doesFit = false;
        //From Stack Overflow
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] gs = ge.getScreenDevices();
        for (GraphicsDevice curGs : gs) {
            GraphicsConfiguration[] gc = curGs.getConfigurations();
            for (GraphicsConfiguration curGc : gc) {
                Rectangle bounds2 = curGc.getBounds();
                if (isInside(bounds2, this.getBounds())) {
                    doesFit = true;
                }
            }
        }
        if (!doesFit) {
            this.setBounds(Constants.Sizes.DEFAULT_GBOUNDS);
        }
    }

    private boolean isInside(Rectangle bigRectangle, Rectangle smallRectangle) {
        return bigRectangle.getX() <= smallRectangle.getX() + 10
                && bigRectangle.getY() <= smallRectangle.getY() + 10
                && bigRectangle.getX() + bigRectangle.getWidth() + 10 >= smallRectangle.getX() + smallRectangle.getWidth()
                && bigRectangle.getY() + bigRectangle.getHeight() + 10 >= smallRectangle.getY() + smallRectangle.getHeight();
    }

    public void removeSlider(int i){
        graphPanel.remove(sliders.get(i));
        sliders.remove(i);
        repaint();
    }

    public ArrayList<Function> getFunctions() {
        return functions;
    }

    public ArrayList<Slider> getSliders(){
        return sliders;
    }

    public JSplitPane getSplitPane() {
        return splitPane;
    }

    public MainFrame getFrame() {
        return frame;
    }

    public SidePanel getSidePanel() {
        return sidePanel;
    }
    public GraphPanel getGraphPanel(){
        return graphPanel;
    }
}
