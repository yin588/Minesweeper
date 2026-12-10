package com.echolab.minesweeper.service;

// 玩家操作的结果类型，由控制台层据此生成提示信息。
public enum ActionResult {
    // 操作成功执行
    OK,
    // 坐标超出棋盘范围
    OUT_OF_BOUNDS,
    // 已翻开的格子不可再操作
    ALREADY_REVEALED,
    // 插旗状态下拒绝翻开
    FLAGGED,
    // 踩雷，本局失败
    MINE_HIT,
    // 本次操作后游戏胜利
    GAME_WON,
    // 游戏已结束，拒绝操作
    GAME_OVER
}
