package BackEnd.Calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class Utilities {

    public static int getIndexOfBracetForward(String parantheseString, int startIndex) {
        if (startIndex > parantheseString.length() || startIndex < 0) {
            throw new IllegalArgumentException("StartIndex: " + startIndex + " is out of Bounds for Length: " + parantheseString.length());
        }
        if (parantheseString.charAt(startIndex) != '[') {
            throw new IllegalArgumentException("Character at startIndex != [ : " + parantheseString.charAt(startIndex) + " String is: " + parantheseString);
        }
        int pCounter = 0;
        int i = startIndex;
        while (i < parantheseString.length()) {
            if (parantheseString.charAt(i) == '[') {
                pCounter++;
            } else if (parantheseString.charAt(i) == ']') {
                pCounter--;
            }
            if (pCounter == 0) {
                return i;
            }
            i++;
        }
        return 255;
    }

    public static int getIndexOfParanthesesBackward(String parantheseString, int startIndex) {
        if (startIndex > parantheseString.length() || startIndex < 0) {
            throw new IllegalArgumentException("StartIndex: " + startIndex + " is out of Bounds for Length: " + parantheseString.length());
        }
        if (parantheseString.charAt(startIndex) != ')') {
            throw new IllegalArgumentException("Character at startIndex != ) : " + parantheseString.charAt(startIndex) + " String is: " + parantheseString);
        }
        int pCounter = 0;
        int i = startIndex;
        while (i >= 0) {
            if (parantheseString.charAt(i) == ')') {
                pCounter++;
            } else if (parantheseString.charAt(i) == '(') {
                pCounter--;
            }
            if (pCounter == 0) {
                return i;
            }
            i--;
        }
        return 255;
    }

    public static int getIndexOfParanthesesForward(String parantheseString, int startIndex) {
        if (startIndex > parantheseString.length() || startIndex < 0) {
            throw new IllegalArgumentException("StartIndex: " + startIndex + " is out of Bounds for Length: " + parantheseString.length());
        }
        if (parantheseString.charAt(startIndex) != '(') {
            throw new IllegalArgumentException("Character at startIndex != ( : " + parantheseString.charAt(startIndex) + " String is: " + parantheseString);
        }
        int pCounter = 0;
        int i = startIndex;
        while (i < parantheseString.length()) {
            if (parantheseString.charAt(i) == '(') {
                pCounter++;
            } else if (parantheseString.charAt(i) == ')') {
                pCounter--;
            }
            if (pCounter == 0) {
                return i;
            }
            i++;
        }
        return 255;
    }

    public static int getIndexOfStartOfNumber(String numberString, int startIndex) {
        if (startIndex > numberString.length() || startIndex < 0) {
            throw new IllegalArgumentException("StartIndex: " + startIndex + " is out of Bounds for Length: " + numberString.length());
        }
        if (!Character.isDigit(numberString.charAt(startIndex))) {
            throw new IllegalArgumentException("Character at startIndex is not a number : " + numberString.charAt(startIndex) + " String is: " + numberString);
        }
        int i = startIndex;
        while (i > 0 && (Character.isDigit(numberString.charAt(i)) || numberString.charAt(i) == 'E' || numberString.charAt(i) == '.' || (numberString.charAt(i) == '-' && (" " + numberString).charAt(i) == 'E'))) {
            i--;
        }
        return i + 1;
    }

    public static int getIndexOfEndOfNumber(String numberString, int startIndex) {
        if (startIndex > numberString.length() || startIndex < 0) {
            throw new IllegalArgumentException("StartIndex: " + startIndex + " is out of Bounds for Length: " + numberString.length());
        }
        if (!Character.isDigit(numberString.charAt(startIndex))) {
            throw new IllegalArgumentException("Character at startIndex is not a number : " + numberString.charAt(startIndex) + " String is: " + numberString);
        }
        int i = startIndex;
        while (i > 0 && (Character.isDigit(numberString.charAt(i)) || numberString.charAt(i) == 'E' || numberString.charAt(i) == '.' || (numberString.charAt(i) == '-' && (" " + numberString).charAt(i) == 'E'))) {
            i++;
        }
        return i - 1;
    }

    public static String removeFromString(String originalString, int index) {
        if (index < 0 || index > originalString.length()) {
            throw new IllegalArgumentException("index: " + index + " out of Bounds to removeFromString()");
        }
        return originalString.substring(0, index) + originalString.substring(index + 1, originalString.length());
    }

    public static String removeFromString(String originalString, int startIndex, int endIndex) {
        if (startIndex < 0 || endIndex > originalString.length() || startIndex >= endIndex) {
            throw new IllegalArgumentException("index: " + startIndex + " or " + endIndex + " out of Bounds to removeFromString()");
        }
        return originalString.substring(0, startIndex) + originalString.substring(endIndex, originalString.length());
    }

    public static String addToString(String originalString, String pSymbol, int index) {
        if (index < 0 || index > originalString.length()) {
            throw new IllegalArgumentException("index: " + index + " out of bounds for length: " + originalString.length());
        }
        if (originalString.equals("")) {
            return pSymbol;
        }
        if (pSymbol.equals("")) {
            return originalString;
        }
        if (index == 0) {
            return pSymbol + originalString;
        }
        if (index >= originalString.length()) {
            return originalString + pSymbol;
        }
        return originalString.substring(0, index) + pSymbol + originalString.substring(index, originalString.length());
    }

    public static String replaceInString(String originalString, int index, char replacement) {
        if (index < 0 || index > originalString.length() - 1) {
            throw new IllegalArgumentException("index: " + index + " out of bounds for length: " + originalString.length());
        }
        if (index == 0) {
            return replacement + originalString.substring(index + 1, originalString.length());
        }
        if (index == originalString.length()) {
            return originalString.substring(0, originalString.length() - 1) + replacement;
        }
        return originalString.substring(0, index) + replacement + originalString.substring(index + 1, originalString.length());
    }

    public static double round(double number, double precision) {
        int decimalPlaces = (int) Math.max(0, -Math.log10(precision));
        BigDecimal bd = BigDecimal.valueOf(number);
        bd = bd.setScale(decimalPlaces, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public static BigDecimal ln(BigDecimal x, MathContext mc) {
        if (x.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("ln(x) undefined for x <= 0");
        }
        BigDecimal one = BigDecimal.ONE;
        BigDecimal xMinusOne = x.subtract(one);
        BigDecimal term = xMinusOne;
        BigDecimal result = BigDecimal.ZERO;
        for (int i = 1; i <= 50; i++) {
            BigDecimal divisor = new BigDecimal(i);
            BigDecimal currentTerm = term.divide(divisor, mc);
            result = (i % 2 == 0) ? result.subtract(currentTerm) : result.add(currentTerm);
            term = term.multiply(xMinusOne, mc);
        }
        return result;
    }
}
