package calculator.ui;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class RoundButton extends JButton {

    private final Color baseColor;
    private final Color hoverColor;
    private final Color pressedColor;
    private final Color textColor;

    public RoundButton(String text, Color baseColor, Color hoverColor,
                       Color pressedColor, Color textColor, int fontSize) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.pressedColor = pressedColor;
        this.textColor = textColor;

        setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        setForeground(textColor);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(64, 64));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color background = baseColor;
        if (getModel().isPressed()) {
            background = pressedColor;
        } else if (getModel().isRollover()) {
            background = hoverColor;
        }

        int arc = 12;
        g2.setColor(background);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

        g2.setColor(textColor);
        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        int x = (getWidth() - metrics.stringWidth(getText())) / 2;
        int y = (getHeight() - metrics.getAscent() - metrics.getDescent()) / 2 + metrics.getAscent();
        g2.drawString(getText(), x, y);

        g2.dispose();
    }
}
