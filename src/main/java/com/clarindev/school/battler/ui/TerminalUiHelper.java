/*
Author: C. Clarin
Created: 2026-10-20
Last changed: 2026-11-26
*/

package com.clarindev.school.battler.ui;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalReader.Whitespace;
import static com.clarindev.school.battler.ui.TerminalReader.printErrorMessage;
import static com.clarindev.school.battler.ui.TerminalReader.readNormalizedString;
import static com.clarindev.school.battler.ui.TerminalReader.readString;
import static com.clarindev.school.battler.ui.TerminalReader.readStrippedString;
import static com.clarindev.school.battler.ui.TerminalReader.readWhitespaceRemovedString;

/**
 * Holds methods intended to be helpful when communicating with a user through the terminal.
 */
public class TerminalUiHelper {
    // prevent external instantiation
    private TerminalUiHelper() {}

    /**
     * Asks the user for a string that is unique according to the provided predicate.
     * @param message a message that describes what is being asked for
     * @param minLength the minimum length of the string
     * @param maxLength the maximum length of the string
     * @param whitespace describes how to handle whitespace in the entered string
     * @param predicate the predicate used when checking for uniqueness
     * @param notUnique a message displayed to the user when a string is not unique
     * @return a unique string
     */
    public static String getUniqueString(String message, int minLength, int maxLength, Whitespace whitespace,
                                         Predicate<String> predicate, String notUnique) {
        String uniqueString = null;
        while (uniqueString == null) {
            String input = switch (whitespace) {
                case KEEP      -> readString(message, minLength, maxLength);
                case NORMALIZE -> readNormalizedString(message, minLength, maxLength);
                case REMOVE    -> readWhitespaceRemovedString(message, minLength, maxLength);
                case STRIP     -> readStrippedString(message, minLength, maxLength);
            };
            if (!predicate.test(input)) {
                uniqueString = input;
            } else {
                printErrorMessage(notUnique + "\n'" + input + "'");
            }
        }
        return uniqueString;
    }

    /**
     * Prints a list of strings, row by row, prefixed with an index (starting from 1).
     * @param list the list to print
     * @param indentation the indentation used when printing a row
     */
    public static void printListNumbered(List<String> list, int indentation) {
        printListNumbered(list, String::toString, indentation);
    }

    /**
     * Prints a text for each object in a list, row by row, prefixed with an index (starting from 1).
     * @param list the objects for which each a text will be printed
     * @param textProvider provides what to print
     * @param indentation the indentation used when printing a row
     */
    public static <T> void printListNumbered(List<T> list, Function<T, String> textProvider, int indentation) {
        int indexWidth = String.valueOf(list.size()).length() + Math.max(indentation, 0);
        for (int i = 0; i < list.size(); i++) {
            String text = textProvider.apply(list.get(i)).replace("\n", "\n" + " ".repeat(indexWidth + 2));
            println(("%%%dd. %%s").formatted(indexWidth).formatted((i + 1), text));
        }
    }
}
