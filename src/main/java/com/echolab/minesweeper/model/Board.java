package com.echolab.minesweeper.model;

// 棋盘：持有网格单元并负责坐标范围内的查询，以及地雷周围的数字统计。
public final class Board {

    private final int rows;
    private final int cols;
    private final Cell[][] cells;

// 创建一个所有格子均无雷、相邻雷数为 0 的空棋盘。
    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                cells[row][col] = new Cell(false);
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }
//    获取坐标处的格子，调用方需保证坐标在棋盘范围内。
    public Cell cellAt(Position position) {
        return cells[position.row() - 1][position.col() - 1];
    }

    public boolean isInside(Position position) {
        return position.isInside(rows, cols);
    }
}
