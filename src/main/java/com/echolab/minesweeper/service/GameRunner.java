package com.echolab.minesweeper.service;

import com.echolab.minesweeper.model.Difficulty;
import com.echolab.minesweeper.model.GameStatus;
import com.echolab.minesweeper.model.Position;
import com.echolab.minesweeper.ui.Command;
import com.echolab.minesweeper.ui.CommandType;
import com.echolab.minesweeper.ui.ConsoleView;

import java.util.Random;

// 游戏主循环：读取指令、执行操作、刷新棋盘，直到玩家退出。
public class GameRunner {

    private final ConsoleView view;
    private final Random random;

    public GameRunner(ConsoleView view, Random random) {
        this.view = view;
        this.random = random;
    }

    public void run(Difficulty difficulty) {
        GameService game = new GameService(difficulty, random);
        view.printWelcome();
        view.printHelp();
        view.printBoard(game);
        boolean running = true;
        while (running) {
            view.console().print("> ");
            String line = view.console().readLine();
            if (line == null) {
                view.printInterrupted();
                return;
            }
            running = handle(game, Command.parse(line));
        }
    }

    // 处理一条指令，返回 false 表示玩家选择退出。
    private boolean handle(GameService game, Command command) {
        switch (command.type()) {
            case QUIT -> {
                view.printBye();
                return false;
            }
            case HELP -> view.printHelp();
            case INVALID -> view.printInvalid(command.errorMessage());
            case OPEN, FLAG -> {
                if (game.getStatus() != GameStatus.IN_PROGRESS) {
                    view.printResult(ActionResult.GAME_OVER);
                    break;
                }
                Position position = new Position(command.row(), command.col());
                if (!game.getBoard().isInside(position)) {
                    view.printResult(ActionResult.OUT_OF_BOUNDS);
                    break;
                }
                ActionResult result = command.type() == CommandType.OPEN
                        ? game.open(position)
                        : game.toggleFlag(position);
                if (result == ActionResult.MINE_HIT) {
                    // 踩雷时只渲染结算画面，避免先输出中间局面造成排版混乱。
                    view.markHitMine(position);
                    view.printResult(result);
                    view.printFinalBoard(game);
                } else {
                    view.printResult(result);
                    view.printBoard(game);
                }
            }
        }
        return true;
    }
}
