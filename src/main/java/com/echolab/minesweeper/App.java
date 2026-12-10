package com.echolab.minesweeper;

import com.echolab.minesweeper.model.Board;
import com.echolab.minesweeper.model.BeginnerDifficulty;
import com.echolab.minesweeper.model.Position;

public class App {

    public static void main(String[] args) {
        Board board = new Board(9, 9);
        Position first = new Position(1, 1);
        System.out.println("难度: " + new BeginnerDifficulty().getName());
        System.out.println("棋盘规格: " + board.getRows() + "×" + board.getCols());
        System.out.println("首格状态: " + board.cellAt(first).getState());
    }
}
