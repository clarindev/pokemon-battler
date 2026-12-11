package com.clarindev.school.battler.model;

import com.clarindev.school.battler.repository.JsonFileHandler;
import com.clarindev.school.battler.service.PokemonCollection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.clarindev.school.battler.Battler.PRINT_PREFIX;
import static com.clarindev.school.battler.repository.JsonFileHandler.JsonIOException;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.Color.RED;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalPrinter.printlnStyled;

/**
 * Represents the user, that is: a Pokémon trainer, of the application.
 * @param name the trainer's name
 * @param pokemonCollection holds a Pokémon collection
 * @param stats holds stats about the battles this trainer has participated in
 * @param basePath the path to the base directory reserved for this trainer
 */
public record Trainer(String name, PokemonCollection pokemonCollection, TrainerStats stats, Path basePath) {
    /** Name of the file that holds the Pokémon collection used before closing the application. */
    public static final String LAST_SESSION = "last-session";
    /** Name of the file that holds the stats collected from battles that a trainer has participated in. */
    public static final String STATS = "stats";
    /** Name of the directory that holds the trainer's saved Pokémon collections. */
    public static final String COLLECTIONS = "collections";

    public Trainer {
        if (!pokemonCollection.loadPokemonCollection(basePath.resolve(LAST_SESSION))) {
            pokemonCollection.loadDefaultPokemonCollection(false);
        }
        if (!Files.isDirectory(basePath.resolve(COLLECTIONS))) {
            try {
                Files.createDirectories(basePath.resolve(COLLECTIONS));
            } catch (IOException e) {
                println();
                pause();
                printlnStyled(PRINT_PREFIX + "kunde inte skapa mappen att spara Pokémon samlingar i", RED, false, false);
            }
        }
    }

    /**
     * Saves the trainer stats.
     */
    public void saveTrainerStats() {
        Path filePath = basePath.resolve(STATS);
        try {
            JsonFileHandler.saveTrainerStats(stats, filePath);
        } catch (JsonIOException e) {
            println();
            pause();
            println(PRINT_PREFIX + "det gick inte att spara '" + filePath.getFileName() + "'");
        }
    }
}
