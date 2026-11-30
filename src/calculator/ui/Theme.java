package calculator.ui;

import java.awt.Color;
import java.awt.Font;

public final class Theme {

    public static final Color BG = new Color(243, 243, 243);
    public static final Color DISPLAY_BG = new Color(250, 250, 250);
    public static final Color DISPLAY_BORDER = new Color(64, 64, 64);
    public static final Color BUTTON_BG = new Color(249, 249, 249);
    public static final Color OP_BG = new Color(235, 235, 235);
    public static final Color BUTTON_HOVER = new Color(225, 225, 225);
    public static final Color BUTTON_PRESS = new Color(205, 205, 205);
    public static final Color EQUALS_BG = new Color(0, 103, 192);
    public static final Color EQUALS_HOVER = new Color(0, 122, 214);
    public static final Color EQUALS_PRESS = new Color(0, 86, 163);
    public static final Color TEXT = new Color(32, 32, 32);
    public static final Color MUTED = new Color(112, 112, 112);

    private Theme() {
    }

    public static Font uiFont(int style, int size) {
        return new Font("Microsoft YaHei", style, size);
    }
}
