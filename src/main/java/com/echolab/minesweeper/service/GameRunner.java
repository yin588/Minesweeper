package com.echolab.minesweeper.service;

import com.echolab.minesweeper.model.Difficulty;
import com.echolab.minesweeper.model.GameStatus;
import com.echolab.minesweeper.model.Position;
import com.echolab.minesweeper.ui.Command;
import com.echolab.minesweeper.ui.CommandType;
import com.echolab.minesweeper.ui.ConsoleView;
import com.echolab.minesweeper.util.GameTimer;

import java.util.Random;

// 游戏主循环：选择难度、进行多局对局、读取指令、刷新棋盘，直到玩家退出。
public class GameRunner {

    private enum Next {
        // 继续读取下一条指令
        CONTINUE,
        // 以相同难度开始新的一局（r / new）
        AGAIN,
        // 回到难度菜单
        MENU,
        // 退出程序
        EXIT
    }

    private final ConsoleView view;
    private final Random random;

    public GameRunner(ConsoleView view, Random random) {
        this.view = view;
        this.random = random;
    }

    public void run() {
        view.printWelcome();
        view.printHelp();
        Difficulty difficulty = view.chooseDifficulty();
        while (difficulty != null) {
            Next next = play(difficulty);
            if (next == Next.EXIT) {
                view.printBye();
                return;
            }
            if (next == Next.MENU) {
                difficulty = view.chooseDifficulty();
            }
        }
        view.printBye();
    }

    // 进行一局，返回下一局的去向（重玩本局、回到菜单或退出）。
    private Next play(Difficulty difficulty) {
        GameService game = new GameService(difficulty, random);
        GameTimer timer = new GameTimer();
        timer.start();
        view.printBoard(game, 0);
        boolean tipsShown = false;
        while (true) {
            view.console().print("> ");
            String line = view.console().readLine();
            if (line == null) {
                view.printInterrupted();
                return Next.EXIT;
            }
            Command command = Command.parse(line);
            if (command.type() == CommandType.QUIT) {
                return Next.EXIT;
            }
            if (command.type() == CommandType.NEW_GAME) {
                return Next.MENU;
            }
            Next next = handle(game, command, timer);
            if (next == Next.CONTINUE && game.getStatus() != GameStatus.IN_PROGRESS && !tipsShown) {
                // 对局刚结束：提示玩家可以重玩或重新选择难度。
                view.printGameOverTips();
                tipsShown = true;
            }
            if (next != Next.CONTINUE) {
                return next;
            }
        }
    }

    // 处理一条非退出类指令。
    private Next handle(GameService game, Command command, GameTimer timer) {
        switch (command.type()) {
            case HELP -> view.printHelp();
            case INVALID -> view.printInvalid(command.errorMessage());
            case OPEN, FLAG -> {
                return handleCellAction(game, command, timer);
            }
            case REPLAY -> {
                if (game.getStatus() == GameStatus.IN_PROGRESS) {
                    // 对局进行中不允许重开，避免误操作丢失进度。
                    view.printInvalid("对局进行中不能重玩，结束后输入 r 可重玩本局；输入 new 可重新选择难度。");
                    return Next.CONTINUE;
                }
                return Next.AGAIN;
            }
            default -> {
                // QUIT 与 NEW_GAME 在 play() 中处理。
            }
        }
        return Next.CONTINUE;
    }

    // 翻开或插旗；对局在这一次操作后结束时，只渲染结算画面。
    private Next handleCellAction(GameService game, Command command, GameTimer timer) {
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            view.printResult(ActionResult.GAME_OVER);
            return Next.CONTINUE;
        }
        Position position = new Position(command.row(), command.col());
        if (!game.getBoard().isInside(position)) {
            view.printResult(ActionResult.OUT_OF_BOUNDS);
            return Next.CONTINUE;
        }
        ActionResult result = command.type() == CommandType.OPEN
                ? game.open(position)
                : game.toggleFlag(position);
        if (result == ActionResult.MINE_HIT) {
            // 踩雷时只渲染结算画面，避免先输出中间局面造成排版混乱。
            view.markHitMine(position);
            view.printResult(result);
            view.printFinalBoard(game, timer.elapsedSeconds());
            return Next.AGAIN;
        }
        view.printResult(result);
        view.printBoard(game, timer.elapsedSeconds());
        if (result == ActionResult.GAME_WON) {
            return Next.AGAIN;
        }
        return Next.CONTINUE;
    }
}
