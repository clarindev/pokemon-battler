/*
Author: C. Clarin
Created: 2026-11-26
Last changed: 2026-11-26
*/

package com.clarindev.school.battler.ui;

/**
 * Used to print to the terminal window.
 */
public class TerminalPrinter {
    // prevent external instantiation
    private TerminalPrinter() {}

    /**
     * Prints a text and then moves the cursor to the next line.
     * @param text the text to print
     */
    public static void println(String text) {
        printStyled(text + System.lineSeparator(), Color.DEFAULT, false, false);
    }

    /**
     * Moves the cursor to the next line.
     */
    public static void println() {
        printStyled(System.lineSeparator(), Color.DEFAULT, false, false);
    }

    /**
     * Prints a text.
     * @param text the text to print
     */
    public static void print(String text) {
        printStyled(text, Color.DEFAULT, false, false);
    }

    /**
     * Prints a styled text and then moves the cursor to the next line.
     * @param text the text to print
     * @param color the text color
     * @param bold true if the text should be bold, false otherwise
     * @param italic true if the text should be italicized, false otherwise
     */
    public static void printlnStyled(String text, Color color, boolean bold, boolean italic) {
        printStyled(text + System.lineSeparator(), color, bold, italic);
    }

    /**
     * Prints a styled text.
     * @param text the text to print
     * @param color the text color
     * @param bold true if the text should be bold, false otherwise
     * @param italic true if the text should be italicized, false otherwise
     */
    public static void printStyled(String text, Color color, boolean bold, boolean italic) {
        text = (text != null ? text.replaceAll("\n", System.lineSeparator()) : text);
        color = (color != null ? color : Color.DEFAULT);
        String style = "\33[" + (bold ? "1;" : "") + (italic ? "3;" : "") + color.code + "m";
        IO.print(style + text + "\33[m");
    }

    /**
     * Used to set a text color.
     */
    public enum Color {
        RED(31), GREEN(32), YELLOW(33), BLUE(34), MAGENTA(35), CYAN(36), DEFAULT(39);

        private final int code;

        Color(int code) {
            this.code = code;
        }
    }
}
