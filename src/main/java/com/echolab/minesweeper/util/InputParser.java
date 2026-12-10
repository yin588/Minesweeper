package com.echolab.minesweeper.util;

import java.util.Arrays;
import java.util.List;

// 用户输入解析：按任意空白切分，兼容全角空格；不会抛出异常，无法解析时返回空结果。
public final class InputParser {

    private static final String WHITESPACE_REGEX = "[\\s\\u3000]+";

    private static final List<String> OPEN_KEYWORDS = Arrays.asList("o", "open", "打开", "开");

    private static final List<String> FLAG_KEYWORDS = Arrays.asList("f", "flag", "插旗", "旗");

    private InputParser() {
    }

    public static List<String> tokens(String line) {
        if (line == null) {
            return List.of();
        }
        String trimmed = line.strip();
        if (trimmed.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(trimmed.split(WHITESPACE_REGEX));
    }

    public static boolean isOpenKeyword(String token) {
        return OPEN_KEYWORDS.contains(lowerCase(token));
    }

    public static boolean isFlagKeyword(String token) {
        return FLAG_KEYWORDS.contains(lowerCase(token));
    }

    // 解析正整数，只接受纯数字；字母、符号、超出 int 范围的值一律判定为无效。
    public static boolean isPositiveInteger(String token) {
        if (token.isEmpty()) {
            return false;
        }
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        try {
            Integer.parseInt(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // 解析字母列号（A~Z、AA~ZZ 等），返回从 1 开始的列号；非法输入返回 -1。
    public static int parseColumnLetter(String token) {
        if (token.isEmpty() || token.length() > 2) {
            return -1;
        }
        int column = 0;
        for (int i = 0; i < token.length(); i++) {
            char c = Character.toUpperCase(token.charAt(i));
            if (c < 'A' || c > 'Z') {
                return -1;
            }
            column = column * 26 + (c - 'A' + 1);
        }
        return column;
    }

    // 判断坐标部分是否为数字，便于区分“参数格式错误”与“越界”。
    public static boolean looksNumeric(String token) {
        int start = token.startsWith("-") || token.startsWith("+") ? 1 : 0;
        if (start >= token.length()) {
            return false;
        }
        for (int i = start; i < token.length(); i++) {
            char c = token.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    private static String lowerCase(String token) {
        return token.toLowerCase();
    }
}