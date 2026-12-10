package com.echolab.minesweeper.service;

import com.echolab.minesweeper.model.Board;
import com.echolab.minesweeper.model.Cell;
import com.echolab.minesweeper.model.CellState;
import com.echolab.minesweeper.model.Difficulty;
import com.echolab.minesweeper.model.GameStatus;
import com.echolab.minesweeper.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// 扫雷核心逻辑：布雷（第一步安全）、翻开、插旗、级联展开与胜负判定。
public class GameService {

    private final Difficulty difficulty;
    private final Random random;
    private final Board board;

    private GameStatus status = GameStatus.IN_PROGRESS;
    private boolean minesPlaced;
    private int revealedSafeCells;
    private int flagCount;

    public GameService(Difficulty difficulty, Random random) {
        this.difficulty = difficulty;
        this.random = random;
        this.board = new Board(difficulty.getRows(), difficulty.getCols());
    }

    public Board getBoard() {
        return board;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public GameStatus getStatus() {
        return status;
    }

    public int getFlagCount() {
        return flagCount;
    }

    // 剩余雷数估算：总雷数 - 已插旗数
    public int getRemainingMineEstimate() {
        return difficulty.getMineCount() - flagCount;
    }

    // 第一步翻开时再动态布雷，并保证首击格及其周围 8 格没有地雷。
    public ActionResult open(Position position) {
        if (status != GameStatus.IN_PROGRESS) {
            return ActionResult.GAME_OVER;
        }
        if (!board.isInside(position)) {
            return ActionResult.OUT_OF_BOUNDS;
        }
        Cell cell = board.cellAt(position);
        if (cell.isRevealed()) {
            return ActionResult.ALREADY_REVEALED;
        }
        if (cell.isFlagged()) {
            return ActionResult.FLAGGED;
        }
        if (!minesPlaced) {
            placeMines(position);
        }
        if (cell.isMine()) {
            cell.setState(CellState.REVEALED);
            revealAllMines();
            status = GameStatus.LOST;
            return ActionResult.MINE_HIT;
        }
        revealCascade(position);
        return evaluateWin() ? ActionResult.GAME_WON : ActionResult.OK;
    }

    // 切换插旗状态；已翻开的格子和游戏结束后的操作都会被拒绝。
    public ActionResult toggleFlag(Position position) {
        if (status != GameStatus.IN_PROGRESS) {
            return ActionResult.GAME_OVER;
        }
        if (!board.isInside(position)) {
            return ActionResult.OUT_OF_BOUNDS;
        }
        Cell cell = board.cellAt(position);
        if (cell.isRevealed()) {
            return ActionResult.ALREADY_REVEALED;
        }
        if (cell.isFlagged()) {
            cell.setState(CellState.COVERED);
            flagCount--;
        } else {
            cell.setState(CellState.FLAGGED);
            flagCount++;
        }
        return ActionResult.OK;
    }

    // 以首次点击为中心，其周围 3×3 范围内排除布雷。
    private void placeMines(Position safePosition) {
        List<Position> candidates = new ArrayList<>(board.getRows() * board.getCols());
        for (int row = 1; row <= board.getRows(); row++) {
            for (int col = 1; col <= board.getCols(); col++) {
                Position position = new Position(row, col);
                if (isWithinSafeArea(position, safePosition)) {
                    continue;
                }
                candidates.add(position);
            }
        }
        for (int i = candidates.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Position temp = candidates.get(i);
            candidates.set(i, candidates.get(j));
            candidates.set(j, temp);
        }
        for (int i = 0; i < difficulty.getMineCount(); i++) {
            board.placeMine(candidates.get(i));
        }
        for (int row = 1; row <= board.getRows(); row++) {
            for (int col = 1; col <= board.getCols(); col++) {
                Position position = new Position(row, col);
                board.cellAt(position).setAdjacentMineCount(board.countAdjacentMines(position));
            }
        }
        minesPlaced = true;
    }

    // 首次点击周围 3×3 属于安全区。
    private boolean isWithinSafeArea(Position position, Position safePosition) {
        return Math.abs(position.row() - safePosition.row()) <= 1
                && Math.abs(position.col() - safePosition.col()) <= 1;
    }

    // BFS 级联展开：遇到数字格立即停止扩散。
    private void revealCascade(Position start) {
        List<Position> queue = new ArrayList<>();
        queue.add(start);
        int head = 0;
        while (head < queue.size()) {
            Position current = queue.get(head++);
            Cell cell = board.cellAt(current);
            if (cell.isRevealed() || cell.isFlagged()) {
                continue;
            }
            cell.setState(CellState.REVEALED);
            revealedSafeCells++;
            if (board.isBlank(current)) {
                queue.addAll(board.adjacentPositionsOf(current));
            }
        }
    }

    // 判定胜利：所有非雷格子均已翻开。
    private boolean evaluateWin() {
        if (revealedSafeCells == board.getRows() * board.getCols() - difficulty.getMineCount()) {
            status = GameStatus.WON;
            return true;
        }
        return false;
    }

    // 失败时揭开全部地雷位置，插旗标记保留。
    private void revealAllMines() {
        for (int row = 1; row <= board.getRows(); row++) {
            for (int col = 1; col <= board.getCols(); col++) {
                Cell cell = board.cellAt(new Position(row, col));
                if (cell.isMine() && !cell.isFlagged()) {
                    cell.setState(CellState.REVEALED);
                }
            }
        }
    }
}
