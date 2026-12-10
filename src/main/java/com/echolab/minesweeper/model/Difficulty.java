package com.echolab.minesweeper.model;

// 难度配置。预设难度通过子类提供，自定义难度可直接实例化。
public class Difficulty {

    private final String name;
    private final int rows;
    private final int cols;
    private final int mineCount;

    public Difficulty(String name, int rows, int cols, int mineCount) {
        this.name = name;
        this.rows = rows;
        this.cols = cols;
        this.mineCount = mineCount;
    }

    public String getName() {
        return name;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getMineCount() {
        return mineCount;
    }

    public int cellCount() {
        return rows * cols;
    }
}
