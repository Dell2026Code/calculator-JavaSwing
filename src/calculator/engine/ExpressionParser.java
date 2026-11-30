package calculator.engine;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static calculator.engine.MathFunctions.*;

public class ExpressionParser {

    private final String text;
    private final AngleMode angleMode;
    private int pos = 0;

    public ExpressionParser(String text, AngleMode angleMode) {
        this.text = text;
        this.angleMode = angleMode;
    }

    public BigDecimal parse() {
        skipSpaces();
        if (pos >= text.length()) {
            throw new IllegalArgumentException("empty expression");
        }
        BigDecimal value = parseExpression();
        skipSpaces();
        if (pos < text.length()) {
            throw new IllegalArgumentException("unexpected character");
        }
        return value;
    }

    private BigDecimal parseExpression() {
        BigDecimal value = parseTerm(null);
        while (true) {
            skipSpaces();
            if (pos >= text.length()) {
                break;
            }
            char c = text.charAt(pos);
            if (c == '+' || c == '-' || c == '−') {
                boolean subtract = c == '-' || c == '−';
                pos++;
                BigDecimal right = parseTerm(value);
                value = subtract ? value.subtract(right) : value.add(right);
            } else {
                break;
            }
        }
        return value;
    }

    private BigDecimal parseTerm(BigDecimal percentBase) {
        BigDecimal value = parsePower(percentBase);
        while (true) {
            skipSpaces();
            if (pos >= text.length()) {
                break;
            }

            if (text.startsWith("n√", pos) || text.startsWith("nPr", pos) || text.startsWith("nCr", pos)) {
                String op;
                if (text.startsWith("n√", pos)) {
                    op = "n√";
                } else if (text.startsWith("nPr", pos)) {
                    op = "nPr";
                } else {
                    op = "nCr";
                }
                pos += op.length();
                BigDecimal right = parsePower(null);
                value = applyBinaryFunction(op, value, right);
                continue;
            }

            char c = text.charAt(pos);
            if (c == '×' || c == '÷' || c == '*' || c == '/') {
                boolean divide = c == '÷' || c == '/';
                pos++;
                BigDecimal right = parsePower(null);
                if (divide && right.compareTo(ZERO) == 0) {
                    throw new ArithmeticException("divide by zero");
                }
                value = divide
                        ? value.divide(right, SCALE, RoundingMode.HALF_UP)
                        : value.multiply(right);
            } else {
                break;
            }
        }
        return value;
    }

    private BigDecimal parsePower(BigDecimal percentBase) {
        BigDecimal value = parseFactor(percentBase);
        skipSpaces();
        if (pos < text.length() && text.charAt(pos) == '^') {
            pos++;
            BigDecimal exponent = parsePower(null);
            value = power(value, exponent);
        }
        return value;
    }

    private BigDecimal parseFactor(BigDecimal percentBase) {
        skipSpaces();
        boolean negative = false;
        while (pos < text.length()) {
            char c = text.charAt(pos);
            if (c == '+') {
                pos++;
            } else if (c == '-' || c == '−') {
                negative = !negative;
                pos++;
            } else {
                break;
            }
            skipSpaces();
        }

        BigDecimal value = parsePrimary();
        if (negative) {
            value = value.negate();
        }

        while (true) {
            skipSpaces();
            if (pos >= text.length()) {
                break;
            }
            char c = text.charAt(pos);
            if (c == '²') {
                value = value.multiply(value);
                pos++;
            } else if (c == '%') {
                if (percentBase != null) {
                    value = percentBase.multiply(value).divide(HUNDRED, SCALE, RoundingMode.HALF_UP);
                } else {
                    value = value.divide(HUNDRED, SCALE, RoundingMode.HALF_UP);
                }
                pos++;
            } else if (c == '!') {
                value = factorial(value);
                pos++;
            } else {
                break;
            }
        }
        return value;
    }

    private BigDecimal parsePrimary() {
        skipSpaces();
        if (pos >= text.length()) {
            throw new IllegalArgumentException("unexpected end");
        }
        char c = text.charAt(pos);

        if (c == '(') {
            pos++;
            BigDecimal value = parseExpression();
            skipSpaces();
            expect(')');
            return value;
        }

        if (c == '√') {
            pos++;
            skipSpaces();
            expect('(');
            BigDecimal value = parseExpression();
            skipSpaces();
            expect(')');
            if (value.compareTo(ZERO) < 0) {
                throw new IllegalArgumentException("negative square root");
            }
            return fromDouble(Math.sqrt(value.doubleValue()));
        }

        if (Character.isLetter(c) || c == 'π') {
            int start = pos;
            while (pos < text.length()) {
                char letter = text.charAt(pos);
                if (Character.isLetter(letter) || letter == 'π') {
                    pos++;
                } else {
                    break;
                }
            }
            String name = text.substring(start, pos);
            if ("π".equals(name)) {
                return PI;
            }
            if ("e".equals(name)) {
                return E;
            }
            if ("sin".equals(name) || "cos".equals(name) || "tan".equals(name)
                    || "ln".equals(name) || "log".equals(name)
                    || "cot".equals(name) || "arcsin".equals(name) || "arccos".equals(name)
                    || "arctan".equals(name) || "arccot".equals(name)) {
                skipSpaces();
                expect('(');
                BigDecimal argument = parseExpression();
                skipSpaces();
                expect(')');
                return applyFunction(name, argument, angleMode);
            }
            throw new IllegalArgumentException("unknown function: " + name);
        }

        return parseNumber();
    }

    private BigDecimal parseNumber() {
        int start = pos;
        while (pos < text.length()) {
            char c = text.charAt(pos);
            if (Character.isDigit(c) || c == '.') {
                pos++;
            } else {
                break;
            }
        }
        if (start == pos) {
            throw new IllegalArgumentException("number expected");
        }
        String number = text.substring(start, pos);
        if (".".equals(number)) {
            throw new IllegalArgumentException("invalid number");
        }
        if (number.startsWith(".")) {
            number = "0" + number;
        }
        if (number.endsWith(".")) {
            number += "0";
        }
        return new BigDecimal(number);
    }

    private void expect(char expected) {
        skipSpaces();
        if (pos >= text.length() || text.charAt(pos) != expected) {
            throw new IllegalArgumentException("expected " + expected);
        }
        pos++;
    }

    private void skipSpaces() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }
}
