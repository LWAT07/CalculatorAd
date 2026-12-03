package BackEnd;

import BackEnd.Calculator.*;
import BackEnd.FileSaving.FileIO;
import GUI.*;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class ActionController {

    private final MainFrame frame;
    private boolean isPiGame;
    private boolean selectCorrectDigitNext;
    private int currentPiScore;
    private int historyDigit;
    private int newCaretPosition;
    private boolean isCalculating;
    private boolean isAutoChanged;
    private String previousString;
    private String beforeReplaceValue;

    public ActionController(MainFrame frame) {
        this.frame = frame;
        isPiGame = false;
        currentPiScore = 2;
        historyDigit = -1;
        isCalculating = false;
        isAutoChanged = false;
        newCaretPosition = 0;
        previousString = "";
        beforeReplaceValue = "";
    }

    @SuppressWarnings({"UseSpecificCatch", "CallToPrintStackTrace"})
    public void addActionListeners() {
        frame.getInputTextField().addActionListener(l -> {
            frame.save();
            if (frame.getInputTextField().getText().contains("x") && !frame.getInputTextField().getText().contains("=")) {
                if (frame.getInputTextField().getSelectionStart() != frame.getInputTextField().getSelectionEnd()) {
                    int start = frame.getInputTextField().getSelectionStart();
                    frame.getInputTextField().setText(Utilities.removeFromString(frame.getInputTextField().getText(), start, frame.getInputTextField().getSelectionEnd()));
                    frame.getInputTextField().setCaretPosition(start);
                }
                int index = frame.getInputTextField().getCaretPosition();
                String text = Utilities.addToString(frame.getInputTextField().getText(), "=", index);
                frame.getInputTextField().setText(text);
                frame.getInputTextField().setCaretPosition(index + "=".length());
                frame.getInputTextField().requestFocusInWindow();
                return;
            }
            if (frame.getInputTextField().getText().contains("x") && frame.getInputTextField().getText().contains("=")) {
                frame.repaint();
                ArrayList<Double> solutions = new EquationSolver(frame.getInputTextField().getText(), frame.getEqMin(), frame.getEqMax(), frame.getEqPrecision(), frame).getSolutions();
                frame.repaint();

                String equationResult = "";

                if (solutions.size() > 10) {
                    boolean isRepetitive = true;
                    int smallest = 0;
                    for (int i = 0; i < solutions.size(); i++) {
                        if (Math.abs(solutions.get(i)) < Math.abs(solutions.get(smallest))) {
                            smallest = i;
                        }
                    }
                    ArrayList<Double> gaps = new ArrayList<>();
                    for (int i = 1; i < solutions.size(); i++) {
                        gaps.add(Utilities.round(solutions.get(i) - solutions.get(i - 1), frame.getEqPrecision()));
                    }
                    double gap = 0.0;
                    for (double dd : gaps) {
                        gap += Math.abs(dd);
                    }
                    gap /= gaps.size();
                    gap = Utilities.round(gap, frame.getEqPrecision());
                    for (int i = 0; i < solutions.size() - 1; i++) {
                        if (!(solutions.get(i) + gap + 2.1 * frame.getEqPrecision() >= solutions.get(i + 1)
                                && solutions.get(i) + gap - 2.1 * frame.getEqPrecision() <= solutions.get(i + 1))) {
                            isRepetitive = false;
                            break;
                        }
                    }
                    if (isRepetitive) {
                        boolean isPiRepetitive = false;
                        int piCoeff = 0;
                        if (gap % Utilities.round(Math.PI, frame.getEqPrecision()) == 0) {
                            isPiRepetitive = true;
                            piCoeff = (int)(gap / Utilities.round(Math.PI, frame.getEqPrecision()));
                        }
                        if (solutions.get(smallest) <= 0) {
                            equationResult = solutions.get(smallest + 1) + " mod " + (!isPiRepetitive?(""+gap):(piCoeff==1?"π":piCoeff+"π"));
                        } else {
                            equationResult = solutions.get(smallest) + " mod " + (!isPiRepetitive?(""+gap):(piCoeff==1?"π":piCoeff+"π"));
                        }
                        frame.getResultLabel().setText(equationResult);
                    }

                }

                if (equationResult.equals("")) {
                    for (double solution : solutions) {
                        if (solution % 1 == 0) {
                            equationResult += "x=" + (int) solution + ",  ";
                        } else {
                            equationResult += "x=" + Utilities.round(solution, frame.getEqPrecision()) + ",  ";
                        }
                    }
                    if (equationResult.equals("")) {
                        frame.getResultLabel().setText("No solutions");
                    } else {
                        frame.getResultLabel().setText(equationResult.substring(0, equationResult.length() - 3) + "  ");
                    }
                }
                frame.waitAndResize();
                frame.getInputTextField().requestFocusInWindow();
                frame.getInputTextField().selectAll();
                frame.repaint();
                frame.getHistoryList().add(0, frame.getInputTextField().getText());
                if (frame.getHistoryList().size() > 100) {
                    frame.getHistoryList().remove(99);
                }
                return;
            }
            isCalculating = true;
            frame.getPrevLabel().setText("");
            frame.getResultLabel().setText("");
            if (frame.getInputTextField().getText().equals("RST")) {
                frame.getHistoryList().clear();
                frame.getResultLabel().setText("History Cleared");
                return;
            }
            try {
                Result result = new StringCalculator(frame.getInputTextField().getText().replaceAll(",", "."), 300, String.valueOf(frame.getAnsValue()), frame.isRadiants(), frame.getSavedFunction()).getResult();
                frame.getResultLabel().setResult(result);
                frame.setAnsValue(result.getDecimal());
                frame.getInputTextField().requestFocusInWindow();
                frame.setTitle("Calculator:  " + frame.getInputTextField().getText().replaceAll(",", ".") + " = " + frame.getResultLabel().getText());
                frame.getHistoryList().add(0, frame.getInputTextField().getText());
                if (frame.getHistoryList().size() > 100) {
                    frame.getHistoryList().remove(99);
                }
            } catch (IllegalArgumentException | ArithmeticException iae) {
                System.err.println("Exception: " + iae.toString());
                frame.getResultLabel().setText("Wrong Input");
                FileIO.writeToLogFile(iae, "(WrongInput)[ " + frame.getInputTextField().getText() + " ]");
            } catch (Exception e) {
                FileIO.showQuestionDialog(e, frame);
                e.printStackTrace();
            } finally {
                frame.waitAndResize();
                frame.getInputTextField().requestFocusInWindow();
                frame.getInputTextField().selectAll();
                frame.repaint();
                isCalculating = false;
            }
        });
        ArrayList<String> defaultNumberArrayList = new ArrayList<>(Arrays.asList(Constants.DEFAULT_NUMBER_ARRAY));
        for (NumberButton button : frame.getButtonList()) {
            if (defaultNumberArrayList.contains(button.getText())) {
                button.addActionListener(l -> {
                    if (frame.getInputTextField().getSelectionStart() != frame.getInputTextField().getSelectionEnd()) {
                        int start = frame.getInputTextField().getSelectionStart();
                        frame.getInputTextField().setText(Utilities.removeFromString(frame.getInputTextField().getText(), start, frame.getInputTextField().getSelectionEnd()));
                        frame.getInputTextField().setCaretPosition(start);
                    }
                    int index = frame.getInputTextField().getCaretPosition();
                    String text = Utilities.addToString(frame.getInputTextField().getText(), button.getText().trim(), index);
                    frame.getInputTextField().setText(text);
                    frame.getInputTextField().setCaretPosition(index + button.getText().trim().length());
                    frame.getInputTextField().requestFocusInWindow();
                });
            } else {
                switch (button.getText()) {
                    case " <- " ->
                        button.addActionListener(l -> {
                            int position = frame.getInputTextField().getCaretPosition();
                            if (frame.getInputTextField().getSelectionStart() != frame.getInputTextField().getSelectionEnd()) {
                                int start = frame.getInputTextField().getSelectionStart();
                                frame.getInputTextField().setText(Utilities.removeFromString(frame.getInputTextField().getText(), start, frame.getInputTextField().getSelectionEnd()));
                                frame.getInputTextField().setCaretPosition(start);
                            } else if (position > 0) {
                                frame.getInputTextField().setText(Utilities.removeFromString(frame.getInputTextField().getText(), position - 1));
                                frame.getInputTextField().setCaretPosition(position - 1);
                            }
                            frame.getInputTextField().requestFocusInWindow();
                        });
                    case " AC " ->
                        button.addActionListener(l -> {
                            frame.getResultLabel().setText(frame.getStartUpText());
                            frame.getInputTextField().setText("");
                            frame.getPrevLabel().setText("");
                            historyDigit = -1;
                            frame.getInputTextField().requestFocusInWindow();
                        });
                    case "*10^()" ->
                        button.addActionListener(l -> {
                            if (frame.getInputTextField().getSelectionStart() == 0
                                    && frame.getInputTextField().getSelectionEnd() == frame.getInputTextField().getText().length()
                                    && frame.getInputTextField().getSelectionStart() != frame.getInputTextField().getSelectionEnd()) {
                                String text = "(" + frame.getInputTextField().getText() + ")";
                                frame.getInputTextField().setText(text);
                            } else if (frame.getInputTextField().getSelectionStart() != frame.getInputTextField().getSelectionEnd()) {
                                int start = frame.getInputTextField().getSelectionStart();
                                frame.getInputTextField().setText(Utilities.removeFromString(frame.getInputTextField().getText(), start, frame.getInputTextField().getSelectionEnd()));
                                frame.getInputTextField().setCaretPosition(start);
                            }
                            int index = frame.getInputTextField().getCaretPosition();
                            String text = Utilities.addToString(frame.getInputTextField().getText(), "*10^()", index);
                            frame.getInputTextField().setText(text);
                            frame.getInputTextField().setCaretPosition(index + 5);
                            frame.getInputTextField().requestFocusInWindow();
                        });
                    case " = " ->
                        button.addActionListener(frame.getInputTextField().getActionListeners()[0]);
                }
            }
        }
        frame.getArrowButtonList().get(1).addActionListener(l -> {//left
            frame.getInputTextField().requestFocusInWindow();
            if (frame.getInputTextField().getSelectedText() != null && frame.getInputTextField().getSelectedText().equals(frame.getInputTextField().getText())) {
                frame.getInputTextField().setCaretPosition(0);
            } else if (frame.getInputTextField().getCaretPosition() - 1 >= 0) {
                frame.getInputTextField().setCaretPosition(frame.getInputTextField().getCaretPosition() - 1);
            }
            frame.getInputTextField().requestFocusInWindow();
        });
        frame.getArrowButtonList().get(3).addActionListener(l -> {//right
            frame.getInputTextField().requestFocusInWindow();
            if (frame.getInputTextField().getSelectedText() != null && frame.getInputTextField().getSelectedText().equals(frame.getInputTextField().getText())) {
                frame.getInputTextField().setCaretPosition(frame.getInputTextField().getText().length());
            } else if (frame.getInputTextField().getCaretPosition() + 1 <= frame.getInputTextField().getText().length()) {
                frame.getInputTextField().setCaretPosition(frame.getInputTextField().getCaretPosition() + 1);
            }
            frame.getInputTextField().requestFocusInWindow();
        });
        frame.getArrowButtonList().get(0).addActionListener(l -> {//up
            if (historyDigit < 100 && frame.getHistoryList().size() > historyDigit + 1) {
                historyDigit++;
                frame.getInputTextField().setText(frame.getHistoryList().get(historyDigit));
            }
            frame.getInputTextField().requestFocusInWindow();
        });
        frame.getArrowButtonList().get(2).addActionListener(l -> {//down
            if (historyDigit > 0) {
                historyDigit--;
                frame.getInputTextField().setText(frame.getHistoryList().get(historyDigit));
            }
            frame.getInputTextField().requestFocusInWindow();
        });
        for (FunctionButton button : frame.getFunctionButtonList()) {
            if (button.getText().contains("()")) {
                button.addActionListener(l -> {
                    if (frame.getInputTextField().getSelectionStart() != frame.getInputTextField().getSelectionEnd()) {
                        int start = frame.getInputTextField().getSelectionStart();
                        frame.getInputTextField().setText(Utilities.removeFromString(frame.getInputTextField().getText(), start, frame.getInputTextField().getSelectionEnd()));
                        frame.getInputTextField().setCaretPosition(start);
                    }
                    int index = frame.getInputTextField().getCaretPosition();
                    String text = Utilities.addToString(frame.getInputTextField().getText(), button.getText().trim(), index);
                    frame.getInputTextField().setText(text);
                    if(button.getText().contains("log()")){
                        frame.getInputTextField().setCaretPosition(index + button.getText().trim().length() - 2);
                    }else{
                        frame.getInputTextField().setCaretPosition(index + button.getText().trim().length() - 1);
                    }
                    frame.getInputTextField().requestFocusInWindow();
                });
            } else {
                button.addActionListener(l -> {
                    if (frame.getInputTextField().getSelectionStart() != frame.getInputTextField().getSelectionEnd()) {
                        int start = frame.getInputTextField().getSelectionStart();
                        frame.getInputTextField().setText(Utilities.removeFromString(frame.getInputTextField().getText(), start, frame.getInputTextField().getSelectionEnd()));
                        frame.getInputTextField().setCaretPosition(start);
                    }
                    int index = frame.getInputTextField().getCaretPosition();
                    String text = Utilities.addToString(frame.getInputTextField().getText(), button.getText().trim(), index);
                    frame.getInputTextField().setText(text);
                    frame.getInputTextField().setCaretPosition(index + button.getText().trim().length());
                    frame.getInputTextField().requestFocusInWindow();

                    frame.getInputTextField().setText(analyzeDisplay());
                    frame.getInputTextField().setCaretPosition(newCaretPosition);
                    frame.getInputTextField().requestFocusInWindow();
                });
            }
        }
    }

    public class TextFieldListener implements DocumentListener {

        @Override
        public void insertUpdate(DocumentEvent e) {
            frame.getSaveButton().setVisible(frame.getInputTextField().getText().startsWith("f(x)="));
            if(frame.getInputTextField().getText().contains("f(")){
                frame.getFunctionPrevLabel().setText("f(x)="+frame.getSavedFunction());
            }else{
                frame.getFunctionPrevLabel().setText("");
            }
            if(frame.getInputTextField().getText().contains("x")){
                frame.getGraphButton().setText("Show graph");
            }else{
                frame.getGraphButton().setText("Graphing tool");
            }
            

            if (!isPiGame) {
                frame.updatePrev();
                if (isAutoChanged == false) {
                    SwingUtilities.invokeLater(updateString);
                } else {
                    isAutoChanged = false;
                }
            }
            //Pi-Game
            if (frame.getInputTextField().getText().equals("Ans314Ans")) {
                SwingUtilities.invokeLater(startPiGame);
            }
            if (Constants.PI.startsWith(frame.getInputTextField().getText()) && isPiGame) {
                currentPiScore++;
                frame.getResultLabel().setText("Pi Game: " + currentPiScore + "/" + frame.getPiHighScore());
            } else if (isPiGame) {
                if (frame.getInputTextField().getText().equals("3.14R")); else if (frame.getInputTextField().getText().equals("3.14RS")); else if (frame.getInputTextField().getText().equals("3.14RST")) {
                    frame.setPiHighScoreAndCheck(-1);
                    SwingUtilities.invokeLater(startPiGame);
                } else if (currentPiScore > frame.getPiHighScore()) {
                    frame.getResultLabel().setText("New High Score: " + currentPiScore);
                    SwingUtilities.invokeLater(showCorrectPi);
                } else {
                    frame.getResultLabel().setText("You Lost");
                    SwingUtilities.invokeLater(showCorrectPi);
                }
            }
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            frame.getSaveButton().setVisible(frame.getInputTextField().getText().startsWith("f(x)="));
            if(frame.getInputTextField().getText().contains("f(")){
                frame.getFunctionPrevLabel().setText("f(x)="+frame.getSavedFunction());
            }else{
                frame.getFunctionPrevLabel().setText("");
            }
            frame.updatePrev();
            if(frame.getInputTextField().getText().contains("x")){
                frame.getGraphButton().setText("Show graph");
            }else{
                frame.getGraphButton().setText("Graphing tool");
            }
            SwingUtilities.invokeLater(checkAndClear);
            if (!isPiGame) {
                SwingUtilities.invokeLater(setHelloWorld);
            }
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
        }
        Runnable updateString = () -> {
            frame.getInputTextField().setText(analyzeDisplay());
            frame.getInputTextField().setCaretPosition(newCaretPosition);
            if(selectCorrectDigitNext){
                frame.getInputTextField().setSelectionStart(currentPiScore + 2); 
                selectCorrectDigitNext=false;
            }
            frame.getInputTextField().requestFocusInWindow();
        };
        Runnable checkAndClear = () -> {
            if (frame.getInputTextField().getText().equals("")) {
                frame.getResultLabel().setForeground(Constants.Colors.FONT_COLOR);
                frame.getResultLabel().setText(frame.getStartUpText());
                frame.getPrevLabel().setText("");
                frame.setTitle("Calculator");
                frame.getResultLabel().setResult(new Result(BigDecimal.ZERO, new MathContext(0), false));
                frame.getInputTextField().requestFocusInWindow();
                isPiGame = false;
            }
        };
        Runnable setHelloWorld = () -> {
            if (!frame.getResultLabel().getText().contains("You") && !frame.getResultLabel().getText().contains(":") && !isCalculating) {
                frame.getResultLabel().setText(frame.getStartUpText());
                previousString = frame.getInputTextField().getText();
            }
        };
        //Pi-Game
        Runnable startPiGame = () -> {
            isPiGame = true;
            frame.getInputTextField().setText("3.14");
            currentPiScore = 2;
            frame.getResultLabel().setForeground(Color.GRAY);
            frame.getResultLabel().setText("Pi Game: " + currentPiScore + "/" + frame.getPiHighScore());
        };
        Runnable showCorrectPi = () -> {
            frame.setPiHighScoreAndCheck(currentPiScore);
            isPiGame = false;
            selectCorrectDigitNext=true;
            frame.getInputTextField().setText(Constants.PI.substring(0, currentPiScore + 3));
            int restartResult = JOptionPane.showConfirmDialog(frame, "restart?");
            if (restartResult == 0) {
                SwingUtilities.invokeLater(startPiGame);
            } else if (restartResult == 1) {
                frame.getInputTextField().setText("");
                frame.getResultLabel().setText(frame.getStartUpText());
                frame.setTitle("Calculator");
                frame.getInputTextField().requestFocusInWindow();
                isPiGame = false;
            }
        };
    }

    public String analyzeDisplay() {
        String displayString = frame.getInputTextField().getText();

        int newOpenIndex = getIndexOfNewChar('(', displayString, previousString);
        int newCloseIndex = getIndexOfNewChar(')', displayString, previousString);
        int caretPosition = frame.getInputTextField().getCaretPosition();

        //close Paranthese
        if (newOpenIndex != -1 && !isParantheseCorrect(displayString)) {
            newCaretPosition = newOpenIndex + 1;
            if (newOpenIndex == 0
                    || newOpenIndex == displayString.length()) {
                displayString += ")";
            } else {
                displayString = Utilities.addToString(displayString, ")", newOpenIndex + 1);
            }
        }//skip Paranthese
        else if (newCloseIndex != -1 && displayString.charAt(caretPosition - 1) == ')' && (displayString + " ").charAt(caretPosition) == ')') {
            displayString = Utilities.removeFromString(displayString, caretPosition);
            newCaretPosition = caretPosition;
        }//add opening paranthese
        else if (newCloseIndex != -1 && !isParantheseCorrect(displayString) && isParantheseCorrect("(" + displayString)) {
            newCaretPosition = newCloseIndex + 2;
            displayString = "(" + displayString;
        }//put everything in parantheses if everything is selected
        else if (displayString.equals("(")) {
            displayString = "(" + beforeReplaceValue + ")";
            newCaretPosition = displayString.length();
        }//continuesif not replace Array is typed
        else if (Arrays.asList(Constants.NOT_REPLACE_ARRAY).contains(" " + displayString + " ")) {
            displayString = "(" + beforeReplaceValue + ")" + displayString;
            newCaretPosition = displayString.length();
        } else {
            newCaretPosition = frame.getInputTextField().getCaretPosition();
        }
        if (!displayString.equals("(")) {
            beforeReplaceValue = displayString;
        }
        previousString = displayString;
        isAutoChanged = true;

        return displayString;
    }

    public TextFieldListener getTextFieldListener() {
        return new TextFieldListener();
    }

    public int getIndexOfNewChar(char character, String currentString, String prevoiusString) {
        if (currentString.equals(prevoiusString)) {
            return -1;
        }
        if (prevoiusString.length() + 1 != currentString.length()) {
            return -1;
        }
        int i = 0;
        while ((currentString + " ").startsWith((prevoiusString + " ").substring(0, i)) && i <= currentString.length() && i <= prevoiusString.length()) {
            i++;
        }
        if (currentString.charAt(i - 1) == character) {
            return i - 1;
        }
        return -1;
    }

    public boolean isParantheseCorrect(String inputString) {
        int counter = 0;
        for (char character : inputString.toCharArray()) {
            if (character == '(') {
                counter++;
            }
            if (character == ')') {
                counter--;
            }
            if (counter < 0) {
                return false;
            }
        }
        return counter == 0;
    }
}
