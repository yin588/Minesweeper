package com.echolab.minesweeper.ui;

// 终端 ANSI 颜色：用转义序列给文字着色。
// 终端不支持颜色（设置了 NO_COLOR、TERM=dumb，或传入 plain 参数）时退化为无颜色的纯文本。
public final class AnsiColor {

    private static final String ESC = "\u001B[";
    private static final String RESET_CODE = ESC + "0m";

    // 前景色代码，与枚举常量一一对应。
    private static final int BLACK_CODE = 30;
    private static final int RED_CODE = 31;
    private static final int GREEN_CODE = 32;
    private static final int YELLOW_CODE = 33;
    private static final int BLUE_CODE = 34;
    private static final int PURPLE_CODE = 35;
    private static final int CYAN_CODE = 36;
    private static final int WHITE_CODE = 37;
    private static final int GRAY_CODE = 90;

    public static final AnsiColor NONE = new AnsiColor(null, false);
    public static final AnsiColor BLACK = new AnsiColor(code(BLACK_CODE), true);
    public static final AnsiColor RED = new AnsiColor(code(RED_CODE), true);
    public static final AnsiColor GREEN = new AnsiColor(code(GREEN_CODE), true);
    public static final AnsiColor YELLOW = new AnsiColor(code(YELLOW_CODE), true);
    public static final AnsiColor BLUE = new AnsiColor(code(BLUE_CODE), true);
    public static final AnsiColor PURPLE = new AnsiColor(code(PURPLE_CODE), true);
    public static final AnsiColor CYAN = new AnsiColor(code(CYAN_CODE), true);
    public static final AnsiColor WHITE = new AnsiColor(code(WHITE_CODE), true);
    public static final AnsiColor GRAY = new AnsiColor(code(GRAY_CODE), true);

    private final String prefix;
    private final boolean colored;

    private AnsiColor(String prefix, boolean colored) {
        this.prefix = prefix;
        this.colored = colored;
    }

    // 根据运行环境决定是否启用颜色：显式要求 plain、NO_COLOR 或 TERM=dumb 时关闭。
    public static boolean colorsEnabled(String plainFlag) {
        return plainFlag == null
                && System.getenv("NO_COLOR") == null
                && !"dumb".equalsIgnoreCase(System.getenv("TERM"));
    }

    public boolean isColored() {
        return colored;
    }

    // 包裹文字；无颜色时原样返回，保证输出内容与文本宽度不变。
    public String paint(String text) {
        if (!colored) {
            return text;
        }
        return prefix + text + RESET_CODE;
    }

    private static String code(int ansiCode) {
        return ESC + ansiCode + "m";
    }
}
