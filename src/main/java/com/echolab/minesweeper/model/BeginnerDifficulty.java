package com.echolab.minesweeper.model;

/**
 * 基础难度：9×9，10 颗雷。
 */
public final class BeginnerDifficulty extends Difficulty {

    public BeginnerDifficulty() {
        super("初级", 9, 9, 10);
    }
}
