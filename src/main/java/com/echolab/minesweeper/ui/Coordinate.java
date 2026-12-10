package com.echolab.minesweeper.ui;

// 用户输入的行列坐标（从 1 开始，尚未做棋盘范围校验）。
public record Coordinate(int row, int col) {
}
