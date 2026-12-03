package BackEnd.Calculator;

import GUI.MainFrame;
import java.util.*;

public class EquationSolver {

    public String leftPart;
    public String rightPart;
    public String finalEquation;
    public long min;
    public long max;
    public double precision;
    public ArrayList<Double> solutions;
    public MainFrame frame;

    public EquationSolver(String equationToSolve, long min, long max, double precision, MainFrame frame) {
        super();
        this.min = min;
        this.max = max;
        this.precision = precision;
        this.frame = frame;
        solutions = new ArrayList<>();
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
        if(leftPart.endsWith("(x)")&&(leftPart.trim().length()==4||(Character.isDigit(leftPart.charAt(leftPart.trim().length()-4))&&Character.isAlphabetic(leftPart.trim().charAt(0))&&Character.isDigit(leftPart.trim().charAt(1)))))
            leftPart= "0";
        rightPart = equationToSolve.substring(equalPosition + 1, equationToSolve.length());
        finalEquation = leftPart + "-(" + rightPart + ")";
    }

    public EquationSolver(String equationToSolve, long min, long max, double precision) {
        this(equationToSolve, min, max, precision, null);
    }

    private void linearRootSearch() {
        long startTime = System.currentTimeMillis();
        Integer lastSign = null;
        int sign;
        for (double d = min / precision; d < max / precision; d++) {
            Double temporaryResult;
            try {
                temporaryResult = new StringCalculatorD(finalEquation.replaceAll("x", "(" + d * precision + ")"), frame.isRadiants(), frame.getSavedFunction()).getDoubleResult();
            } catch (Exception e) {
                temporaryResult = null;
            }
            if (temporaryResult == null) {
                lastSign = null;
                continue;
            }
            if (temporaryResult == 0) {
                sign = 0;
            } else {
                sign = (int) (temporaryResult / Math.abs(temporaryResult));
            }
            if (temporaryResult == 0) {
                solutions.add(d * precision);
            } else if (sign == 0) {
                solutions.add(d * precision);
            } else if (lastSign != null && sign != lastSign && lastSign != 0) {
                if (lastSign == 1) {
                    solutions.add(d * precision - precision);
                } else {
                    solutions.add(d * precision);
                }
            }
            lastSign = sign;
            if (frame != null && d * precision % 1 == 0) {
                long interval = max - min;
                double newd = d * precision - min;
                double val = newd / interval;
                if ((val * 100) % 1 == 0) {
                    frame.setTitle(frame.getInputTextField().getText() + " Solving: " + (int) (val * 100) + "%");
                }
            }
        }

        if (frame != null) {
            frame.setTitle(frame.getInputTextField().getText() + " (" + (System.currentTimeMillis() - startTime) / 1000.0 + "s)");
            frame.getGraphButton().setText("Show Graph");
        }
    }

    public ArrayList<Double> getSolutions() {
        linearRootSearch();
        return solutions;
    }
}
