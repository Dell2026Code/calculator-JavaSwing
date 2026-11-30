package calculator.ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static calculator.ui.Theme.MUTED;
import static calculator.ui.Theme.TEXT;

public class IconButton extends JComponent {

    private final int kind;
    private boolean hover;

    public IconButton(int kind, final Runnable action) {
        this.kind = kind;
        setPreferredSize(new Dimension(32, 32));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(hover ? TEXT : MUTED);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (kind == 0) {
            for (int i = 0; i < 3; i++) {
                g2.drawLine(9, 10 + i * 5, 23, 10 + i * 5);
            }
        } else if (kind == 1) {
            g2.drawLine(8, 12, 23, 12);
            g2.drawLine(20, 9, 23, 12);
            g2.drawLine(20, 15, 23, 12);
            g2.drawLine(24, 20, 9, 20);
            g2.drawLine(12, 17, 9, 20);
            g2.drawLine(12, 23, 9, 20);
        } else {
            g2.drawOval(9, 8, 14, 14);
            g2.drawLine(16, 11, 16, 16);
            g2.drawLine(16, 16, 20, 18);
        }
        g2.dispose();
    }
}
