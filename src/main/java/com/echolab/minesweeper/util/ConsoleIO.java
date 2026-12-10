package com.echolab.minesweeper.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.util.Scanner;

// 控制台输入输出工具：统一读写编码，处理 stdin 关闭与 UTF-8/控制台编码不匹配的情况。
public final class ConsoleIO {

    private static final String CONSOLE_ENCODING_PROPERTY = "stdout.encoding";

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.out = out;
        this.scanner = new Scanner(new BufferedReader(new InputStreamReader(in, Charset.defaultCharset())));
    }

    // 按控制台实际编码重建输出流：Windows 中文控制台默认 GBK，避免中文提示显示乱码。
    public static PrintStream createConsoleOutput() {
        String encodingName = System.getProperty(CONSOLE_ENCODING_PROPERTY);
        if (encodingName == null || !Charset.isSupported(encodingName)) {
            return System.out;
        }
        return new PrintStream(System.out, true, Charset.forName(encodingName));
    }

    public String readLine() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        try {
            return scanner.nextLine();
        } catch (IllegalStateException e) {
            return null;
        }
    }

    public void print(String text) {
        out.print(text);
    }

    public void println(String text) {
        out.println(text);
    }

    public void println() {
        out.println();
    }

    public void flush() {
        out.flush();
    }
}