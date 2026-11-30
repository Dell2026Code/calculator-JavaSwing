import calculator.engine.CalculatorEngine;

public class EqualsPlanATest {
    static int pass = 0, fail = 0;

    static void assertEqual(String expected, String actual, String msg) {
        if (expected.equals(actual)) {
            pass++;
        } else {
            fail++;
            System.out.println("FAIL " + msg + " expected=[" + expected + "] actual=[" + actual + "]");
        }
    }

    static void type(CalculatorEngine e, String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                e.inputDigit(String.valueOf(c));
            } else if (c == '+') {
                e.inputOperator("+");
            } else if (c == '-') {
                e.inputOperator("−");
            } else if (c == '*') {
                e.inputOperator("×");
            } else if (c == '/') {
                e.inputOperator("÷");
            }
        }
    }

    public static void main(String[] args) {
        CalculatorEngine e = new CalculatorEngine();

        e.clearAll();
        type(e, "7");
        e.inputOperator("+");
        type(e, "8");
        assertEqual("7+8", e.getExpressionText(), "input 7+8 expression");
        assertEqual("15", e.getDisplayText(), "input 7+8 result");

        e.equals();
        assertEqual("7+8=15", e.getExpressionText(), "equals fills result");
        assertEqual("15", e.getDisplayText(), "equals result unchanged");

        e.equals();
        assertEqual("7+8=15", e.getExpressionText(), "repeat equals stable");
        assertEqual("15", e.getDisplayText(), "repeat equals no error");

        e.inputOperator("+");
        assertEqual("15+", e.getExpressionText(), "after equals operator starts from result");

        e.clearAll();
        type(e, "9");
        e.inputOperator("×");
        type(e, "6");
        e.equals();
        assertEqual("9×6=54", e.getExpressionText(), "9x6 equals fills result");
        type(e, "2");
        assertEqual("2", e.getExpressionText(), "after equals digit starts new expression");

        e.clearAll();
        type(e, "30");
        e.applyFunction("sin");
        e.equals();
        assertEqual("sin(30)=0.5", e.getExpressionText(), "sin(30) equals fills result");

        e.clearAll();
        type(e, "1");
        e.inputOperator("÷");
        type(e, "0");
        e.equals();

        System.out.println("EQUALS_TEST pass=" + pass + " fail=" + fail);
        if (fail > 0) {
            System.exit(1);
        }
    }
}
