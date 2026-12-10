package com.echolab.minesweeper;

import com.echolab.minesweeper.service.GameRunner;
import com.echolab.minesweeper.ui.AnsiColor;
import com.echolab.minesweeper.ui.BoardRenderer;
import com.echolab.minesweeper.ui.ConsoleView;
import com.echolab.minesweeper.util.ConsoleIO;
import com.echolab.minesweeper.util.LaunchOptions;

import java.util.Random;

public class App {

    public static void main(String[] args) {
        LaunchOptions options = LaunchOptions.parse(args);
        ConsoleIO console = new ConsoleIO(System.in, ConsoleIO.createConsoleOutput());
        AnsiColor colorMode = AnsiColor.colorsEnabled(options.isPlain() ? "plain" : null)
                ? AnsiColor.WHITE
                : AnsiColor.NONE;
        ConsoleView view = new ConsoleView(console, new BoardRenderer(colorMode));
        new GameRunner(view, new Random()).run();
    }
}