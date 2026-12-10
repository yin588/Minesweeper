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

    // 列号放在列宽内居中，与下方格子符号处于同一竖直位置。
    // 超过 Z 之后用 AA、AB…… 表示；列宽不足两位字母时整体向左对齐。
    private String columnLabel(int col) {
        String label = columnLetters(col);
        if (label.length() >= COLUMN_WIDTH) {
            return label;
        }
        int padding = COLUMN_WIDTH - label.length();
        int leftPadding = padding / 2;
        return " ".repeat(leftPadding) + label + " ".repeat(padding - leftPadding);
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

    private String cellSymbol(Cell cell, boolean gameOver, Position position) {
        if (cell.isFlagged()) {
            return FLAG_SYMBOL;
        }
        if (!cell.isRevealed()) {
            return gameOver && cell.isMine() ? MINE_SYMBOL : COVERED_SYMBOL;
        }
        if (cell.isMine()) {
            return position.equals(hitMine) ? HIT_MINE_SYMBOL : MINE_SYMBOL;
        }
        if (cell.getAdjacentMineCount() == 0) {
            return EMPTY_SYMBOL;
        }
        return String.valueOf(cell.getAdjacentMineCount());
    }
}
