import calculator.engine.AngleMode;
import calculator.engine.CalculatorEngine;

public class InverseFuncTest {
    private static int passed = 0;

    private static void type(CalculatorEngine e, String s) {
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) {
                e.inputDigit(String.valueOf(c));
            } else if (c == '.') {
                e.inputDecimalPoint();
            }
        }
    }

    private static void assertClose(String expected, String actual, String label, double tol) {
        double a = Double.parseDouble(actual);
        double b = Double.parseDouble(expected);
        if (Math.abs(a - b) <= tol) {
            passed++;
        } else {
            throw new AssertionError(label + ": expected " + expected + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        CalculatorEngine e = new CalculatorEngine();

        e.clearAll();
        type(e, "30");
        e.applyFunction("cot");
        e.equals();
        assertClose("1.732050807569", e.getDisplayText(), "DEG cot(30)", 1e-8);

        e.clearAll();
        type(e, "45");
        e.applyFunction("cot");
        e.equals();
        assertClose("1", e.getDisplayText(), "DEG cot(45)", 1e-8);

        e.clearAll();
        type(e, "0.5");
        e.applyFunction("arcsin");
        e.equals();
        assertClose("30", e.getDisplayText(), "DEG arcsin(0.5)", 1e-8);

        e.clearAll();
        type(e, "0.5");
        e.applyFunction("arccos");
        e.equals();
        assertClose("60", e.getDisplayText(), "DEG arccos(0.5)", 1e-8);

        e.clearAll();
        type(e, "1");
        e.applyFunction("arctan");
        e.equals();
        assertClose("45", e.getDisplayText(), "DEG arctan(1)", 1e-8);

        e.clearAll();
        type(e, "1");
        e.applyFunction("arccot");
        e.equals();
        assertClose("45", e.getDisplayText(), "DEG arccot(1)", 1e-8);

        e.setAngleMode(AngleMode.RAD);
        e.clearAll();
        type(e, "0.5");
        e.applyFunction("arcsin");
        e.equals();
        assertClose("0.523598775598", e.getDisplayText(), "RAD arcsin(0.5)", 1e-8);

        e.clearAll();
        type(e, "2");
        e.applyFunction("arcsin");
        e.equals();
        if (!"Invalid expression".equals(e.getDisplayText())) {
            throw new AssertionError("arcsin(2) should error, got " + e.getDisplayText());
        }
        passed++;

        System.out.println("INVERSE_FUNC_TEST_OK passed=" + passed);
    }
}
