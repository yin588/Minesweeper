package com.echolab.minesweeper.model;

// 坐标（行号、列号均从 1 开始）。
public record Position(int row, int col) {

//   判断该坐标是否位于 rows × cols 的棋盘范围内。
    public boolean isInside(int rows, int cols) {
        return row >= 1 && row <= rows && col >= 1 && col <= cols;
    }
}
