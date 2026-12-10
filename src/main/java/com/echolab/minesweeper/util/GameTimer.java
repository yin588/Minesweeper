package com.echolab.minesweeper.util;

// 对局计时器：记录从开局到结束（胜利或踩雷）经过的秒数。
public final class GameTimer {

    private long startMillis;

    public void start() {
        startMillis = System.currentTimeMillis();
    }

    // 已用时（毫秒）。
    public long elapsedMillis() {
        return System.currentTimeMillis() - startMillis;
    }

    // 已用时（秒，向下取整）。
    public long elapsedSeconds() {
        return elapsedMillis() / 1000;
    }
}
