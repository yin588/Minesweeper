package com.echolab.minesweeper.model;

// 网格单元：记录自身是否有雷、相邻雷数以及显示状态。
public final class Cell {

    private boolean mine;
    private CellState state = CellState.COVERED;
    private int adjacentMineCount;

    public Cell(boolean mine) {
        this.mine = mine;
    }

    public boolean isMine() {
        return mine;
    }

    // 布雷阶段标记地雷。
    public void markAsMine() {
        this.mine = true;
    }

    public CellState getState() {
        return state;
    }

    public void setState(CellState state) {
        this.state = state;
    }

    public boolean isCovered() {
        return state == CellState.COVERED;
    }

    public boolean isRevealed() {
        return state == CellState.REVEALED;
    }

    public boolean isFlagged() {
        return state == CellState.FLAGGED;
    }

    public int getAdjacentMineCount() {
        return adjacentMineCount;
    }

    public void setAdjacentMineCount(int adjacentMineCount) {
        this.adjacentMineCount = adjacentMineCount;
    }

//  重置为初始状态（重新开局时使用）。
    public void reset() {
        this.mine = false;
        this.state = CellState.COVERED;
        this.adjacentMineCount = 0;
    }
}
