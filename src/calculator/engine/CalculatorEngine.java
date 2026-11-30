package calculator.engine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static calculator.engine.MathFunctions.ZERO;

public class CalculatorEngine {

    private String expressionText = "0";
    private String resultText = "0";
    private boolean afterEquals = false;
    private boolean error = false;
    private String errorMessage = "";
    private BigDecimal memory = ZERO;
    private AngleMode angleMode = AngleMode.DEG;
    private final List<String> history = new ArrayList<String>();

    public String getExpressionText() {
        return expressionText;
    }

    public String getDisplayText() {
        return error ? errorMessage : resultText;
    }

    public List<String> getHistory() {
        return Collections.unmodifiableList(new ArrayList<String>(history));
    }

    public String getMemoryText() {
        return toPlain(memory);
    }

    public boolean hasMemory() {
        return memory.compareTo(ZERO) != 0;
    }

    public AngleMode getAngleMode() {
        return angleMode;
    }

    public String getAngleModeText() {
        return angleMode == AngleMode.DEG ? "DEG" : "RAD";
    }

    public void setAngleMode(AngleMode mode) {
        if (mode != null) {
            angleMode = mode;
            clearError();
        }
    }

    public void toggleAngleMode() {
        angleMode = angleMode == AngleMode.DEG ? AngleMode.RAD : AngleMode.DEG;
        clearError();
    }

    public void inputDigit(String digit) {
        if (error || afterEquals) {
            startNewExpression();
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        String current = expr.substring(start);

        if (isZero(current)) {
            String sign = "";
            if (current.startsWith("−") || current.startsWith("-")) {
                sign = String.valueOf(current.charAt(0));
            }
            expressionText = expr.substring(0, start) + sign + digit;
        } else {
            expressionText = expr + digit;
        }
        refreshResultFromExpression();
    }

    public void inputDecimalPoint() {
        if (error || afterEquals) {
            startNewExpression();
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        String current = expr.substring(start);

        if (current.indexOf('.') >= 0) {
            return;
        }
        if (current.isEmpty() || isZero(current)) {
            String sign = "";
            if (current.startsWith("−") || current.startsWith("-")) {
                sign = String.valueOf(current.charAt(0));
            }
            expressionText = expr.substring(0, start) + sign + "0.";
        } else {
            expressionText = expr + ".";
        }
        refreshResultFromExpression();
    }

    public void inputOperator(String operator) {
        if (error) {
            return;
        }
        String expr = afterEquals ? resultText : expressionText;
        afterEquals = false;

        if (expr.endsWith("=")) {
            expr = expr.substring(0, expr.length() - 1);
        }
        if (expr.length() > 0 && isBinaryOperator(expr.charAt(expr.length() - 1))) {
            expr = expr.substring(0, expr.length() - 1);
        }
        expressionText = expr + operator;
        refreshResultFromExpression();
    }

    public void applyFunction(String name) {
        if (error) {
            return;
        }
        String expr = afterEquals ? resultText : expressionText;
        afterEquals = false;

        if (expr.endsWith("=")) {
            expr = expr.substring(0, expr.length() - 1);
        }
        String parseExpression = stripTrailingOperator(expr);
        if (parseExpression.isEmpty()) {
            parseExpression = "0";
        }
        expressionText = name + "(" + parseExpression + ")";
        refreshResultFromExpression();
    }

    public void insertConstant(String constant) {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        String current = expr.substring(start);
        if (isZero(current)) {
            expressionText = expr.substring(0, start) + constant;
        } else {
            expressionText = expr + constant;
        }
        refreshResultFromExpression();
    }

    public void insertSymbol(String symbol) {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        expressionText = expressionText + symbol;
        refreshResultFromExpression();
    }

    public void postfixFactorial() {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        if (!expressionText.endsWith("!")) {
            expressionText = expressionText + "!";
        }
        refreshResultFromExpression();
    }

    public void toggleSign() {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        String current = expr.substring(start);
        if (current.isEmpty()) {
            current = "0";
        }

        if (current.startsWith("−")) {
            current = current.substring(1);
        } else if (current.startsWith("-")) {
            current = current.substring(1);
        } else {
            current = "−" + current;
        }
        expressionText = expr.substring(0, start) + current;
        refreshResultFromExpression();
    }

    public void backspace() {
        if (error || afterEquals) {
            clearAll();
            return;
        }
        String expr = expressionText;
        if (expr.length() <= 1) {
            expressionText = "0";
        } else {
            expressionText = expr.substring(0, expr.length() - 1);
        }
        refreshResultFromExpression();
    }

    public void clearEntry() {
        if (error) {
            clearAll();
            return;
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        expressionText = expr.substring(0, start) + "0";
        refreshResultFromExpression();
    }

    public void clearAll() {
        expressionText = "0";
        resultText = "0";
        afterEquals = false;
        clearError();
    }

    public void percent() {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        String expr = expressionText;
        if (expr.endsWith("%")) {
            return;
        }
        expressionText = expr + "%";
        refreshResultFromExpression();
    }

    public void square() {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        String expr = expressionText;
        if (expr.endsWith("²")) {
            return;
        }
        expressionText = expr + "²";
        refreshResultFromExpression();
    }

    public void reciprocal() {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        String current = expr.substring(start);
        if (current.isEmpty()) {
            current = "0";
        }
        expressionText = expr.substring(0, start) + "1÷(" + current + ")";
        refreshResultFromExpression();
    }

    public void squareRoot() {
        if (error) {
            return;
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        String current = expr.substring(start);
        if (current.isEmpty()) {
            current = "0";
        }
        expressionText = expr.substring(0, start) + "√(" + current + ")";
        refreshResultFromExpression();
    }

    public void equals() {
        if (error) {
            return;
        }
        String expr = expressionText;
        int eqIndex = expr.indexOf('=');
        if (eqIndex >= 0) {
            expr = expr.substring(0, eqIndex);
        }
        String parseExpression = stripTrailingOperator(expr);

        try {
            BigDecimal value = new ExpressionParser(parseExpression, angleMode).parse();
            String result = toPlain(value);
            expressionText = expr + "=" + result;
            resultText = result;
            afterEquals = true;
            addHistory(expr + " = " + result);
            clearError();
        } catch (ArithmeticException e) {
            setError("Cannot divide by zero");
        } catch (RuntimeException e) {
            setError("Invalid expression");
        }
    }

    public void memoryClear() {
        memory = ZERO;
    }

    public void memoryStore() {
        if (!error) {
            memory = currentValue();
        }
    }

    public void memoryAdd() {
        if (!error) {
            memory = memory.add(currentValue());
        }
    }

    public void memorySubtract() {
        if (!error) {
            memory = memory.subtract(currentValue());
        }
    }

    public void memoryRecall() {
        if (error) {
            clearAll();
        }
        if (afterEquals) {
            expressionText = resultText;
            afterEquals = false;
        }
        String expr = expressionText;
        int start = currentNumberStart(expr);
        expressionText = expr.substring(0, start) + toPlain(memory);
        refreshResultFromExpression();
    }

    private void refreshResultFromExpression() {
        String expr = expressionText;
        if (expr.endsWith("=")) {
            expr = expr.substring(0, expr.length() - 1);
        }
        String parseExpression = stripTrailingOperator(expr);
        try {
            resultText = toPlain(new ExpressionParser(parseExpression, angleMode).parse());
            clearError();
        } catch (RuntimeException e) {
            resultText = "0";
        }
    }

    private void startNewExpression() {
        expressionText = "0";
        resultText = "0";
        afterEquals = false;
        clearError();
    }

    private BigDecimal currentValue() {
        try {
            return new BigDecimal(resultText);
        } catch (NumberFormatException e) {
            return ZERO;
        }
    }

    private int currentNumberStart(String expr) {
        int i = expr.length() - 1;

        if (i >= 0 && expr.charAt(i) == ')') {
            int depth = 0;
            while (i >= 0) {
                char c = expr.charAt(i);
                if (c == ')') {
                    depth++;
                } else if (c == '(') {
                    depth--;
                    if (depth == 0) {
                        break;
                    }
                }
                i--;
            }
            if (i < 0) {
                return expr.length();
            }
            return i + 1;
        }

        while (i >= 0) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) || c == '.' || c == '%' || c == '²' || c == '!') {
                i--;
            } else {
                break;
            }
        }
        if (i >= 0 && (expr.charAt(i) == '−' || expr.charAt(i) == '-')) {
            boolean unary = i == 0 || isBinaryOperator(expr.charAt(i - 1)) || expr.charAt(i - 1) == '(';
            if (unary) {
                i--;
            }
        }
        return i + 1;
    }

    private boolean isZero(String value) {
        return "0".equals(value) || "−0".equals(value) || "-0".equals(value);
    }

    private boolean isBinaryOperator(char c) {
        return c == '+' || c == '-' || c == '−' || c == '×' || c == '÷' || c == '*' || c == '/' || c == '^';
    }

    private String stripTrailingOperator(String expr) {
        String result = expr;
        while (result.length() > 0 && isBinaryOperator(result.charAt(result.length() - 1))) {
            result = result.substring(0, result.length() - 1);
        }
        String[] wordOperators = {" n√ ", " nPr ", " nCr "};
        boolean changed = true;
        while (changed) {
            changed = false;
            for (String op : wordOperators) {
                if (result.endsWith(op)) {
                    result = result.substring(0, result.length() - op.length());
                    changed = true;
                }
            }
        }
        return result;
    }

    private static String toPlain(BigDecimal value) {
        BigDecimal trimmed = value.stripTrailingZeros();
        if (trimmed.scale() < 0) {
            trimmed = trimmed.setScale(0);
        }
        String text = trimmed.toPlainString();
        if ("-0".equals(text)) {
            text = "0";
        }
        return text;
    }

    private void addHistory(String entry) {
        history.add(entry);
        if (history.size() > 10) {
            history.remove(0);
        }
    }

    private void setError(String message) {
        error = true;
        errorMessage = message;
        afterEquals = false;
    }

    private void clearError() {
        error = false;
        errorMessage = "";
    }
}
