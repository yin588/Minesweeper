package com.echolab.minesweeper.model;

import java.util.ArrayList;
import java.util.List;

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

    // 在指定坐标标记地雷。
    public void placeMine(Position position) {
        cellAt(position).markAsMine();
    }

    // 越界坐标返回 null，便于调用方处理。
    public Cell cellAtOrNull(Position position) {
        return isInside(position) ? cellAt(position) : null;
    }

    // 周围 8 格的所有有效相邻坐标（忽略越界位置）。
    public List<Position> adjacentPositionsOf(Position position) {
        List<Position> adjacentPositions = new ArrayList<>(8);
        for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
            for (int colOffset = -1; colOffset <= 1; colOffset++) {
                if (rowOffset == 0 && colOffset == 0) {
                    continue;
                }
                Position adjacent = new Position(position.row() + rowOffset, position.col() + colOffset);
                if (isInside(adjacent)) {
                    adjacentPositions.add(adjacent);
                }
            }
        }
        return adjacentPositions;
    }

    // 统计某格周围 8 格中的地雷数量。
    public int countAdjacentMines(Position position) {
        int count = 0;
        for (Position adjacent : adjacentPositionsOf(position)) {
            if (cellAt(adjacent).isMine()) {
                count++;
            }
        }
        return count;
    }

    // 是否为空白格：不是雷、周围没有雷，是级联展开的扩散点。
    public boolean isBlank(Position position) {
        Cell cell = cellAt(position);
        return !cell.isMine() && cell.getAdjacentMineCount() == 0;
    }
}
