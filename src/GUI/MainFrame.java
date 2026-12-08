//jpackage  --type app-image -i Export --main-jar CalculatorAd.jar --main-class App --icon Export/Icon.ico --app-version 0.29 --vendor LEOWA --name CalculatorAdv0.29p
package GUI;

import BackEnd.*;
import BackEnd.Calculator.StringCalculatorD;
import BackEnd.Calculator.Utilities;
import BackEnd.FileSaving.*;
import GUI.GaphingTool.Function;
import GUI.GaphingTool.GraphFrame;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;

public final class MainFrame extends JFrame {

    private BigDecimal ansValue;
    private Rectangle gBounds;
    private int gExtendedState;
    private boolean isRadiants;
    private boolean isOptionsFrame;
    private boolean isDark;
    private boolean isPower;
    private boolean isPrev;
    private boolean isFraction;
    private String startUpText;
    private double eqPrecision;
    private long eqMin;
    private long eqMax;
    private int piHighScore;
    private String savedFunction;
    private double optionsPanelWidth;
    private ArrayList<String> historyList;
    private ArrayList<Function.saveFunction> savedFunctions;
    private boolean saveFunctions;
    private GraphFrame graphFrame;
    private final JSplitPane splitPane;
    private final JPanel displayPanel;
    private final JPanel buttonPanel;
    private final JPanel functionPanel;
    private final JPanel mainPanel;
    private final JPanel arrowPanel;
    private final OptionsPanel optionsPanel;
    private final JTextField inputTextField;
    private final ResultLabel resultLabel;
    private final JLabel prevLabel;
    private final JLabel functionPrevLabel;
    private final JButton radLabel;
    private final ArrayList<NumberButton> buttonList;
    private final ArrayList<FunctionButton> functionButtonList;
    private final ArrayList<ArrowButton> arrowButtonList;
    private final FunctionButton xButton;
    private final FunctionButton optionsButton;
    private final FunctionButton copyButton;
    private final FunctionButton sdButton;
    private final FunctionButton graphButton;
    private final FunctionButton saveButton;
    private final ActionController actionController;

    public MainFrame(SaveFile saveFile) {
        super();
        if(saveFile == null)
            saveFile = Constants.DEFAULT_SAVE_FILE;
        if (saveFile.getExtendedState() != 6) {
            this.setBounds(saveFile.getBounds());
        } else {
            this.setBounds(Constants.Sizes.DEFAULT_BOUNDS);
        }
        updateStartBounds();

        this.gBounds = saveFile.getgBounds();
        this.setExtendedState(saveFile.getExtendedState());
        this.gExtendedState = saveFile.getgExtendedState();
        this.ansValue = saveFile.getAnsValue();
        this.isRadiants = saveFile.isRadiants();
        this.isDark = saveFile.isDark();
        this.isPower = saveFile.isPower();
        this.isPrev = saveFile.isPrev();
        this.isFraction = saveFile.isFraction();
        this.startUpText = saveFile.getStartUpText();
        this.eqPrecision = saveFile.getEqPrecision();
        this.eqMin = saveFile.getEqMin();
        this.eqMax = saveFile.getEqMax();
        this.piHighScore = saveFile.getPiHighScore();
        this.savedFunction = saveFile.getSavedFunction();
        this.optionsPanelWidth = saveFile.getOptionsPanelWidth();
        this.historyList = saveFile.getHistoryList();
        this.savedFunctions = saveFile.getSavedFunctions();
        this.saveFunctions = saveFile.isSaveFunction();
        this.xButton = new FunctionButton("x");
        this.optionsButton = new FunctionButton("Options");
        this.copyButton = new FunctionButton("Copy");
        this.sdButton = new FunctionButton(" S <=> D ");
        this.graphButton = new FunctionButton("Graphing tool");
        this.saveButton = new FunctionButton("Save Function");
        this.saveButton.setVisible(false);
        this.isOptionsFrame = false;
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setTitle("Calculator");

        if (isDark) {
            Constants.Colors.dark();
        } else {
            Constants.Colors.light();
        }

        if (new File("Icon.png").exists()) {
            ImageIcon image = new ImageIcon("Icon.png");
            this.setIconImage(image.getImage());
        } else {
            ImageIcon image = new ImageIcon("app/Icon.png");
            this.setIconImage(image.getImage());
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if(graphFrame!=null){
                graphFrame.saveOnClose(); 
            }
            save();
        }, "Shutdown-thread"));

        this.setLayout(new BorderLayout());
        this.setMinimumSize(Constants.Sizes.MINIMUM_SIZE);

        buttonList = new ArrayList<>();
        for (String s : Constants.NUMBER_BUTTON_ARRAY) {
            buttonList.add(new NumberButton(s));
        }

        functionButtonList = new ArrayList<>();
        for (String s : Constants.FUNCTION_BUTTON_ARRAY) {
            functionButtonList.add(new FunctionButton(s));
        }

        arrowButtonList = new ArrayList<>();
        for (String s : Constants.ARROW_BUTTON_ARRAY) {
            arrowButtonList.add(new ArrowButton(s));
        }

        mainPanel = new JPanel();
        mainPanel.setBackground(Constants.Colors.BACKGROUND_DEFAULT_COLOR);
        mainPanel.setLayout(null);
        mainPanel.setMinimumSize(new Dimension((int) Constants.Sizes.MINIMUM_SIZE.getWidth() - 50, (int) Constants.Sizes.MINIMUM_SIZE.getHeight()));

        displayPanel = new JPanel();
        displayPanel.setBackground(Constants.Colors.DISPLAY_DEFAULT_COLOR);
        displayPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        displayPanel.setLayout(null);
        inputTextField = new JTextField();
        inputTextField.setBorder(null);//(BorderFactory.createLineBorder(Color.BLACK));
        inputTextField.setOpaque(false);
        displayPanel.add(inputTextField);

        resultLabel = new ResultLabel(startUpText, this);
        resultLabel.setBorder(null);
        resultLabel.setOpaque(false);
        displayPanel.add(resultLabel);

        prevLabel = new JLabel();
        prevLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        prevLabel.setVerticalAlignment(SwingConstants.BOTTOM);
        displayPanel.add(prevLabel);

        functionPrevLabel = new JLabel();
        functionPrevLabel.setHorizontalAlignment(SwingConstants.LEFT);
        functionPrevLabel.setVerticalAlignment(SwingConstants.BOTTOM);
        displayPanel.add(functionPrevLabel);

        radLabel = new JButton(isRadiants ? "Rad" : "Deg");
        radLabel.setContentAreaFilled(false);
        radLabel.setBorderPainted(false);
        radLabel.setFocusPainted(false);
        displayPanel.add(radLabel);

        mainPanel.add(displayPanel);

        optionsPanel = new OptionsPanel(this);
        optionsPanel.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);
        optionsPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.add(optionsPanel);

        this.copyButton.addActionListener(l -> {
            StringSelection stringSelection = new StringSelection(resultLabel.getText());
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(stringSelection, null);
            inputTextField.requestFocusInWindow();
        });

        this.sdButton.addActionListener(l -> {
            resultLabel.swap();
            inputTextField.requestFocusInWindow();
        });
        this.graphButton.addActionListener(l -> {
            if (graphFrame == null) {
                graphFrame = new GraphFrame(this, gBounds, gExtendedState, savedFunctions, saveFunctions);
            } else {
                graphFrame.getFunctions().add(new Function(inputTextField.getText(), this));
                graphFrame.repaint();
                graphFrame.getSidePanel().setSize(graphFrame.getSidePanel().getWidth() + 1, graphFrame.getSidePanel().getHeight());
                graphFrame.getSidePanel().setSize(graphFrame.getSidePanel().getWidth() - 1, graphFrame.getSidePanel().getHeight());
                graphFrame.requestFocus();
                if((graphFrame.getExtendedState() & Frame.ICONIFIED)==1)
                    graphFrame.setExtendedState(JFrame.NORMAL);
            }
        });
        this.saveButton.addActionListener(l -> {
            this.savedFunction = inputTextField.getText().substring(5);
            getFunctionPrevLabel().setText("f(x)=" + getSavedFunction());
            inputTextField.selectAll();
            inputTextField.requestFocusInWindow();
        });
        this.xButton.addActionListener(l -> {
            if (getInputTextField().getSelectionStart() != getInputTextField().getSelectionEnd()) {
                int start = getInputTextField().getSelectionStart();
                getInputTextField().setText(Utilities.removeFromString(getInputTextField().getText(), start, getInputTextField().getSelectionEnd()));
                getInputTextField().setCaretPosition(start);
            }
            int index = getInputTextField().getCaretPosition();
            String text = Utilities.addToString(getInputTextField().getText(), "x", index);
            getInputTextField().setText(text);
            getInputTextField().setCaretPosition(index + "x".length());
            getInputTextField().requestFocusInWindow();
        });

        buttonPanel = new JPanel();
        //buttonPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridLayout(4, 4, 6, 6));
        mainPanel.add(buttonPanel);
        for (NumberButton b : buttonList) {
            buttonPanel.add(b);
        }

        functionPanel = new JPanel();
        //functionPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        functionPanel.setOpaque(false);
        functionPanel.setLayout(new GridLayout(4, 4, 6, 6));
        mainPanel.add(functionPanel);
        for (FunctionButton b : functionButtonList) {
            functionPanel.add(b);
        }

        arrowPanel = new JPanel();
        //arrowPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        arrowPanel.setOpaque(false);
        arrowPanel.setLayout(new GridLayout(2, 4, 6, 6));
        mainPanel.add(arrowPanel);
        arrowPanel.add(optionsButton);
        arrowPanel.add(saveButton);
        arrowPanel.add(arrowButtonList.get(0));
        arrowPanel.add(graphButton);
        arrowPanel.add(sdButton);
        arrowPanel.add(xButton);
        arrowPanel.add(arrowButtonList.get(1));
        arrowPanel.add(arrowButtonList.get(2));
        arrowPanel.add(arrowButtonList.get(3));
        arrowPanel.add(copyButton);

        radLabel.addActionListener(l -> {
            isRadiants = !isRadiants;
            radLabel.setText(isRadiants ? "Rad" : "Deg");
            optionsPanel.resize();
            updatePrev();
            if (!resultLabel.getText().equals(startUpText)) {
                buttonList.getLast().doClick();
            }
            inputTextField.requestFocusInWindow();
        });

        //this.add(mainPanel);
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, optionsPanel, mainPanel);
        splitPane.setOneTouchExpandable(false);
        splitPane.setContinuousLayout(true);
        splitPane.setResizeWeight(0.0);
        splitPane.setDividerLocation(0);
        splitPane.setDividerSize(10);
        splitPane.setMinimumSize(new Dimension(50, 50));
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void setBorder(Border b) {
                    }

                    @Override
                    public void paint(Graphics g) {
                        g.setColor(Constants.Colors.BACKGROUND_DEFAULT_COLOR);
                        g.fillRect(0, 0, getSize().width, getSize().height);
                        super.paint(g);
                    }
                };
            }
        });

        splitPane.setBorder(null);

        this.getContentPane().add(splitPane);

        this.optionsButton.addActionListener(l -> {
            isOptionsFrame = !isOptionsFrame;
            if (isOptionsFrame) {
                splitPane.setDividerLocation(0);
            } else {
                splitPane.setDividerLocation(optionsPanelWidth==0?Constants.Sizes.MENU_WIDTH:optionsPanelWidth);
            }
            waitAndResize();
            inputTextField.requestFocusInWindow();
        });

        actionController = new ActionController(this);
        actionController.addActionListeners();
        inputTextField.getDocument().addDocumentListener(actionController.getTextFieldListener());

        this.getContentPane().setBackground(Color.WHITE);
        this.resize(this.getBounds(), false);
        ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
        executorService.schedule(() -> {
            resize(this.getBounds(), isOptionsFrame);
        }, 1, TimeUnit.MILLISECONDS);

        mainPanel.addComponentListener((ComponentListener) new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evt) {
                waitAndResize();
            }
        });
        optionsPanel.addComponentListener((ComponentListener) new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evt) {
                optionsPanel.setCurrentScrollValue();
                optionsPanel.resize();
                isOptionsFrame = splitPane.getDividerLocation() < 5;
                if(splitPane.getDividerLocation() < 5){
                    splitPane.setDividerLocation(0);
                }
                if(isOptionsFrame){
                    splitPane.setDividerSize(1);
                }else{
                    splitPane.setDividerSize(10);
                }
                optionsPanel.updateScrollValue();
                ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
                executorService.schedule(() -> {
                    optionsPanel.updateScrollValue();
                }, 5, TimeUnit.MILLISECONDS);
            }
        });

        updateColors();
        inputTextField.requestFocusInWindow();
    }

    public final void updateColors() {
        mainPanel.setBackground(Constants.Colors.BACKGROUND_DEFAULT_COLOR);

        displayPanel.setBackground(Constants.Colors.DISPLAY_DEFAULT_COLOR);
        displayPanel.setForeground(Constants.Colors.FONT_COLOR);
        inputTextField.setForeground(Constants.Colors.FONT_COLOR);
        inputTextField.setCaretColor(Constants.Colors.FONT_COLOR);
        resultLabel.setForeground(Constants.Colors.FONT_COLOR);
        resultLabel.setBackground(Constants.Colors.DISPLAY_DEFAULT_COLOR);
        prevLabel.setForeground(Constants.Colors.PREV_FONT_COLOR);
        functionPrevLabel.setForeground(Constants.Colors.PREV_FONT_COLOR);
        radLabel.setForeground(Constants.Colors.PREV_FONT_COLOR);

        optionsButton.setForeground(Constants.Colors.FONT_COLOR);
        optionsButton.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);

        xButton.setForeground(Constants.Colors.FONT_COLOR);
        xButton.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);

        copyButton.setForeground(Constants.Colors.FONT_COLOR);
        copyButton.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);

        sdButton.setForeground(Constants.Colors.FONT_COLOR);
        sdButton.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);

        graphButton.setForeground(Constants.Colors.FONT_COLOR);
        graphButton.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);

        saveButton.setForeground(Constants.Colors.FONT_COLOR);
        saveButton.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);

        for (FunctionButton fb : functionButtonList) {
            fb.setForeground(Constants.Colors.FONT_COLOR);
            fb.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);
            fb.setBorder(BorderFactory.createLineBorder(Constants.Colors.BORDER_COLOR));
        }
        for (NumberButton nb : buttonList) {
            if (nb.getText().contains("=")) {
                nb.setBackground(Constants.Colors.BLUE_BUTTON_COLOR);
            } else {
                nb.setBackground(Constants.Colors.BUTTON_DEFAULT_COLOR);
            }
            nb.setForeground(Constants.Colors.FONT_COLOR);
            nb.setBorder(BorderFactory.createLineBorder(Constants.Colors.BORDER_COLOR));
        }
        for (ArrowButton ab : arrowButtonList) {
            ab.setForeground(Constants.Colors.FONT_COLOR);
            ab.setBackground(Constants.Colors.ARROW_COLOR_BUTTON);
            ab.setBorder(BorderFactory.createLineBorder(Constants.Colors.BORDER_COLOR));
        }
        repaint();
        inputTextField.requestFocusInWindow();
    }

    public final void waitAndResize() {
        ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
        for (int i = 0; i <= 1000; i += 100) {
            executorService.schedule(() -> {
                resize(this.getBounds(), isOptionsFrame);
            }, i, TimeUnit.MILLISECONDS);
        }
    }

    public final void resize(Rectangle bounds, boolean optionsTab) {
        bounds.setBounds(0, 0, (int) bounds.getWidth() - 16, (int) bounds.getHeight() - 39);
        displayPanel.setBounds(Constants.Sizes.OUTSIDE_BORDER, Constants.Sizes.OUTSIDE_BORDER, (int) mainPanel.getWidth() - 2 * Constants.Sizes.OUTSIDE_BORDER, (int) (Constants.Sizes.Display.DISPLAY_HEIGHT * bounds.getHeight()));
        inputTextField.setBounds(10, 10, displayPanel.getWidth() - 60, displayPanel.getHeight() / 3);
        inputTextField.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int) (0.8 * inputTextField.getHeight())));
        resultLabel.setBounds(10, displayPanel.getHeight() - resultLabel.getHeight() - 10, displayPanel.getWidth() - 20, displayPanel.getHeight() / 3);
        resultLabel.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int) (resultLabel.getHeight() * 0.8)));
        prevLabel.setBounds(10, displayPanel.getHeight() - resultLabel.getHeight() - 10 - prevLabel.getHeight(), displayPanel.getWidth() - 20, displayPanel.getHeight() / 5);
        if (prevLabel.getHeight() < prevLabel.getWidth() * 0.15) {
            prevLabel.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int) (prevLabel.getHeight() * 0.8)));
        } else {
            prevLabel.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int) (prevLabel.getWidth() * 0.15 * 0.8)));
        }
        functionPrevLabel.setBounds(10, displayPanel.getHeight() - resultLabel.getHeight() - 10 - functionPrevLabel.getHeight(), displayPanel.getWidth() - 20, displayPanel.getHeight() / 7);
        if (functionPrevLabel.getHeight() < functionPrevLabel.getWidth() * 0.15) {
            functionPrevLabel.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int) (functionPrevLabel.getHeight() * 0.8)));
        } else {
            functionPrevLabel.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int) (functionPrevLabel.getWidth() * 0.15 * 0.8)));
        }
        radLabel.setBounds(displayPanel.getWidth() - 60, 0, 60, 20);
        arrowPanel.setBounds(Constants.Sizes.OUTSIDE_BORDER, displayPanel.getHeight() + 2 * Constants.Sizes.OUTSIDE_BORDER, (int) mainPanel.getWidth() - 2 * Constants.Sizes.OUTSIDE_BORDER, (int) (Constants.Sizes.Display.ARROW_HEIGHT * mainPanel.getHeight()));
        if (isPower) {
            functionPanel.setBounds(Constants.Sizes.OUTSIDE_BORDER, arrowPanel.getHeight() + displayPanel.getHeight() + 3 * Constants.Sizes.OUTSIDE_BORDER, (int) mainPanel.getWidth() - 2 * Constants.Sizes.OUTSIDE_BORDER, (int) (Constants.Sizes.Display.FUNCTION_HEIGHT * mainPanel.getHeight()));
        } else {
            functionPanel.setBounds(Constants.Sizes.OUTSIDE_BORDER, arrowPanel.getHeight() + displayPanel.getHeight() + 3 * Constants.Sizes.OUTSIDE_BORDER, 0, 0);
        }
        buttonPanel.setBounds(Constants.Sizes.OUTSIDE_BORDER, arrowPanel.getHeight() + functionPanel.getHeight() + displayPanel.getHeight() + 4 * Constants.Sizes.OUTSIDE_BORDER, (int) mainPanel.getWidth() - 2 * Constants.Sizes.OUTSIDE_BORDER, (int) mainPanel.getHeight() - buttonPanel.getY() - Constants.Sizes.OUTSIDE_BORDER);
        for (NumberButton nb : buttonList) {
            nb.updateTextSize();
        }
        for (FunctionButton fb : functionButtonList) {
            fb.updateTextSize();
        }
        for (ArrowButton ab : arrowButtonList) {
            ab.updateTextSize();
        }
        inputTextField.requestFocusInWindow();
    }

    public void save(){
        FileIO.onClose(new SaveFile(
                    this.getBounds(),
                    gBounds,
                    this.getExtendedState(),
                    gExtendedState,
                    ansValue,
                    isRadiants,
                    isDark,
                    isPower,
                    isPrev,
                    isFraction,
                    startUpText,
                    eqPrecision,
                    eqMin,
                    eqMax,
                    piHighScore,
                    savedFunction,
                    optionsPanelWidth,
                    historyList,
                    savedFunctions,
                    saveFunctions
            ));
    }

    private boolean isInside(Rectangle bigRectangle, Rectangle smallRectangle) {
        return bigRectangle.getX() <= smallRectangle.getX() + 10
                && bigRectangle.getY() <= smallRectangle.getY() + 10
                && bigRectangle.getX() + bigRectangle.getWidth() + 10 >= smallRectangle.getX() + smallRectangle.getWidth()
                && bigRectangle.getY() + bigRectangle.getHeight() + 10 >= smallRectangle.getY() + smallRectangle.getHeight();
    }

    public final void updatePrev() {
        if (isPrev) {
            try {
                String result = new StringCalculatorD(getInputTextField().getText().replaceAll(",", "."), getAnsValue().toString(), isRadiants(), savedFunction).getDoubleResult()+"";
                if (!(result.equals("0") && inputTextField.getText().equals(""))) {
                    prevLabel.setText(result);
                } else {
                    prevLabel.setText("");
                }
            } catch (Exception e) {
            }
        } else {
            prevLabel.setText("");
        }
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
                Rectangle bounds = curGc.getBounds();
                if (isInside(bounds, this.getBounds())) {
                    doesFit = true;
                }
            }
        }
        if (!doesFit) {
            this.setBounds(Constants.Sizes.DEFAULT_BOUNDS);
        }
    }

    public void setAnsValue(BigDecimal ansValue) {
        this.ansValue = ansValue;
    }

    public void setPiHighScoreAndCheck(int piHighScore) {
        if (piHighScore > this.piHighScore) {
            this.piHighScore = piHighScore;
        } else if (piHighScore == -1) {
            this.piHighScore = 2;
        }
    }

    
    public void setgBounds(Rectangle bounds){
        gBounds = bounds;
    }

    public void setgExtendedState(int es){
        gExtendedState = es;
    }

    public BigDecimal getAnsValue() {
        return ansValue;
    }

    public JTextField getInputTextField() {
        return inputTextField;
    }

    public ResultLabel getResultLabel() {
        return resultLabel;
    }

    public JLabel getPrevLabel() {
        return prevLabel;
    }

    public ArrayList<NumberButton> getButtonList() {
        return buttonList;
    }

    public ArrayList<FunctionButton> getFunctionButtonList() {
        return functionButtonList;
    }

    public ArrayList<ArrowButton> getArrowButtonList() {
        return arrowButtonList;
    }

    public JButton getRadLabel() {
        return radLabel;
    }

    public int getPiHighScore() {
        return piHighScore;
    }

    public ArrayList<String> getHistoryList() {
        return historyList;
    }

    public boolean isRadiants() {
        return isRadiants;
    }

    public void setRadiants(boolean isRadiants) {
        this.isRadiants = isRadiants;
    }

    public void setDark(boolean isDark) {
        this.isDark = isDark;
    }

    public boolean isDark() {
        return isDark;
    }

    public boolean isPower() {
        return isPower;
    }

    public void setPower(boolean isPower) {
        this.isPower = isPower;
    }

    public boolean isPrev() {
        return isPrev;
    }

    public void setPrev(boolean isPrev) {
        this.isPrev = isPrev;
    }

    public void setFraction(boolean isFraction) {
        this.isFraction = isFraction;
    }

    public boolean isFraction() {
        return isFraction;
    }

    public void setStartUpText(String startUpText) {
        this.startUpText = startUpText;
    }

    public String getStartUpText() {
        return startUpText;
    }

    public boolean isOptionsFrame() {
        return isOptionsFrame;
    }

    public double getEqPrecision() {
        return eqPrecision;
    }

    public long getEqMin() {
        return eqMin;
    }

    public long getEqMax() {
        return eqMax;
    }

    public void setEqPrecision(double eqPrecision) {
        this.eqPrecision = eqPrecision;
    }

    public void setEqMin(long eqMin) {
        this.eqMin = eqMin;
    }

    public void setEqMax(long eqMax) {
        this.eqMax = eqMax;
    }

    public void setSavedFunction(String savedFunction) {
        this.savedFunction = savedFunction;
    }

    public String getSavedFunction() {
        return savedFunction;
    }

    public double getOptionsPanelWidth(){
        return optionsPanelWidth;
    }

    public void setOptionsPanelWidth(double optionsPanelWidth){
        this.optionsPanelWidth = optionsPanelWidth;
    }
    public FunctionButton getGraphButton() {
        return graphButton;
    }

    public FunctionButton getSaveButton() {
        return saveButton;
    }

    public JLabel getFunctionPrevLabel() {
        return functionPrevLabel;
    }

    public GraphFrame getGraphFrame() {
        return graphFrame;
    }

    public void setGraphFrame(GraphFrame graphFrame) {
        this.graphFrame = graphFrame;
    }

    public OptionsPanel getOptionsPanel(){
        return optionsPanel;
    }

    public void setSavedFunctions(ArrayList<Function.saveFunction> savedFunctions) {
        this.savedFunctions=savedFunctions;
    }

    public void setSaveFunctions(boolean flag){
        saveFunctions = flag;
    }
}
