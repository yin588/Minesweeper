package com.echolab.minesweeper;

import com.echolab.minesweeper.model.BeginnerDifficulty;
import com.echolab.minesweeper.model.Difficulty;
import com.echolab.minesweeper.service.GameRunner;
import com.echolab.minesweeper.ui.BoardRenderer;
import com.echolab.minesweeper.ui.ConsoleView;
import com.echolab.minesweeper.util.ConsoleIO;

import java.util.Random;

public class App {

    public static void main(String[] args) {
        ConsoleIO console = new ConsoleIO(System.in, ConsoleIO.createConsoleOutput());
        ConsoleView view = new ConsoleView(console, new BoardRenderer());
        Difficulty difficulty = new BeginnerDifficulty();
        new GameRunner(view, new Random()).run(difficulty);
    }
}
