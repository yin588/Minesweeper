package com.echolab.minesweeper.ui;

import com.echolab.minesweeper.util.InputParser;

import java.util.List;

// 一条已解析的控制台指令；无效指令携带具体的错误提示。
public record Command(CommandType type, Coordinate coordinate, String errorMessage) {

    private static final List<String> HELP_KEYWORDS = List.of("h", "help", "帮助", "?");
    private static final List<String> QUIT_KEYWORDS = List.of("q", "quit", "exit", "退出");
    private static final List<String> NEW_GAME_KEYWORDS = List.of("new", "restart", "新游戏", "重选");
    private static final List<String> REPLAY_KEYWORDS = List.of("r", "replay", "重玩");

    // 将一行输入解析为指令；参数不合法时返回 INVALID，由调用方给出提示。
    public static Command parse(String line) {
        List<String> tokens = InputParser.tokens(line);
        if (tokens.isEmpty()) {
            return invalid("输入不能为空，请输入指令，例如 o 3 4 或 f 3 4。");
        }
        String head = tokens.get(0).toLowerCase();
        if (HELP_KEYWORDS.contains(head)) {
            return new Command(CommandType.HELP, null, null);
        }
        if (QUIT_KEYWORDS.contains(head)) {
            return new Command(CommandType.QUIT, null, null);
        }
        if (NEW_GAME_KEYWORDS.contains(head)) {
            return new Command(CommandType.NEW_GAME, null, null);
        }
        if (REPLAY_KEYWORDS.contains(head)) {
            return new Command(CommandType.REPLAY, null, null);
        }
        boolean isOpen = InputParser.isOpenKeyword(head);
        boolean isFlag = InputParser.isFlagKeyword(head);
        if (!isOpen && !isFlag) {
            return invalid("未知指令“" + tokens.get(0)
                    + "”，可用指令：o/open 翻开、f/flag 插旗、h/help 帮助、q/quit 退出。");
        }
        if (tokens.size() != 3) {
            return invalid("指令需要两个参数：行号 列号，例如 " + (isOpen ? "o 3 4 或 o 3 G" : "f 3 4 或 f 3 G") + "。");
        }
        int row = parseRow(tokens.get(1));
        int col = parseColumn(tokens.get(2));
        if (row <= 0 || col <= 0) {
            return invalid("坐标格式错误：" + tokens.get(1) + " " + tokens.get(2)
                    + "，行号与列号应为正整数，列号也可以是字母。");
        }
        return new Command(isOpen ? CommandType.OPEN : CommandType.FLAG, new Coordinate(row, col), null);
    }

    public static Command invalid(String errorMessage) {
        return new Command(CommandType.INVALID, null, errorMessage);
    }

    public boolean isCoordinate() {
        return type == CommandType.OPEN || type == CommandType.FLAG;
    }

    public int row() {
        return coordinate == null ? -1 : coordinate.row();
    }

    public int col() {
        return coordinate == null ? -1 : coordinate.col();
    }

    // 行号只接受正整数。
    private static int parseRow(String token) {
        if (!InputParser.looksNumeric(token) || token.startsWith("-")) {
            return -1;
        }
        String digits = token.startsWith("+") ? token.substring(1) : token;
        return InputParser.isPositiveInteger(digits) ? Integer.parseInt(digits) : -1;
    }

    // 列号可以写数字，也可以写字母（A、B……）。
    private static int parseColumn(String token) {
        if (InputParser.looksNumeric(token)) {
            return parseRow(token);
        }
        return InputParser.parseColumnLetter(token);
    }
}
