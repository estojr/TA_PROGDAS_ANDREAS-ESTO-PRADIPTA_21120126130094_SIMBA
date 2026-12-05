package simba.gui;

import java.awt.Color;
import java.awt.Font;

public final class Theme {
    private Theme() {}

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color SIDEBAR = new Color(15, 23, 42);
    public static final Color BACKGROUND = new Color(248, 250, 252);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color DANGER = new Color(127, 17, 23);

    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_MEDIUM = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 18);
}
