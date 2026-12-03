package Old;

import BackEnd.Calculator.StringCalculator;
import java.util.*;
import javax.swing.JPanel;

/* 
 * Known errors:
 * -x^2+x-0.2=0
 */
public class EquationSolver_Old extends JPanel {

    public String leftPart;
    public String rightPart;
    public long min;
    public long max;
    public double precision;
    public ArrayList<Double> solutions;
    public ArrayList<Integer> correctSolutions;
    public ArrayList<Integer> incorrectSolutions;

    public EquationSolver_Old(String equationToSolve, long min, long max, double precision) {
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

    private void findIntegerSolutions() {
        int previousPosition = 0;
        int position;
        double leftResult = 0;
        double rightResult = 0;

        for (double i = min; i < max; i++) {
            try {
                leftResult = new StringCalculator(leftPart.replaceAll("x", "(" + i + ")")).getDoubleResult();
            } catch (Exception e) {
            }
            try {
                rightResult = new StringCalculator(rightPart.replaceAll("x", "(" + i + ")")).getDoubleResult();
            } catch (Exception e) {
            }
            if (leftResult > rightResult) {
                position = 1;
            } else {
                position = -1;
            }
            if (previousPosition != 0 && previousPosition != position) {
                incorrectSolutions.add(solutions.size());
                solutions.add(i - 1);
            } else if (rightResult == leftResult) {
                correctSolutions.add(solutions.size());
                solutions.add(i);
            }
            previousPosition = position;
        }

    }

    private void findPreciseDoubles() {
        while (!incorrectSolutions.isEmpty()) {
            for (int i = 0; i < incorrectSolutions.size(); i++) {
                solutions.set(incorrectSolutions.get(i), findPreciseDouble(solutions.get(incorrectSolutions.get(i))));
                correctSolutions.add(incorrectSolutions.get(i));
                incorrectSolutions.remove(i);
                i--;
            }
        }
    }

    private double findPreciseDouble(double number) {
        number++;
        /*         Fraction lowerValue = new Fraction(number, 1);
        Fraction upperValue = new Fraction(number + 1, 1);
        Fraction middleValue = new Fraction(lowerValue.getNumerator() + upperValue.getNumerator(), upperValue.getDenominator() + lowerValue.getDenominator());
        int i=0;
        while (!isSolution(middleValue.getDecimal())&&i<1000) {  
            if (number > middleValue.getDecimal()) {
                lowerValue = middleValue;
            } else {
                upperValue = middleValue;
            }
            middleValue = new Fraction(lowerValue.getNumerator() + upperValue.getNumerator(), upperValue.getDenominator() + lowerValue.getDenominator());
            Systemprintln(middleValue.getDecimal());
            if(i==10)
                System.exit(1);
            i++;
        } 
        return middleValue.getDecimal();
         */
 /* int higherNum = (int) number;
        int higherDen = 1;

        int lowerNum = (int)number+1;
        int lowerDen = 1;

        int middleNum;
        int middleDen;

        while (true) {
            middleNum = higherNum+lowerNum;
            middleDen = higherDen+lowerDen;

            if (number > middleNum/middleDen) {
                higherNum = middleNum;
                higherDen = middleDen;
            } else {
                lowerNum = middleNum;
                lowerDen = middleDen;
            }
            if (isSolution(number)) {
                return middleNum/middleDen;
            } 
        } */
        for (double i = 1; i < 13; i++) {
            double leftResult = 0;
            double rightResult = 0;
            int position;
            int previousPosition = 0;
            for (double j = 0; j < 10; j++) {
                double inputNumber = j * Math.pow(10, -1 * i);
                try {
                    leftResult = new StringCalculator(leftPart.replaceAll("x", "(" + inputNumber + ")")).getDoubleResult();
                } catch (Exception e) {
                }
                try {
                    rightResult = new StringCalculator(rightPart.replaceAll("x", "(" + inputNumber + ")")).getDoubleResult();
                } catch (Exception e) {
                }
                if (leftResult > rightResult) {
                    position = 1;
                } else {
                    position = -1;
                }
                if (previousPosition != 0 && previousPosition != position) {
                    incorrectSolutions.add(solutions.size());
                    solutions.add(inputNumber);
                    break;
                } else if (isSolution(inputNumber)) {
                    correctSolutions.add(solutions.size());
                    solutions.add(inputNumber);
                    break;
                }
                previousPosition = position;

            }
        }
        return 0;
    }

    private boolean isSolution(double value) {
        double leftResult;
        double rightResult;
        try {
            leftResult = new StringCalculator(leftPart.replaceAll("x", "(" + value + ")")).getDoubleResult();
            rightResult = new StringCalculator(rightPart.replaceAll("x", "(" + value + ")")).getDoubleResult();
        } catch (Exception e) {
            return false;
        }
        return leftResult == rightResult;
    }

    public ArrayList<Double> getSolutions() {
        return solutions;
    }

    /*     private class Fraction {

        double num;
        double den;

        public Fraction(double num, double den) {
            this.num = num;
            this.den = den;
        }

        public double getDenominator() {
            return den;
        }

        public double getNumerator() {
            return num;
        }

        public double getDecimal() {
            return num / den;
        }
    } */
/*     public static void main(String[] args) {
        new EquationSolverOld("-x^2+x+3=2x", -10, 10, 1).getSolutions();
    } */
}
