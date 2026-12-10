package com.echolab.minesweeper.ui;

import com.echolab.minesweeper.model.Board;
import com.echolab.minesweeper.model.Difficulty;
import com.echolab.minesweeper.model.Position;
import com.echolab.minesweeper.service.ActionResult;
import com.echolab.minesweeper.service.GameService;
import com.echolab.minesweeper.util.ConsoleIO;

// 控制台视图：负责所有与玩家的文字交互，不包含游戏规则。
public class ConsoleView {

    private final ConsoleIO console;
    private final BoardRenderer renderer;

    public ConsoleView(ConsoleIO console, BoardRenderer renderer) {
        this.console = console;
        this.renderer = renderer;
    }

    public ConsoleIO console() {
        return console;
    }

    public void printWelcome() {
        console.println("==================================");
        console.println("       控制台扫雷 Minesweeper       ");
        console.println("==================================");
    }

    public void printHelp() {
        console.println("[指令说明]");
        console.println("  o 行 列   / open 行 列  翻开格子");
        console.println("  f 行 列   / flag 行 列  切换插旗");
        console.println("  h / help                 查看帮助");
        console.println("  q / quit                 退出游戏");
        console.println("  列号可以写字母，例如 o 3 D 等价于 o 3 4。");
    }

    // 渲染完整局面：难度、剩余雷数、棋盘与当前状态。
    public void printBoard(GameService game) {
        Difficulty difficulty = game.getDifficulty();
        console.println();
        console.println(String.format("难度：%s  %d×%d  雷数：%d  剩余雷数（估算）：%d",
                difficulty.getName(), difficulty.getRows(), difficulty.getCols(),
                difficulty.getMineCount(), game.getRemainingMineEstimate()));
        Board board = game.getBoard();
        console.print(renderer.render(board, game.getStatus()));
        console.println();
    }

    // 对局结束后的结算画面：只渲染一次，且不混入其他文字。
    public void printFinalBoard(GameService game) {
        Difficulty difficulty = game.getDifficulty();
        console.println();
        console.println(String.format("[游戏结束] 难度：%s  %d×%d  雷数：%d",
                difficulty.getName(), difficulty.getRows(), difficulty.getCols(),
                difficulty.getMineCount()));
        Board board = game.getBoard();
        console.print(renderer.render(board, game.getStatus()));
        console.println();
    }

    public void printResult(ActionResult result) {
        switch (result) {
            case OK -> console.println("✔ 操作成功。");
            case OUT_OF_BOUNDS -> console.println("✘ 坐标超出棋盘范围，请重新输入。");
            case ALREADY_REVEALED -> console.println("✘ 该格子已经翻开，不能重复操作。");
            case FLAGGED -> console.println("✘ 该格子插着旗，如需翻开请先取消插旗（f 行 列）。");
            case GAME_OVER -> console.println("✘ 本局已结束，请输入 q 退出。");
            case MINE_HIT -> console.println("✘ 踩到地雷了！");
            case GAME_WON -> console.println("✔ 胜利！所有安全格都已翻开。");
        }
    }

    public void markHitMine(Position position) {
        renderer.markHitMine(position);
    }

    public void printInvalid(String message) {
        console.println("✘ " + message);
    }

    public void printInterrupted() {
        console.println();
        console.println("输入流已关闭，游戏结束。");
    }

    public void printBye() {
        console.println("感谢游玩，再见！");
    }
}
