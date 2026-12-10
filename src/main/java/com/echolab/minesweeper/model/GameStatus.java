package com.echolab.minesweeper.model;

// 一局游戏的生命周期状态。
public enum GameStatus {
    // 等待玩家下一步操作
    IN_PROGRESS,
    // 踩雷失败
    LOST,
    // 所有非雷格子全部翻开
    WON
}
