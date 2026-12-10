package com.echolab.minesweeper.util;

// 命令行参数中与界面相关的开关（例如 --plain 关闭颜色）。
public final class LaunchOptions {

    private final boolean plain;

    private LaunchOptions(boolean plain) {
        this.plain = plain;
    }

    public static LaunchOptions parse(String[] args) {
        boolean plain = false;
        if (args != null) {
            for (String arg : args) {
                if ("--plain".equalsIgnoreCase(arg)) {
                    plain = true;
                }
            }
        }
        return new LaunchOptions(plain);
    }

    // 用户是否要求纯文本输出（不使用 ANSI 颜色）。
    public boolean isPlain() {
        return plain;
    }
}
