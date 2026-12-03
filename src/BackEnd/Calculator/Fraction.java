package BackEnd.Calculator;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

public class Fraction {

    
    private BigDecimal numerator;
    private BigDecimal denominator;

    public Fraction(BigDecimal numerator, BigDecimal denominator) {
        this.numerator = numerator;
        this.denominator = denominator;
    }

    public Fraction(BigInteger numerator, BigInteger denominator) {
        this.numerator = new BigDecimal(numerator);
        this.denominator = new BigDecimal(denominator);
    }

    public Fraction(Fraction fraction) {
        this.numerator = fraction.getNumerator();
        this.denominator = fraction.getDenominator();
    }

    public BigDecimal getDecimal(MathContext mc) {
        return numerator.divide(denominator, mc);
    }

    public BigDecimal getNumerator() {
        return numerator;
    }

    public BigDecimal getDenominator() {
        return denominator;
    }

    public static Fraction toFraction(BigDecimal value, MathContext mc, String parentName) {
        if (value.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0) {
            return new Fraction(value, BigDecimal.ONE);
        }
        final BigDecimal originalValue = value;
        final double accuracy = 2 * Math.pow(10, (-mc.getPrecision()));
        final long startTime = System.currentTimeMillis();
        if (accuracy <= 0.0 || accuracy >= 1.0) {
            throw new IllegalArgumentException("accuracy must be > 0 and < 1. : " + accuracy);
        }
        int sign = value.compareTo(BigDecimal.ZERO);
        if (sign < 0) {
            value = value.multiply(new BigDecimal(-1));
        }

        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return new Fraction(BigDecimal.ZERO, BigDecimal.ONE);
        }

        BigDecimal maxError = value.equals(BigDecimal.ZERO) ? new BigDecimal(accuracy) : value.multiply(new BigDecimal(accuracy));
        if (isZero(value, mc)) {
            return new Fraction(BigDecimal.ZERO, BigDecimal.ONE);
        }

        BigInteger higherNum = value.toBigInteger();
        BigInteger higherDen = BigInteger.ONE;

        BigInteger lowerNum = value.toBigInteger().add(BigInteger.ONE);
        BigInteger lowerDen = BigInteger.ONE;

        BigInteger middleNum;
        BigInteger middleDen;

        while (true) {
            middleNum = higherNum.add(lowerNum);
            middleDen = higherDen.add(lowerDen);

            if (value.compareTo(new BigDecimal(middleNum).divide(new BigDecimal(middleDen), mc)) > 0) {
                higherNum = middleNum;
                higherDen = middleDen;
            } else {
                lowerNum = middleNum;
                lowerDen = middleDen;
            }
            if (value.compareTo(new BigDecimal(middleNum).divide(new BigDecimal(middleDen), mc)) == 0) {
                return new Fraction(new BigDecimal(middleNum).multiply(new BigDecimal(sign)), new BigDecimal(middleDen));
            } else if (value.add(maxError).compareTo(new BigDecimal(middleNum).divide(new BigDecimal(middleDen), mc)) > 0 && value.subtract(maxError).compareTo(new BigDecimal(middleNum).divide(new BigDecimal(middleDen), mc)) < 0) {
                return new Fraction(new BigDecimal(middleNum).multiply(new BigDecimal(sign)), new BigDecimal(middleDen));
            }
            if (System.currentTimeMillis() - startTime > 300) {
                System.err.println("Fraction Overtime: ("+parentName+")");
                return new Fraction(originalValue, BigDecimal.ONE);
            }
        }
    }

    public void add(Fraction f) {
        denominator = denominator.multiply(f.getDenominator());
        numerator = numerator.multiply(f.getNumerator()).add(f.getNumerator().multiply(denominator));
    }

    @Override
    public String toString() {
        if (denominator.equals(BigDecimal.ONE)) {
            return numerator + "";
        }
        return numerator + "/" + denominator;
    }

    public static boolean isZero(BigDecimal number, MathContext mc) {
        String s = "20E-" + (mc.getPrecision());
        BigDecimal accuracy = new BigDecimal(s);
        return number.abs().compareTo(accuracy.abs()) < 0;
    }
}
