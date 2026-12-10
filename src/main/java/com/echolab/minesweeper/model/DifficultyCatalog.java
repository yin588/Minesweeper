package com.echolab.minesweeper.model;

//预设难度集合，供菜单展示与选择。
//自定义难度可在游戏进行中由用户输入即时创建，不在预设列表中。
public final class DifficultyCatalog {

    private DifficultyCatalog() {
    }

    public static Difficulty[] presets() {
        return new Difficulty[]{
                new BeginnerDifficulty(),
                new IntermediateDifficulty(),
                new AdvancedDifficulty()
        };
    }
}
