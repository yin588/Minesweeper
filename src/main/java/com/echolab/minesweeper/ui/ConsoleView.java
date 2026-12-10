package com.echolab.minesweeper.ui;

import com.echolab.minesweeper.model.Board;
import com.echolab.minesweeper.model.Difficulty;
import com.echolab.minesweeper.model.DifficultyCatalog;
import com.echolab.minesweeper.model.GameStatus;
import com.echolab.minesweeper.model.Position;
import com.echolab.minesweeper.service.ActionResult;
import com.echolab.minesweeper.service.GameService;
import com.echolab.minesweeper.util.ConsoleIO;
import com.echolab.minesweeper.util.InputParser;

// 控制台视图：负责所有与玩家的文字交互，不包含游戏规则。
public class ConsoleView {

    // 自定义难度的上限，防止棋盘过大或雷数不合理。
    private static final int MAX_ROWS = 50;
    private static final int MAX_COLS = 50;
    private static final int MIN_CELLS = 5;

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
        console.println("  对局结束后可用 new 重新选择难度、r 重玩本局。");
    }

    // 难度菜单：可选预设难度、自定义，或退出。
    // 返回选中的难度；返回 null 表示玩家选择退出。
    public Difficulty chooseDifficulty() {
        Difficulty[] presets = DifficultyCatalog.presets();
        console.println();
        console.println("[选择难度]（直接回车默认初级）");
        for (int i = 0; i < presets.length; i++) {
            Difficulty preset = presets[i];
            console.println(String.format("  %d. %s  %d×%d，%d 颗雷",
                    i + 1, preset.getName(), preset.getRows(), preset.getCols(), preset.getMineCount()));
        }
        console.println(String.format("  %d. 自定义", presets.length + 1));
        console.println("  q. 退出");
        while (true) {
            console.print("请选择（1-" + (presets.length + 1) + " 或 q）> ");
            String line = console.readLine();
            if (line == null) {
                return null;
            }
            String choice = line.trim();
            if (choice.isEmpty() || "1".equals(choice)) {
                return presets[0];
            }
            for (int i = 1; i < presets.length; i++) {
                if (String.valueOf(i + 1).equals(choice)) {
                    return presets[i];
                }
            }
            if (String.valueOf(presets.length + 1).equals(choice)) {
                Difficulty custom = readCustomDifficulty();
                if (custom != null) {
                    return custom;
                }
                continue;
            }
            if ("q".equalsIgnoreCase(choice) || "quit".equalsIgnoreCase(choice) || "退出".equals(choice)) {
                return null;
            }
            printInvalid("无效的选择“" + line.trim() + "”，请输入 1-" + (presets.length + 1) + " 或 q。");
        }
    }

    // 读取自定义难度：先读行列，再读雷数；输入 b 时取消并回到难度菜单。
    private Difficulty readCustomDifficulty() {
        console.println("大小范围 2-" + MAX_ROWS + " 行、" + MAX_COLS + " 列，输入 b 返回。");
        Integer rows = readPositive("行数（2-" + MAX_ROWS + "）> ", MAX_ROWS);
        if (rows == null) {
            return null;
        }
        Integer cols = readPositive("列数（2-" + MAX_COLS + "）> ", MAX_COLS);
        if (cols == null) {
            return null;
        }
        if (rows * cols < MIN_CELLS) {
            printInvalid("棋盘太小：至少需要 " + MIN_CELLS + " 个格子。");
            return null;
        }
        int maxMines = rows * cols - 9;
        Integer mines = readPositive("雷数（1-" + maxMines + "）> ", maxMines);
        if (mines == null) {
            return null;
        }
        return new Difficulty("自定义", rows, cols, mines);
    }

    // 读取一个正整数，超过 limit 时报错；输入 b 或输入流关闭时返回 null。
    private Integer readPositive(String prompt, int limit) {
        while (true) {
            console.print(prompt);
            String line = console.readLine();
            if (line == null) {
                return null;
            }
            String token = line.trim();
            if ("b".equalsIgnoreCase(token)) {
                return null;
            }
            if (InputParser.isPositiveInteger(token)) {
                long value = Long.parseLong(token);
                if (value <= limit) {
                    return (int) value;
                }
                printInvalid("数值 " + value + " 超出范围，最大为 " + limit + "。");
            } else {
                printInvalid("“" + token + "”不是正整数，请输入 1-" + limit + " 之间的数字。");
            }
        }
    }

    // 渲染完整局面：难度、剩余雷数、已用时、棋盘与当前状态。
    public void printBoard(GameService game, long elapsedSeconds) {
        Difficulty difficulty = game.getDifficulty();
        console.println();
        console.println(String.format("难度：%s  %d×%d  雷数：%d  剩余雷数（估算）：%d  用时：%d 秒",
                difficulty.getName(), difficulty.getRows(), difficulty.getCols(),
                difficulty.getMineCount(), game.getRemainingMineEstimate(), elapsedSeconds));
        printGrid(game);
    }

    // 对局结束后的结算画面：只渲染一次，且不混入其他文字。
    public void printFinalBoard(GameService game, long elapsedSeconds) {
        Difficulty difficulty = game.getDifficulty();
        String outcome = game.getStatus() == GameStatus.WON ? "胜利" : "失败";
        console.println();
        console.println(String.format("[游戏结束] 结果：%s  难度：%s  %d×%d  雷数：%d  用时：%d 秒",
                outcome, difficulty.getName(), difficulty.getRows(), difficulty.getCols(),
                difficulty.getMineCount(), elapsedSeconds));
        printGrid(game);
    }

    private void printGrid(GameService game) {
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
            case GAME_OVER -> console.println("✘ 本局已结束，请输入 new 重新选择难度或 q 退出。");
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

    public void printGameOverTips() {
        console.println("提示：输入 new 重新选择难度，输入 r 重玩本局，输入 q 退出。");
    }

    public void printInterrupted() {
        console.println();
        console.println("输入流已关闭，游戏结束。");
    }

    public void printBye() {
        console.println("感谢游玩，再见！");
    }
}
