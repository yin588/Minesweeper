package com.echolab.minesweeper.ui;

import com.echolab.minesweeper.model.Board;
import com.echolab.minesweeper.model.Cell;
import com.echolab.minesweeper.model.GameStatus;
import com.echolab.minesweeper.model.Position;

// 将棋盘渲染为行列对齐的文本表格。
public class BoardRenderer {

    private static final String COVERED_SYMBOL = "#";
    private static final String EMPTY_SYMBOL = " ";
    private static final String FLAG_SYMBOL = "F";
    private static final String MINE_SYMBOL = "*";
    private static final String HIT_MINE_SYMBOL = "X";

    // 最近一次踩中的地雷坐标，用于在终局时高亮显示。
    private Position hitMine;

    private final AnsiColor digitOneColor;
    private final AnsiColor digitTwoColor;
    private final AnsiColor digitThreeColor;
    private final AnsiColor digitFourColor;
    private final AnsiColor digitFiveColor;
    private final AnsiColor digitSixColor;
    private final AnsiColor digitSevenColor;
    private final AnsiColor digitEightColor;
    private final AnsiColor flagColor;
    private final AnsiColor mineColor;
    private final AnsiColor hitMineColor;

    // 无色渲染器，用于测试或不需要颜色输出的场合。
    public BoardRenderer() {
        this(AnsiColor.NONE);
    }

    // 所有颜色由同一个模式推导：NONE 时全部为纯文本，否则数字与标记按固定配色着色。
    public BoardRenderer(AnsiColor colorMode) {
        boolean colored = colorMode != AnsiColor.NONE;
        this.digitOneColor = colored ? AnsiColor.BLUE : AnsiColor.NONE;
        this.digitTwoColor = colored ? AnsiColor.GREEN : AnsiColor.NONE;
        this.digitThreeColor = colored ? AnsiColor.RED : AnsiColor.NONE;
        this.digitFourColor = colored ? AnsiColor.PURPLE : AnsiColor.NONE;
        this.digitFiveColor = colored ? AnsiColor.YELLOW : AnsiColor.NONE;
        this.digitSixColor = colored ? AnsiColor.CYAN : AnsiColor.NONE;
        this.digitSevenColor = colored ? AnsiColor.GRAY : AnsiColor.NONE;
        this.digitEightColor = colored ? AnsiColor.BLACK : AnsiColor.NONE;
        this.flagColor = colored ? AnsiColor.RED : AnsiColor.NONE;
        this.mineColor = colored ? AnsiColor.RED : AnsiColor.NONE;
        this.hitMineColor = colored ? AnsiColor.BLACK : AnsiColor.NONE;
    }

    public void markHitMine(Position position) {
        this.hitMine = position;
    }

    // 每列占用的显示宽度：表头字母与棋盘格子统一使用，保证上下对齐。
    private static final int COLUMN_WIDTH = 3;
    // 格子符号在列内的左偏移，使符号居中。
    private static final int SYMBOL_OFFSET = 1;
    // 格子符号占用的显示宽度（#、F、*、X 与数字均为单个半角字符）。
    private static final int SYMBOL_WIDTH = 1;

    // 游戏结束后渲染全部内容；进行中隐藏未揭开的地雷。
    public String render(Board board, GameStatus status) {
        boolean gameOver = status != GameStatus.IN_PROGRESS;
        int labelWidth = String.valueOf(board.getRows()).length() + 1;
        StringBuilder builder = new StringBuilder();
        builder.append(" ".repeat(labelWidth)).append(columnHeader(board)).append(System.lineSeparator());
        for (int row = 1; row <= board.getRows(); row++) {
            builder.append(String.format("%" + labelWidth + "d", row));
            for (int col = 1; col <= board.getCols(); col++) {
                builder.append(" ".repeat(SYMBOL_OFFSET));
                builder.append(cellSymbol(board.cellAt(new Position(row, col)), gameOver, new Position(row, col)));
                builder.append(" ".repeat(COLUMN_WIDTH - SYMBOL_OFFSET - SYMBOL_WIDTH));
            }
            builder.append(System.lineSeparator());
        }
        return builder.toString();
    }

    private String columnHeader(Board board) {
        StringBuilder header = new StringBuilder();
        for (int col = 1; col <= board.getCols(); col++) {
            header.append(columnLabel(col));
        }
        return header.toString();
    }

    // 列号与格子右对齐：单字母列号恰好位于两个格子符号之间的空白处。
    // 超过 Z 之后用 AA、AB…… 表示。
    private String columnLabel(int col) {
        String letters = columnLetters(col);
        // 表头与格子统一右对齐，使字母落在两个符号之间的空白上，不会被格子符号挤偏。
        int padding = COLUMN_WIDTH - letters.length();
        if (padding < 0) {
            padding = 0;
        }
        return " ".repeat(padding) + letters;
    }

    // 26 进制列字母：1 → A，26 → Z，27 → AA，30 → AD。
    private String columnLetters(int col) {
        StringBuilder letters = new StringBuilder();
        while (col > 0) {
            int remainder = (col - 1) % 26;
            letters.insert(0, (char) ('A' + remainder));
            col = (col - 1) / 26;
        }
        return letters.toString();
    }

    // 只给符号本身着色，符号两侧的填充空格保持背景色，列对齐不受影响。
    private String cellSymbol(Cell cell, boolean gameOver, Position position) {
        if (cell.isFlagged()) {
            return flagColor.paint(FLAG_SYMBOL);
        }
        if (!cell.isRevealed()) {
            return gameOver && cell.isMine() ? mineColor.paint(MINE_SYMBOL) : COVERED_SYMBOL;
        }
        if (cell.isMine()) {
            return position.equals(hitMine) ? hitMineColor.paint(HIT_MINE_SYMBOL) : mineColor.paint(MINE_SYMBOL);
        }
        if (cell.getAdjacentMineCount() == 0) {
            return EMPTY_SYMBOL;
        }
        return colorOf(cell.getAdjacentMineCount()).paint(String.valueOf(cell.getAdjacentMineCount()));
    }

    // 数字颜色：1 蓝、2 绿、3 红、4 紫、5 黄、6 青、7 灰、8 黑。
    private AnsiColor colorOf(int adjacentMineCount) {
        return switch (adjacentMineCount) {
            case 1 -> digitOneColor;
            case 2 -> digitTwoColor;
            case 3 -> digitThreeColor;
            case 4 -> digitFourColor;
            case 5 -> digitFiveColor;
            case 6 -> digitSixColor;
            case 7 -> digitSevenColor;
            case 8 -> digitEightColor;
            default -> AnsiColor.NONE;
        };
    }
}
