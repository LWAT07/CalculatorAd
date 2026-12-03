package GUI.GaphingTool;

import GUI.NumberButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.BorderFactory;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;

public class SidePanel extends JPanel {

    public NumberButton openButton;
    public NumberButton addButton;
    private JScrollPane scrollPane;
    private final JPanel bPanel;
    private final GraphFrame gFrame;
    private final Color sideColor = new Color(250, 250,250);

    private int currentScrollState = 0;

    public final Color[] colors = {
        Color.BLUE,
        new Color(252, 145, 5),
        new Color(24, 189, 2),
        new Color(164, 2, 189),
        new Color(250, 210, 112),
        new Color(139, 245, 27),
        new Color(27, 245, 176),
        new Color(27, 205, 245),
        new Color(121, 27, 245),
        new Color(245, 27, 245),
        Color.RED,
        Color.PINK
    };

    public SidePanel(GraphFrame gFrame) {
        this.gFrame = gFrame;
        this.setBackground(sideColor);
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.setLayout(null);
        this.setMinimumSize(new Dimension(50, 50));

        addButton = new NumberButton("+");
        addButton.setRadius(10);
        addButton.setFont(new Font("Arial", Font.PLAIN, 20));
        addButton.setBackground(Color.WHITE);
        addButton.addActionListener(l -> {
            gFrame.getFunctions().add(new Function("", colors[gFrame.getFunctions().size() % colors.length], Function.getNameFromLastName(!gFrame.getFunctions().isEmpty()?gFrame.getFunctions().getLast().getName():null),gFrame.getFrame()));
            this.setSize(this.getWidth() + 1, this.getHeight());
            this.setSize(this.getWidth() - 1, this.getHeight());
        });
        this.add(addButton);
             

        openButton = new NumberButton("→");
        openButton.setRadius(10);
        openButton.setBounds(5, 5, 40, 40);
        openButton.setBackground(Color.WHITE);
        openButton.setFont(new Font("Arial", Font.PLAIN, 20));
        openButton.addActionListener(l -> {
            gFrame.getSplitPane().setDividerLocation(gFrame.getSplitPane().getDividerLocation() < 55 ? 320 : 50);
            openButton.setText(gFrame.getSplitPane().getDividerLocation() > 55 ? "←" : "→");
        });
        this.add(openButton);
        bPanel = new JPanel();
        scrollPane = new JScrollPane(bPanel);
        bPanel.setLayout(null);
        //scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        scrollPane.setHorizontalScrollBar(null);
        scrollPane.setBounds(10, 70, this.getWidth() - 20, 500);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(5);
        bPanel.setBackground(sideColor);
        scrollPane.getVerticalScrollBar().addAdjustmentListener(l->{
            currentScrollState=scrollPane.getVerticalScrollBar().getValue();
        });
        this.add(scrollPane);

        for (int i = 0; i < gFrame.getFunctions().size(); i++) {
            gFrame.getFunctions().get(i).setBounds(5, 5 + 45 * i, bPanel.getWidth() - 10, 40);
            bPanel.add(gFrame.getFunctions().get(i));
        }

        addComponentListener((ComponentListener) new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evt) {
                openButton.setText(gFrame.getSplitPane().getDividerLocation() > 55 ? "←" : "→");
                scrollPane.setBounds(5, 50, getWidth() - 10, Math.min(getHeight() - 100, gFrame.getFunctions().size() * 45 + (gFrame.getFunctions().isEmpty() ? 0 : 10)));
                scrollPane.getVerticalScrollBar().setValue(currentScrollState);
                addButton.setBounds(5, scrollPane.getY() + scrollPane.getHeight() + 5, 40, 40);
                bPanel.setSize(scrollPane.getWidth(), gFrame.getFunctions().size() * 45 + 5);
                bPanel.setPreferredSize(new Dimension(scrollPane.getWidth(), gFrame.getFunctions().size() * 45 + 5));
                for (int i = 0; i < gFrame.getFunctions().size(); i++) {
                    gFrame.getFunctions().get(i).setBounds(5, 5 + 45 * i, bPanel.getWidth() - 10, 40);
                    gFrame.getFunctions().get(i).resize();
                    bPanel.add(gFrame.getFunctions().get(i));
                }
                if (gFrame.getSplitPane().getDividerLocation() < 55) {
                    scrollPane.setVisible(false);
                    addButton.setVisible(false);
                } else {
                    scrollPane.setVisible(true);
                    addButton.setVisible(true);
                }
                ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
                executorService.schedule(() -> {
                    repaint();
                    revalidate();
                }, 1, TimeUnit.SECONDS);
            }
        });
        addMouseListener(new MouseListener() {

            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                for(Function f: gFrame.getFunctions()){
                    f.isMain=false;
                }
                gFrame.repaint();
                if(e.getButton()>1){
                    PopUp menu = createPopUp();
                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
            }

            @Override
            public void mouseReleased(MouseEvent e) {
            }

            @Override
            public void mouseEntered(MouseEvent e) {
            }

            @Override
            public void mouseExited(MouseEvent e) {
            }
            
        });
    }

    private PopUp createPopUp(){
        return new PopUp(this);
    }
    public void remove() {
        for (int i = 0; i < gFrame.getFunctions().size(); i++) {
            if (gFrame.getFunctions().get(i).removeNext) {
                gFrame.getFunctions().remove(i);
                i--;
                bPanel.removeAll();
                gFrame.repaint();
            }
        }
        this.setSize(this.getWidth() + 1, this.getHeight());
        this.setSize(this.getWidth() - 1, this.getHeight());
    }

    private NumberButton getAddButton(){
        return addButton;
    }
    private NumberButton getOpenButton(){
        return openButton;
    }
    private class PopUp extends JPopupMenu {
        JMenuItem createNewItem;
        JMenuItem createSliderItem;
        JMenuItem selectAllItem;
        JMenuItem deselectAllItem;
        JMenuItem clearAllItem;
        JMenuItem collapseMenuItem;
        JMenuItem saveFunctionsItem;
        public PopUp(SidePanel sp) {
            createNewItem = new JMenuItem("Create Function");
            createSliderItem = new JMenuItem("Create Slider");
            selectAllItem = new JMenuItem("Select All");
            deselectAllItem = new JMenuItem("Deslect All");
            clearAllItem = new JMenuItem("Clear All");
            collapseMenuItem = new JMenuItem(gFrame.getSplitPane().getDividerLocation() > 55?"Collapse Menu":"Expand Menu");
            saveFunctionsItem = new JMenuItem(gFrame.saveFunctions?"Disable function saving":"Enable function saving");
            createNewItem.addActionListener(
                sp.getAddButton().getActionListeners()[0]
            );
            createSliderItem.addActionListener(l->{
                if(gFrame.getSliders().size()<4){
                    Slider s = new Slider("abcd".charAt(gFrame.getSliders().size())+"", new java.awt.Point(10,10+ gFrame.getSliders().size()*50), gFrame.getGraphPanel());
                    gFrame.getSliders().add(s);
                    gFrame.getGraphPanel().add(s);
                    gFrame.repaint();
                }else{
                    JOptionPane.showMessageDialog(null, "More than 4 sliders aren't allowed", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            selectAllItem.addActionListener(l->{
                for(Function f: gFrame.getFunctions())
                    f.setEnabled(true);
                sp.setSize(sp.getWidth() + 1, sp.getHeight());
                sp.setSize(sp.getWidth() - 1, sp.getHeight());
                gFrame.repaint();
            });
            deselectAllItem.addActionListener(l->{
                for(Function f: gFrame.getFunctions())
                    f.setEnabled(false);
                sp.setSize(sp.getWidth() + 1, sp.getHeight());
                sp.setSize(sp.getWidth() - 1, sp.getHeight());
                gFrame.repaint();
            });
            clearAllItem.addActionListener(l -> {
                for(Function f: gFrame.getFunctions())
                    f.removeNext=true;
                sp.remove();
                sp.setSize(sp.getWidth() + 1, sp.getHeight());
                sp.setSize(sp.getWidth() - 1, sp.getHeight());
            });
            collapseMenuItem.addActionListener(sp.getOpenButton().getActionListeners()[0]);
            saveFunctionsItem.addActionListener(l->{
                gFrame.saveFunctions = !gFrame.saveFunctions;
            });
            add(createNewItem);
            add(createSliderItem);
            add(selectAllItem);
            add(deselectAllItem);
            add(clearAllItem);
            add(collapseMenuItem);
            add(saveFunctionsItem);
        }
    }
}
