package com.clarindev.school.battler.model;

import com.clarindev.school.battler.service.PokemonCollection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.clarindev.school.battler.Battler.PRINT_PREFIX;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.Color.RED;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalPrinter.printlnStyled;

/**
 * Represents the user (that is a Pokémon trainer) of the application.
 * @param name the trainer's name
 * @param pokemonCollection holds a Pokémon collection
 * @param lastSessionPath the path to the file that contains the Pokémon collection used when the application closed down
 * @param collectionsPath the path to the directory used for storing Pokémon collection files
 */
public record Trainer(String name, PokemonCollection pokemonCollection, Path lastSessionPath, Path collectionsPath) {
    public Trainer {
        if (name == null || name.isBlank() ||
                pokemonCollection == null || lastSessionPath == null || collectionsPath == null) {
            throw new IllegalArgumentException(
                "check the arguments, none of them can be null and 'name' cannot be empty or blank");
        }

        if (!pokemonCollection.loadPokemonCollection(lastSessionPath)) {
            pokemonCollection.loadDefaultPokemonCollection(false);
        }
        if (!Files.isDirectory(collectionsPath)) {
            try {
                Files.createDirectories(collectionsPath);
            } catch (IOException e) {
                println();
                pause();
                printlnStyled(PRINT_PREFIX + "kunde inte skapa mappen att spara Pokémon samlingar i", RED, false, false);
            }
        }
    }
}
