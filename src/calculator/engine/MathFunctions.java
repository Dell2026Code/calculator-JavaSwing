package calculator.engine;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

public final class MathFunctions {

    public static final BigDecimal ZERO = BigDecimal.ZERO;
    public static final BigDecimal HUNDRED = new BigDecimal("100");
    public static final int SCALE = 12;
    public static final BigDecimal PI = new BigDecimal("3.14159265358979323846264338327950288419716939937510");
    public static final BigDecimal E = new BigDecimal("2.71828182845904523536028747135266249775724709369995");

    private MathFunctions() {
    }

    public static BigDecimal applyFunction(String name, BigDecimal x, AngleMode angleMode) {
        double value = x.doubleValue();
        if ("ln".equals(name)) {
            if (x.compareTo(ZERO) <= 0) {
                throw new IllegalArgumentException("ln of non-positive number");
            }
            return fromDouble(Math.log(value));
        }
        if ("log".equals(name)) {
            if (x.compareTo(ZERO) <= 0) {
                throw new IllegalArgumentException("log of non-positive number");
            }
            return fromDouble(Math.log10(value));
        }
        double radians = angleMode == AngleMode.DEG ? Math.toRadians(value) : value;
        if ("sin".equals(name)) {
            return fromDouble(Math.sin(radians));
        }
        if ("cos".equals(name)) {
            return fromDouble(Math.cos(radians));
        }
        if ("tan".equals(name)) {
            return fromDouble(Math.tan(radians));
        }
        if ("cot".equals(name)) {
            double tan = Math.tan(radians);
            if (Math.abs(tan) < 1e-12) {
                throw new IllegalArgumentException("cot undefined");
            }
            return fromDouble(1.0 / tan);
        }

        double inverse;
        if ("arcsin".equals(name)) {
            if (value < -1 || value > 1) {
                throw new IllegalArgumentException("arcsin domain error");
            }
            inverse = Math.asin(value);
        } else if ("arccos".equals(name)) {
            if (value < -1 || value > 1) {
                throw new IllegalArgumentException("arccos domain error");
            }
            inverse = Math.acos(value);
        } else if ("arctan".equals(name)) {
            inverse = Math.atan(value);
        } else if ("arccot".equals(name)) {
            inverse = Math.atan2(1.0, value);
        } else {
            throw new IllegalArgumentException("unknown function");
        }
        if (angleMode == AngleMode.DEG) {
            inverse = Math.toDegrees(inverse);
        }
        return fromDouble(inverse);
    }

    public static BigDecimal applyBinaryFunction(String op, BigDecimal left, BigDecimal right) {
        if ("n√".equals(op)) {
            if (left.compareTo(ZERO) <= 0) {
                throw new IllegalArgumentException("invalid root degree");
            }
            if (right.compareTo(ZERO) < 0) {
                throw new IllegalArgumentException("negative radicand");
            }
            return fromDouble(Math.pow(right.doubleValue(), 1.0 / left.doubleValue()));
        }

        BigInteger n = toInteger(left, "n must be an integer");
        BigInteger r = toInteger(right, "r must be an integer");
        if (n.signum() < 0 || r.signum() < 0 || n.compareTo(r) < 0) {
            throw new IllegalArgumentException("invalid n or r");
        }
        BigInteger result;
        if ("nPr".equals(op)) {
            result = factorialOf(n).divide(factorialOf(n.subtract(r)));
        } else {
            result = factorialOf(n).divide(factorialOf(r).multiply(factorialOf(n.subtract(r))));
        }
        return new BigDecimal(result);
    }

    public static BigDecimal power(BigDecimal base, BigDecimal exponent) {
        try {
            int exp = exponent.intValueExact();
            if (exp >= 0 && exp <= 1000) {
                return base.pow(exp);
            }
        } catch (ArithmeticException ignored) {
            // use double power for non-integer or very large exponents
        }
        return fromDouble(Math.pow(base.doubleValue(), exponent.doubleValue()));
    }

    public static BigDecimal factorial(BigDecimal value) {
        BigInteger n = toInteger(value, "factorial requires an integer");
        return new BigDecimal(factorialOf(n));
    }

    public static BigInteger factorialOf(BigInteger n) {
        if (n.signum() < 0) {
            throw new IllegalArgumentException("negative factorial");
        }
        if (n.compareTo(BigInteger.valueOf(1000)) > 0) {
            throw new IllegalArgumentException("factorial too large");
        }
        BigInteger result = BigInteger.ONE;
        for (BigInteger i = BigInteger.ONE; i.compareTo(n) <= 0; i = i.add(BigInteger.ONE)) {
            result = result.multiply(i);
        }
        return result;
    }

    public static BigInteger toInteger(BigDecimal value, String message) {
        try {
            return value.toBigIntegerExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(message);
        }
    }

    public static BigDecimal fromDouble(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("math error");
        }
        return new BigDecimal(String.valueOf(value))
                .setScale(SCALE, RoundingMode.HALF_UP)
                .stripTrailingZeros();
    }
}
