package GUI;
import BackEnd.Constants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class OptionsPanel extends JPanel{
    private final JPanel settingsPanel;
    private final JLabel titleLabel;

    private final JLabel radiantLabel;
    private final ToggleSwitch radiantSwitch;

    private final JLabel darkLabel;
    private final ToggleSwitch darkSwitch;

    private final JLabel powerLabel;
    private final ToggleSwitch powerSwitch;

    private final JLabel prevLabel;
    private final ToggleSwitch prevSwitch;

    private final JLabel fractionLabel;
    private final ToggleSwitch fractionSwitch;

    private final EditTextField startUpText;
    private final EditTextField eqPrecision;
    private final EditTextField eqMin;
    private final EditTextField eqMax;

    private long eqMaxValue;
    private long eqMinValue;

    private int currentScrollValue=0;

    private final FunctionButton showLogButton;
    private final FunctionButton showSaveButton;

    private final int SETTINGS_PANEL_HEIGHT = 760;
    
    private final JLabel hintLabel;
    private final MainFrame frame; 
    private final JScrollPane scrollPane;

    @SuppressWarnings("deprecation")
    public OptionsPanel(MainFrame frame){
        super();
        this.frame = frame;
        eqMinValue = frame.getEqMin();
        eqMaxValue = frame.getEqMax();
        this.setLayout(null);
            settingsPanel= new JPanel();
            settingsPanel.setLayout(null);
            settingsPanel.setOpaque(true);
            settingsPanel.setPreferredSize(new Dimension(this.getWidth(), SETTINGS_PANEL_HEIGHT));
                titleLabel = new JLabel("Settings:");
                titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            settingsPanel.add(titleLabel);
                radiantLabel = new JLabel("Radiants:");
            settingsPanel.add(radiantLabel);
                radiantSwitch = new ToggleSwitch();
                radiantSwitch.setSelected(frame.isRadiants());
                radiantSwitch.updateColor();
                radiantSwitch.addActionListener(l->{
                    frame.setRadiants(radiantSwitch.isSelected());
                    frame.getRadLabel().setText(radiantSwitch.isSelected()?"Rad":"Deg");
                });
            settingsPanel.add(radiantSwitch);
                darkLabel=new JLabel("Darkmode:");
            settingsPanel.add(darkLabel);
                darkSwitch = new ToggleSwitch();
                darkSwitch.setSelected(frame.isDark());
                darkSwitch.updateColor();
                darkSwitch.addActionListener(l->{
                    frame.setDark(darkSwitch.isSelected());
                    if(darkSwitch.isSelected())
                        Constants.Colors.dark();
                    else
                        Constants.Colors.light();
                    frame.updateColors();
                    updateColors();
                });
            settingsPanel.add(darkSwitch);
                powerLabel=new JLabel("Powermode:");
            settingsPanel.add(powerLabel);
                powerSwitch = new ToggleSwitch();
                powerSwitch.setSelected(frame.isPower());
                powerSwitch.updateColor();
                powerSwitch.addActionListener(l->{
                    frame.setPower(powerSwitch.isSelected());
                    frame.waitAndResize();
                });
            settingsPanel.add(powerSwitch);
                prevLabel=new JLabel("Preview result:");
            settingsPanel.add(prevLabel);
                prevSwitch=new ToggleSwitch();
                prevSwitch.setSelected(frame.isPrev());
                prevSwitch.updateColor();
                prevSwitch.addActionListener(l->{
                    frame.setPrev(prevSwitch.isSelected());
                    frame.updatePrev();
                });
            settingsPanel.add(prevSwitch);
                fractionLabel = new JLabel("Result as Fraction: ");
            settingsPanel.add(fractionLabel);
                fractionSwitch = new ToggleSwitch();
                fractionSwitch.setSelected(frame.isFraction());
                fractionSwitch.updateColor();
                fractionSwitch.addActionListener(l->{
                    frame.setFraction(fractionSwitch.isSelected());
                    frame.getResultLabel().setResult(frame.getResultLabel().getResult());
                });
            settingsPanel.add(fractionSwitch);

                startUpText = new EditTextField("Startup Text", String.valueOf(frame.getStartUpText()));
                startUpText.getApplyButton().addActionListener(l->{
                    String value;
                    try {
                        value = startUpText.getTextField().getText();
                    } catch (NumberFormatException e) {
                        value = "Hello World";
                    }
                    startUpText.getTextField().setText(value);
                    frame.setStartUpText(value);
                    frame.getResultLabel().setText(frame.getStartUpText());
                    startUpText.getApplyButton().setEnabled(false);
                    frame.getInputTextField().requestFocusInWindow();
                    startUpText.getTextField().setEnabled(false);
                });
                startUpText.getTextField().addActionListener(l->startUpText.getApplyButton().doClick());
            settingsPanel.add(startUpText);

                eqPrecision = new EditTextField("Equation Precision", String.valueOf(frame.getEqPrecision()));
                eqPrecision.getApplyButton().addActionListener(l->{
                    double value;
                    try {
                        value = Double.parseDouble(eqPrecision.getTextField().getText());
                        if(!(value==1||value==0.1||value==0.01||value==0.001||value==0.0001)){
                            value = 0.1;
                        }
                    } catch (NumberFormatException e) {
                        value = 0.1;
                    }
                    eqPrecision.getTextField().setText(value+"");
                    frame.setEqPrecision(value);
                    eqPrecision.getApplyButton().setEnabled(false);
                    frame.getInputTextField().requestFocusInWindow();
                    eqPrecision.getTextField().setEnabled(false);
                });
                eqPrecision.getTextField().addActionListener(l->eqPrecision.getApplyButton().doClick());
            settingsPanel.add(eqPrecision);


                eqMin = new EditTextField("Equation Minimum", String.valueOf(frame.getEqMin()));
                eqMin.getApplyButton().addActionListener(l->{
                    long value;
                    try {
                        value = Long.parseLong(eqMin.getTextField().getText());
                    } catch (NumberFormatException e) {
                        value = -100;
                    }
                    if(eqMin.getTextField().getText().equals("")|| value >= eqMaxValue){
                        value = -100;
                    }
                    eqMinValue = value;
                    eqMin.getTextField().setText(value+"");
                    frame.setEqMin(value);
                    eqMin.getApplyButton().setEnabled(false);
                    frame.getInputTextField().requestFocusInWindow();
                    eqMin.getTextField().setEnabled(false);
                });
                eqMin.getTextField().addActionListener(l->eqMin.getApplyButton().doClick());
            settingsPanel.add(eqMin);

                eqMax = new EditTextField("Equation Maximum", String.valueOf(frame.getEqMax()));
                eqMax.getApplyButton().addActionListener(l->{
                    long value;
                    try {
                        value = Long.parseLong(eqMax.getTextField().getText());
                    } catch (NumberFormatException e) {
                        value = 100;
                    }
                    if(eqMax.getTextField().getText().equals("")||value <= eqMinValue){
                        value = 100;
                    }
                    eqMaxValue = value;
                    eqMax.getTextField().setText(value+"");
                    frame.setEqMax(value);
                    eqMax.getApplyButton().setEnabled(false);
                    frame.getInputTextField().requestFocusInWindow();
                    eqMax.getTextField().setEnabled(false);
                });
                eqMax.getTextField().addActionListener(l->eqMax.getApplyButton().doClick());
            settingsPanel.add(eqMax);

                showLogButton = new FunctionButton("Show Log File");
                showLogButton.addActionListener(l->{
                    try {
                        Runtime runtime = Runtime.getRuntime();
                        runtime.exec("C:\\Windows\\notepad.exe C://ProgramData//CalculatorAd//ErrorLog.txt");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frame, "unknown Error while opening notepad\ncheck if notepad is installed correctly", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
                settingsPanel.add(showLogButton);

                showSaveButton = new FunctionButton("Show Save File");
                showSaveButton.addActionListener(l->{
                    try {
                        Runtime runtime = Runtime.getRuntime();
                        runtime.exec("C:\\Windows\\notepad.exe C://ProgramData//CalculatorAd//DataFile.json");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frame, "unknown Error while opening notepad\ncheck if notepad is installed correctly", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
                settingsPanel.add(showSaveButton);
            settingsPanel.setBounds(10,10,100,10);
            scrollPane = new JScrollPane(settingsPanel);
            settingsPanel.setPreferredSize(new Dimension(this.getWidth(), SETTINGS_PANEL_HEIGHT));
            scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            scrollPane.setBounds(10, 10, this.getWidth()-20, SETTINGS_PANEL_HEIGHT);
            scrollPane.setHorizontalScrollBar(null);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.getVerticalScrollBar().setUnitIncrement(5);
        this.add(scrollPane);

        hintLabel=new JLabel("<html>Try 'Ans314Ans' for a little Game!<br>Use RST to reset or clear history<br><br>If you find bugs, send me a mail: watgen.leo@gmail.com");
        hintLabel.setHorizontalAlignment(SwingConstants.CENTER);
        hintLabel.setVerticalAlignment(SwingConstants.BOTTOM);
        this.add(hintLabel);
        updateColors();
    }
    public void resize(){

        radiantSwitch.setSelected(frame.isRadiants());
        radiantSwitch.updateColor();
        
        if(this.getHeight()-150<SETTINGS_PANEL_HEIGHT){
            scrollPane.setBounds(10,10, this.getWidth()-20,this.getHeight()-150);
            settingsPanel.setBounds(0,0, scrollPane.getWidth()-17, scrollPane.getHeight());
        }else{
            scrollPane.setBounds(10,10, this.getWidth()-20,SETTINGS_PANEL_HEIGHT+2);
            settingsPanel.setBounds(0,0, scrollPane.getWidth(), SETTINGS_PANEL_HEIGHT+2);
        }
            titleLabel.setLocation(0,10);
            titleLabel.setFont(new Font( "Calibri", Font.BOLD, 30));
            titleLabel.setSize(this.getWidth(), (int)titleLabel.getPreferredSize().getHeight());

            radiantLabel.setFont(new Font("Calibri", Font.PLAIN, 25));
            radiantLabel.setBounds(15,50, settingsPanel.getWidth()-65-15, (int)radiantLabel.getPreferredSize().getHeight());

            radiantSwitch.setBounds(settingsPanel.getWidth()-65, 50, 50,25);

            darkLabel.setFont(new Font("Calibri", Font.PLAIN, 25));
            darkLabel.setBounds(15,90, settingsPanel.getWidth()-65-15, (int)darkLabel.getPreferredSize().getHeight());

            darkSwitch.setBounds(settingsPanel.getWidth()-65, 90, 50,25);

            powerLabel.setFont(new Font("Calibri", Font.PLAIN, 25));
            powerLabel.setBounds(15,130, settingsPanel.getWidth()-65-15, (int)powerLabel.getPreferredSize().getHeight());

            powerSwitch.setBounds(settingsPanel.getWidth()-65, 130, 50,25);

            prevLabel.setFont(new Font("Calibri", Font.PLAIN, 25));
            prevLabel.setBounds(15,170, settingsPanel.getWidth()-65-15,(int)prevLabel.getPreferredSize().getHeight());

            prevSwitch.setBounds(settingsPanel.getWidth()-65, 170, 50,25);

            fractionLabel.setFont(new Font("Calibri", Font.PLAIN, 25));
            fractionLabel.setBounds(15,210, settingsPanel.getWidth()-65-15,(int)prevLabel.getPreferredSize().getHeight());

            fractionSwitch.setBounds(settingsPanel.getWidth()-65, 210, 50,25);

            startUpText.setBounds(0, 230, settingsPanel.getWidth(), 1);
            eqPrecision.setBounds(0, 230+120, settingsPanel.getWidth(), 1);
            eqMin.setBounds(0, 230+120+120, settingsPanel.getWidth(), 1);
            eqMax.setBounds(0, 230+120+120+120, settingsPanel.getWidth(), 1);

            showLogButton.setBounds(settingsPanel.getWidth()/2-100, SETTINGS_PANEL_HEIGHT-50, 90, 30);
            showSaveButton.setBounds(settingsPanel.getWidth()/2+10, SETTINGS_PANEL_HEIGHT-50, 90, 30);
        
        hintLabel.setBounds(10, settingsPanel.getHeight()+settingsPanel.getX(), this.getWidth()-20, getHeight()-hintLabel.getY()-30);

        if(getWidth()>Constants.Sizes.MENU_MIN)
            frame.setOptionsPanelWidth((double)getWidth()/frame.getWidth());
    }
    public final void updateColors(){
        titleLabel.setForeground(Constants.Colors.FONT_COLOR);

        this.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);
        settingsPanel.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);

        radiantLabel.setForeground(Constants.Colors.FONT_COLOR);
        darkLabel.setForeground(Constants.Colors.FONT_COLOR);
        radiantSwitch.updateColor();
        powerLabel.setForeground(Constants.Colors.FONT_COLOR);
        powerSwitch.updateColor();
        prevLabel.setForeground(Constants.Colors.FONT_COLOR);
        prevSwitch.updateColor();
        fractionLabel.setForeground(Constants.Colors.FONT_COLOR);
        fractionSwitch.updateColor();
        showLogButton.setBackground(Constants.Colors.BUTTON_DEFAULT_COLOR);
        showLogButton.setForeground(Constants.Colors.FONT_COLOR);
        showSaveButton.setBackground(Constants.Colors.BUTTON_DEFAULT_COLOR);
        showSaveButton.setForeground(Constants.Colors.FONT_COLOR);

        startUpText.updateColors();
        eqPrecision.updateColors();
        eqMin.updateColors();
        eqMax.updateColors();
        
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = Constants.Colors.BUTTON_DEFAULT_COLOR;
                this.trackColor = Constants.Colors.BACKGROUND_DEFAULT_COLOR;
            }
        });
        JScrollBar jsb = scrollPane.getVerticalScrollBar();
        for(Component c : jsb.getComponents()) {
            jsb.setBackground(Constants.Colors.BACKGROUND_DEFAULT_COLOR);
            jsb.remove(c);
        }
    }
    public void setCurrentScrollValue(){
        currentScrollValue = scrollPane.getVerticalScrollBar().getValue();
    }
    public void updateScrollValue(){
        scrollPane.getVerticalScrollBar().setValue(currentScrollValue);
        scrollPane.repaint();
    }
    public static final class EditTextField extends JPanel{
        private final JLabel titleLabel;
        private final JTextField textField;
        private final FunctionButton applyButton;
        private final FunctionButton editButton;

        public EditTextField(String title,String fieldText){
            this.setOpaque(false);
            this.setLayout(null);
            //this.setBorder(BorderFactory.createLineBorder(Color.BLACK));

            titleLabel= new JLabel(title);
            this.add(titleLabel);

            textField = new JTextField(fieldText);
            textField.addMouseListener(new MouseListener() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if(e.getClickCount()>=2){
                        editButton.doClick();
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
            textField.setEnabled(false);
            this.add(textField);


            applyButton = new FunctionButton("Apply");
            applyButton.setEnabled(false);
            this.add(applyButton);

            textField.addActionListener(l-> applyButton.doClick());

            editButton = new FunctionButton("Edit");
            editButton.setEnabled(true);
            editButton.addActionListener(l->{
                textField.setEnabled(true);
                applyButton.setEnabled(true);
                textField.requestFocusInWindow();
                textField.selectAll();
            });
            this.add(editButton);
            
        }  
        public void resize(Rectangle bounds){
            titleLabel.setFont(new Font("Calibri", Font.PLAIN, 25));
            titleLabel.setBounds(15,15, (int)bounds.getWidth(),(int)titleLabel.getPreferredSize().getHeight());

            textField.setFont(new Font("Calibri", Font.PLAIN, 25));
            textField.setBounds(15,45,(int)bounds.getWidth()-30, 32);

            editButton.setBounds(this.getWidth()-15-70, 85, 70,20);

            applyButton.setBounds(15, 85, 70,20);
        } 
        public void updateColors(){
            titleLabel.setForeground(Constants.Colors.FONT_COLOR);
            
            textField.setBackground(Constants.Colors.DISPLAY_DEFAULT_COLOR);
            textField.setForeground(Constants.Colors.FONT_COLOR);
            textField.setBorder(BorderFactory.createLineBorder(Constants.Colors.BORDER_COLOR));

            editButton.setBackground(Constants.Colors.BUTTON_DEFAULT_COLOR);
            editButton.setForeground(Constants.Colors.FONT_COLOR);

            applyButton.setBackground(Constants.Colors.BUTTON_DEFAULT_COLOR);
            applyButton.setForeground(Constants.Colors.FONT_COLOR);
        }
        @Override
        public void setBounds(Rectangle bounds){
            super.setBounds((int)bounds.getX(), (int)bounds.getY(), (int)bounds.getWidth(),120);
            resize(new Rectangle((int)bounds.getX(), (int)bounds.getY(), (int)bounds.getWidth(),120));
        }
        @Override
        public void setBounds(int x, int y, int width, int height){
            super.setBounds(x,y,width,120);
            resize(new Rectangle(x,y,width,120));
        }
        public FunctionButton getApplyButton(){
            return applyButton;
        }
        public JTextField getTextField(){
            return textField;
        }
    }
}
