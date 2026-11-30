package calculator.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import static calculator.ui.Theme.BUTTON_HOVER;
import static calculator.ui.Theme.BUTTON_PRESS;
import static calculator.ui.Theme.EQUALS_BG;
import static calculator.ui.Theme.OP_BG;
import static calculator.ui.Theme.TEXT;

public class AngleButton extends RoundButton {

    private boolean active;

    public AngleButton(String text, boolean active) {
        super(text, active ? EQUALS_BG : OP_BG, BUTTON_HOVER, BUTTON_PRESS,
                active ? Color.WHITE : TEXT, 14);
        this.active = active;
        setPreferredSize(new Dimension(56, 46));
    }

    public void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color background = active ? EQUALS_BG : OP_BG;
        if (getModel().isPressed()) {
            background = BUTTON_PRESS;
        } else if (getModel().isRollover()) {
            background = BUTTON_HOVER;
        }
        g2.setColor(background);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

        g2.setColor(active ? Color.WHITE : TEXT);
        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        int x = (getWidth() - metrics.stringWidth(getText())) / 2;
        int y = (getHeight() - metrics.getAscent() - metrics.getDescent()) / 2 + metrics.getAscent();
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
