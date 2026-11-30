package calculator;

import calculator.ui.CalculatorFrame;

import javax.swing.SwingUtilities;

public class CalculatorApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CalculatorFrame();
            }
        });
    }
}
