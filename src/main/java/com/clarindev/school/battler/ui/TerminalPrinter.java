/*
Author: C. Clarin
Created: 2026-11-26
Last changed: 2026-11-30
*/

package com.clarindev.school.battler.ui;

/**
 * Used to print to the terminal window.
 */
public class TerminalPrinter {
    // prevent external instantiation
    private TerminalPrinter() {}

    /**
     * Prints the string representation of an object and then moves the cursor to the next line.
     * @param object the object to print
     */
    public static void println(Object object) {
        printStyled(object + System.lineSeparator(), Color.DEFAULT, false, false);
    }

    /**
     * Moves the cursor to the next line.
     */
    public static void println() {
        printStyled(System.lineSeparator(), Color.DEFAULT, false, false);
    }

    /**
     * Prints the string representation of an object.
     * @param object the object to print
     */
    public static void print(Object object) {
        printStyled(object, Color.DEFAULT, false, false);
    }

    /**
     * Prints the string representation of an object with styling and then moves the cursor to the next line.
     * @param object the object to print
     * @param color the text color
     * @param bold true if the text should be bold, false otherwise
     * @param italic true if the text should be italicized, false otherwise
     */
    public static void printlnStyled(Object object, Color color, boolean bold, boolean italic) {
        printStyled(object + System.lineSeparator(), color, bold, italic);
    }

    /**
     * Prints the string representation of an object and then moves the cursor to the next line.
     * @param object the object to print
     * @param color the text color
     * @param bold true if the text should be bold, false otherwise
     * @param italic true if the text should be italicized, false otherwise
     */
    public static void printStyled(Object object, Color color, boolean bold, boolean italic) {
        object = (object != null ? object.toString().replaceAll("\n", System.lineSeparator()) : object);
        color = (color != null ? color : Color.DEFAULT);
        String style = "\33[" + (bold ? "1;" : "") + (italic ? "3;" : "") + color.code + "m";
        IO.print(style + object + "\33[m");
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
