import calculator.engine.AngleMode;
import calculator.engine.CalculatorEngine;

public class ScientificCalcTest {

    private static int passed = 0;

    private static void assertEqual(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": expected [" + expected + "] but got [" + actual + "]");
        }
        passed++;
    }

    private static void assertContains(String part, String actual, String label) {
        if (actual.indexOf(part) < 0) {
            throw new AssertionError(label + ": expected to contain [" + part + "] but got [" + actual + "]");
        }
        passed++;
    }

    private static void type(CalculatorEngine e, String digits) {
        for (int i = 0; i < digits.length(); i++) {
            char c = digits.charAt(i);
            if (Character.isDigit(c)) {
                e.inputDigit(String.valueOf(c));
            } else if (c == '.') {
                e.inputDecimalPoint();
            }
        }
    }

    public static void main(String[] args) {
        CalculatorEngine e = new CalculatorEngine();

        e.inputDigit("7");
        e.inputOperator("+");
        type(e, "8");
        e.equals();
        assertEqual("15", e.getDisplayText(), "standard 7+8");

        e.clearAll();
        type(e, "200");
        e.inputOperator("+");
        type(e, "10");
        e.percent();
        e.equals();
        assertEqual("220", e.getDisplayText(), "standard 200+10%");

        e.clearAll();
        type(e, "9");
        e.squareRoot();
        e.inputOperator("+");
        type(e, "1");
        e.equals();
        assertEqual("4", e.getDisplayText(), "standard sqrt(9)+1");

        e.setAngleMode(AngleMode.DEG);
        e.clearAll();
        type(e, "30");
        e.applyFunction("sin");
        assertContains("sin(30)", e.getExpressionText(), "sin expression");
        e.equals();
        assertEqual("0.5", e.getDisplayText(), "DEG sin(30)");

        e.clearAll();
        type(e, "60");
        e.applyFunction("cos");
        e.equals();
        assertEqual("0.5", e.getDisplayText(), "DEG cos(60)");

        e.clearAll();
        type(e, "45");
        e.applyFunction("tan");
        e.equals();
        assertEqual("1", e.getDisplayText(), "DEG tan(45)");

        e.setAngleMode(AngleMode.RAD);
        e.clearAll();
        e.insertConstant("π");
        e.inputOperator("÷");
        type(e, "2");
        e.equals();
        assertEqual("1.570796326795", e.getDisplayText(), "RAD pi/2 value");
        e.applyFunction("sin");
        assertContains("sin(1.570796326795)", e.getExpressionText(), "RAD sin expression");
        assertEqual("1", e.getDisplayText(), "RAD sin(pi/2)");

        e.setAngleMode(AngleMode.DEG);
        e.clearAll();
        e.insertConstant("e");
        e.applyFunction("ln");
        e.equals();
        assertEqual("1", e.getDisplayText(), "ln(e)");

        e.clearAll();
        type(e, "100");
        e.applyFunction("log");
        e.equals();
        assertEqual("2", e.getDisplayText(), "log(100)");

        e.clearAll();
        type(e, "2");
        e.inputOperator("^");
        type(e, "10");
        assertContains("2^10", e.getExpressionText(), "power expression");
        e.equals();
        assertEqual("1024", e.getDisplayText(), "2^10");

        e.clearAll();
        type(e, "3");
        e.inputOperator(" n√ ");
        type(e, "8");
        assertContains("3 n√ 8", e.getExpressionText(), "nth root expression");
        e.equals();
        assertEqual("2", e.getDisplayText(), "3 nroot 8");

        e.clearAll();
        type(e, "5");
        e.inputOperator(" nPr ");
        type(e, "2");
        e.equals();
        assertEqual("20", e.getDisplayText(), "5 nPr 2");

        e.clearAll();
        type(e, "5");
        e.inputOperator(" nCr ");
        type(e, "2");
        e.equals();
        assertEqual("10", e.getDisplayText(), "5 nCr 2");

        e.clearAll();
        type(e, "5");
        e.postfixFactorial();
        assertContains("5!", e.getExpressionText(), "factorial expression");
        e.equals();
        assertEqual("120", e.getDisplayText(), "5!");

        e.clearAll();
        type(e, "1");
        e.inputOperator("+");
        type(e, "2");
        e.inputOperator("×");
        type(e, "3");
        e.equals();
        assertEqual("7", e.getDisplayText(), "operator precedence");

        e.clearAll();
        type(e, "1");
        e.inputOperator("÷");
        type(e, "0");
        e.equals();
        assertEqual("Cannot divide by zero", e.getDisplayText(), "divide by zero");

        e.clearAll();
        type(e, "1");
        e.toggleSign();
        e.applyFunction("ln");
        e.equals();
        assertEqual("Invalid expression", e.getDisplayText(), "ln negative");

        System.out.println("SCIENTIFIC_TEST_OK passed=" + passed);
    }
}
