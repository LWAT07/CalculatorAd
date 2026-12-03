package BackEnd.Calculator;

import java.math.BigDecimal;

import ch.obermuhlner.math.big.BigDecimalMath;
import java.math.MathContext;

public class Result {

    private final BigDecimal decimal;
    private final Fraction fraction;
    private final MathContext mathContext;
    private final boolean piPossible;

    private final String formatedFraction;

    public Result(BigDecimal value, MathContext mathContext, boolean piPossible) {
        this.mathContext = mathContext;
        this.piPossible = piPossible;
        decimal = value;
        if (value.remainder(BigDecimal.ONE).equals(BigDecimal.ZERO) && !("" + value.doubleValue()).contains("E")) {
            fraction = new Fraction(value, BigDecimal.ONE);
        } else if (!("" + value.doubleValue()).contains("E") && this.piPossible == false) {
            fraction = Fraction.toFraction(value, mathContext, "Result constructor");
        } else {
            fraction = new Fraction(value, BigDecimal.ONE);
        }
        formatedFraction = setFormatedFraction();
    }

    public BigDecimal getDecimal() {
        return decimal;
    }

    public Fraction getFraction() {
        return fraction;
    }

    public MathContext getMathContext() {
        return mathContext;
    }

    public String getFormatedFraction() {
        return formatedFraction;
    }

    public final String setFormatedFraction() {
        if (Fraction.isZero(decimal, mathContext)) {
            return "0";
        }
        if (piPossible) {
            if (decimal.equals(BigDecimalMath.pi(mathContext))) {
                return "π";
            }
            if (decimal.multiply(new BigDecimal(-1)).equals(BigDecimalMath.pi(mathContext))) {
                return "-π";
            }

            if (decimal.remainder(BigDecimalMath.pi(mathContext)).compareTo(new BigDecimal(0)) == 0 && !decimal.equals(BigDecimalMath.pi(mathContext))) {
                if(decimal.divide(BigDecimalMath.pi(mathContext), mathContext).intValue()==1){
                    return "π";
                }else if(decimal.divide(BigDecimalMath.pi(mathContext), mathContext).intValue()==-1){
                    return "-π";
                }
                return decimal.divide(BigDecimalMath.pi(mathContext), mathContext).intValue() + "π";
            }

            if (decimal.multiply(BigDecimalMath.pi(mathContext), mathContext).remainder(BigDecimal.ONE, mathContext).compareTo(new BigDecimal(0)) == 0) {
                if (decimal.multiply(BigDecimalMath.pi(mathContext), mathContext).toBigInteger().toString().length() < 5) {
                    return decimal.multiply(BigDecimalMath.pi(mathContext), mathContext).toBigInteger().toString() + "/π";
                }
            }

            MathContext mc = new MathContext(mathContext.getPrecision() - 1);
            BigDecimal multiplicant = decimal.divide(BigDecimalMath.pi(mc), mc);
            Fraction f;
            try {
                f = Fraction.toFraction(multiplicant, mc, "Calculating With Pi");
            } catch (Exception e) {
                return fraction.toString();
            }
            if (f.getNumerator().equals(BigDecimal.ONE)) {
                return "π/" + f.getDenominator();
            }
            if ((""+f.getNumerator()).trim().length() <= 6 && (""+f.getDenominator()).trim().length() <= 6) {
                return f.getNumerator() + "π/" + f.getDenominator();
            }
        }
        if (fraction.getNumerator().compareTo(new BigDecimal(10000)) <= 0 && fraction.getDenominator().compareTo(new BigDecimal(10000)) <= 0) {
            return fraction.toString();
        }
        return getFormatedResult();
    }

    public String getFormatedResult() {
        if (Fraction.isZero(decimal, mathContext)) {
            return "0";
        }
        if ((decimal.doubleValue() + "").endsWith(".0")) {
            return (decimal.doubleValue() + "").substring(0, (decimal.doubleValue() + "").length() - 2);
        }
        if (("" + decimal.doubleValue()).contains("E")) {
            String s = decimal.doubleValue() + "";
            int eIndex = s.indexOf('E');
            String exponent = s.substring(eIndex + 1, s.length());
            String base = s.substring(0, eIndex);
            if (base.contains(".0")) {
                base = base.substring(0, base.length() - 2);
            }
            return base + "*10" + superscript(exponent);
        }
        return decimal.doubleValue() + "";
    }

    private String superscript(String str) {
        str = str.replaceAll("0", "⁰");
        str = str.replaceAll("1", "¹");
        str = str.replaceAll("2", "²");
        str = str.replaceAll("3", "³");
        str = str.replaceAll("4", "⁴");
        str = str.replaceAll("5", "⁵");
        str = str.replaceAll("6", "⁶");
        str = str.replaceAll("7", "⁷");
        str = str.replaceAll("8", "⁸");
        str = str.replaceAll("9", "⁹");
        str = str.replaceAll("-", "⁻");
        return str;
    }
}
