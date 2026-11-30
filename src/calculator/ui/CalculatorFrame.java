package calculator.ui;

import calculator.engine.AngleMode;
import calculator.engine.CalculatorEngine;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import static calculator.ui.Theme.*;

public class CalculatorFrame extends JFrame {

    private enum Mode {
        STANDARD, SCIENTIFIC
    }

    private final CalculatorEngine engine = new CalculatorEngine();
    private JLabel expressionLabel;
    private JLabel resultLabel;
    private JLabel modeLabel;
    private JPanel keypadCards;
    private CardLayout keypadLayout;
    private Mode currentMode = Mode.STANDARD;
    private AngleButton degButton;
    private AngleButton radButton;
    private final List<JButton> memoryButtons = new ArrayList<JButton>();

    public CalculatorFrame() {
        setTitle("计算器");
        setSize(360, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);

        setLayout(new BorderLayout());
        add(createTitleBar(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        bindKeyboard();
        setVisible(true);
    }

    private JPanel createTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG);
        bar.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(BG);
        left.add(new IconButton(0, new Runnable() {
            @Override
            public void run() {
                showMenuPopup(bar);
            }
        }));
        modeLabel = new JLabel("标准");
        modeLabel.setFont(Theme.uiFont(Font.BOLD, 15));
        modeLabel.setForeground(TEXT);
        left.add(modeLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setBackground(BG);
        right.add(new IconButton(1, new Runnable() {
            @Override
            public void run() {
                JOptionPane.showMessageDialog(CalculatorFrame.this,
                        "单位转换功能未启用。", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        }));
        right.add(new IconButton(2, new Runnable() {
            @Override
            public void run() {
                showHistoryPopup(right);
            }
        }));

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);
        main.add(createDisplayPanel(), BorderLayout.NORTH);

        keypadLayout = new CardLayout();
        keypadCards = new JPanel(keypadLayout);
        keypadCards.setBackground(BG);
        keypadCards.add(createStandardPanel(), "standard");
        keypadCards.add(createScientificPanel(), "scientific");
        main.add(keypadCards, BorderLayout.CENTER);
        return main;
    }

    private JPanel createStandardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.add(createMemoryPanel(), BorderLayout.NORTH);
        panel.add(createKeypad(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDisplayPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        outer.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(DISPLAY_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                g2.setColor(DISPLAY_BORDER);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                g2.dispose();
            }
        };
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(0, 108));
        box.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        expressionLabel = new JLabel("0", SwingConstants.RIGHT);
        expressionLabel.setFont(Theme.uiFont(Font.PLAIN, 16));
        expressionLabel.setForeground(MUTED);
        expressionLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        resultLabel = new JLabel("0", SwingConstants.RIGHT);
        resultLabel.setFont(Theme.uiFont(Font.BOLD, 46));
        resultLabel.setForeground(TEXT);
        resultLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        box.add(expressionLabel);
        box.add(Box.createVerticalStrut(6));
        box.add(resultLabel);

        outer.add(box, BorderLayout.CENTER);
        return outer;
    }

    private JPanel createMemoryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 6, 4, 0));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 12));

        String[] labels = {"MC", "MR", "M+", "M-", "MS", "M▼"};
        for (final String label : labels) {
            JButton memoryButton = new JButton(label);
            memoryButton.setPreferredSize(new Dimension(40, 24));
            memoryButton.setMargin(new Insets(0, 0, 0, 0));
            memoryButton.setFont(Theme.uiFont(Font.PLAIN, 12));
            memoryButton.setForeground(MUTED);
            memoryButton.setContentAreaFilled(false);
            memoryButton.setBorderPainted(false);
            memoryButton.setFocusPainted(false);
            memoryButton.setOpaque(false);
            memoryButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            memoryButton.putClientProperty("memCommand", label);
            memoryButton.addActionListener(new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleCommand(label);
                }
            });
            memoryButtons.add(memoryButton);
            panel.add(memoryButton);
        }
        return panel;
    }

    private void refreshMemoryButtons() {
        boolean hasMemory = engine.hasMemory();
        for (JButton button : memoryButtons) {
            String label = (String) button.getClientProperty("memCommand");
            if ("M+".equals(label) || "MS".equals(label)) {
                button.setForeground(TEXT);
            } else {
                button.setForeground(hasMemory ? TEXT : MUTED);
            }
        }
    }

    private JPanel createKeypad() {
        JPanel panel = new JPanel(new GridLayout(6, 4, 6, 6));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(2, 12, 12, 12));

        String[][] keys = {
                {"%", "CE", "C", "←"},
                {"1/x", "x²", "²√x", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"},
                {"+/−", "0", ".", "="}
        };

        for (String[] row : keys) {
            for (final String label : row) {
                boolean isEquals = "=".equals(label);
                boolean isOperator = "÷×−+%".contains(label)
                        || "1/xx²²√x+/−CE←".contains(label);

                Color base = isEquals ? EQUALS_BG : (isOperator ? OP_BG : BUTTON_BG);
                Color hover = isEquals ? EQUALS_HOVER : BUTTON_HOVER;
                Color pressed = isEquals ? EQUALS_PRESS : BUTTON_PRESS;
                Color foreground = isEquals ? Color.WHITE : TEXT;
                int fontSize = isEquals ? 22 : (isOperator ? 18 : 20);

                RoundButton button = new RoundButton(label, base, hover, pressed, foreground, fontSize);
                button.addActionListener(new java.awt.event.ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleCommand(label);
                    }
                });
                panel.add(button);
            }
        }
        return panel;
    }

    private JPanel createScientificPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(2, 8, 8, 8));

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(BG);
        right.add(createMemoryPanel(), BorderLayout.NORTH);
        right.add(createKeypad(), BorderLayout.CENTER);

        panel.add(createFunctionPanel(), BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFunctionPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 5, 5, 5));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));

        String[][] keys = {
                {"sin", "cos", "tan", "cot", "DEG"},
                {"arcsin", "arccos", "arctan", "arccot", "RAD"},
                {"ln", "log", "xʸ", "n√x", "π"},
                {"e", "n!", "nPr", "nCr", "%"},
                {"(", ")", "1/x", "x²", "√x"}
        };

        for (String[] row : keys) {
            for (final String label : row) {
                if ("DEG".equals(label)) {
                    degButton = new AngleButton("DEG", true);
                    degButton.addActionListener(new java.awt.event.ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            handleCommand("DEG");
                        }
                    });
                    panel.add(degButton);
                } else if ("RAD".equals(label)) {
                    radButton = new AngleButton("RAD", false);
                    radButton.addActionListener(new java.awt.event.ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            handleCommand("RAD");
                        }
                    });
                    panel.add(radButton);
                } else {
                    RoundButton button = new RoundButton(
                            label, OP_BG, BUTTON_HOVER, BUTTON_PRESS, TEXT, 14);
                    button.setPreferredSize(new Dimension(56, 46));
                    button.addActionListener(new java.awt.event.ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            handleCommand(label);
                        }
                    });
                    panel.add(button);
                }
            }
        }
        return panel;
    }

    private void switchMode(Mode mode) {
        currentMode = mode;
        keypadLayout.show(keypadCards, mode.name().toLowerCase());
        if (mode == Mode.SCIENTIFIC) {
            setSize(730, 540);
            modeLabel.setText("科学计算器");
        } else {
            setSize(360, 560);
            modeLabel.setText("标准");
        }
        revalidate();
        repaint();
    }

    private void handleCommand(String command) {
        if ("C".equals(command)) {
            engine.clearAll();
        } else if ("CE".equals(command)) {
            engine.clearEntry();
        } else if ("⌫".equals(command) || "←".equals(command)) {
            engine.backspace();
        } else if ("%".equals(command)) {
            engine.percent();
        } else if ("1/x".equals(command)) {
            engine.reciprocal();
        } else if ("x²".equals(command)) {
            engine.square();
        } else if ("²√x".equals(command) || "√x".equals(command)) {
            engine.squareRoot();
        } else if ("+/−".equals(command) || "+/-".equals(command)) {
            engine.toggleSign();
        } else if ("÷".equals(command)) {
            engine.inputOperator("÷");
        } else if ("×".equals(command)) {
            engine.inputOperator("×");
        } else if ("−".equals(command) || "-".equals(command)) {
            engine.inputOperator("−");
        } else if ("+".equals(command)) {
            engine.inputOperator("+");
        } else if ("=".equals(command)) {
            engine.equals();
        } else if ("MC".equals(command)) {
            engine.memoryClear();
        } else if ("MR".equals(command)) {
            engine.memoryRecall();
        } else if ("M+".equals(command)) {
            engine.memoryAdd();
        } else if ("M-".equals(command) || "M−".equals(command)) {
            engine.memorySubtract();
        } else if ("MS".equals(command)) {
            engine.memoryStore();
        } else if ("M▼".equals(command) || "M▾".equals(command)) {
            showMemoryMenu(resultLabel);
        } else if (".".equals(command)) {
            engine.inputDecimalPoint();
        } else if ("sin".equals(command) || "cos".equals(command) || "tan".equals(command)
                || "ln".equals(command) || "log".equals(command)
                || "cot".equals(command) || "arcsin".equals(command) || "arccos".equals(command)
                || "arctan".equals(command) || "arccot".equals(command)) {
            engine.applyFunction(command);
        } else if ("π".equals(command)) {
            engine.insertConstant("π");
        } else if ("e".equals(command)) {
            engine.insertConstant("e");
        } else if ("xʸ".equals(command)) {
            engine.inputOperator("^");
        } else if ("n√x".equals(command)) {
            engine.inputOperator(" n√ ");
        } else if ("nPr".equals(command)) {
            engine.inputOperator(" nPr ");
        } else if ("nCr".equals(command)) {
            engine.inputOperator(" nCr ");
        } else if ("n!".equals(command)) {
            engine.postfixFactorial();
        } else if ("(".equals(command) || ")".equals(command)) {
            engine.insertSymbol(command);
        } else if ("DEG".equals(command)) {
            engine.setAngleMode(AngleMode.DEG);
        } else if ("RAD".equals(command)) {
            engine.setAngleMode(AngleMode.RAD);
        } else if (command.length() == 1 && Character.isDigit(command.charAt(0))) {
            engine.inputDigit(command);
        }
        refreshDisplay();
    }

    private void refreshDisplay() {
        expressionLabel.setText(engine.getExpressionText());

        String text = engine.getDisplayText();
        resultLabel.setText(text);

        int fontSize = 46;
        if (text.length() > 20) {
            fontSize = 22;
        } else if (text.length() > 15) {
            fontSize = 28;
        } else if (text.length() > 10) {
            fontSize = 36;
        }
        resultLabel.setFont(Theme.uiFont(Font.BOLD, fontSize));

        if (degButton != null) {
            degButton.setActive(engine.getAngleMode() == AngleMode.DEG);
        }
        if (radButton != null) {
            radButton.setActive(engine.getAngleMode() == AngleMode.RAD);
        }
        refreshMemoryButtons();
    }

    private void bindKeyboard() {
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getRootPane().getActionMap();

        for (int i = 0; i <= 9; i++) {
            String digit = String.valueOf(i);
            bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_0 + i, 0), digit);
            bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + i, 0), digit);
        }
        bind(inputMap, actionMap, KeyStroke.getKeyStroke('.'), ".");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke('+'), "+");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke('-'), "−");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke('*'), "×");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke('/'), "÷");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "=");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "←");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "C");
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "CE");
    }

    private void bind(InputMap inputMap, ActionMap actionMap, KeyStroke keyStroke, final String command) {
        final String actionKey = "calculator-" + command + "-" + Integer.toHexString(keyStroke.hashCode());
        inputMap.put(keyStroke, actionKey);
        actionMap.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCommand(command);
            }
        });
    }

    private void showMenuPopup(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem standard = new JMenuItem(
                currentMode == Mode.STANDARD ? "标准  ✓" : "标准");
        standard.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchMode(Mode.STANDARD);
            }
        });
        JMenuItem scientific = new JMenuItem(
                currentMode == Mode.SCIENTIFIC ? "科学计算器  ✓" : "科学计算器");
        scientific.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchMode(Mode.SCIENTIFIC);
            }
        });
        menu.add(standard);
        menu.add(scientific);
        menu.show(invoker, 0, invoker.getHeight());
    }

    private void showHistoryPopup(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        JLabel title = new JLabel("  最近计算");
        title.setFont(Theme.uiFont(Font.BOLD, 12));
        menu.add(title);
        menu.addSeparator();

        List<String> items = engine.getHistory();
        if (items.isEmpty()) {
            JMenuItem empty = new JMenuItem("暂无记录");
            empty.setEnabled(false);
            menu.add(empty);
        } else {
            for (String entry : items) {
                menu.add(new JMenuItem(entry));
            }
        }
        menu.show(invoker, 0, invoker.getHeight());
    }

    private void showMemoryMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem current = new JMenuItem("当前存储值：" + engine.getMemoryText());
        current.setEnabled(false);
        menu.add(current);
        menu.addSeparator();
        addMenuItem(menu, "MC", "MC");
        addMenuItem(menu, "MR", "MR");
        addMenuItem(menu, "M+", "M+");
        addMenuItem(menu, "M-", "M-");
        addMenuItem(menu, "MS", "MS");
        menu.show(invoker, 0, invoker.getHeight());
    }

    private void addMenuItem(JPopupMenu menu, String text, final String command) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCommand(command);
            }
        });
        menu.add(item);
    }
}
