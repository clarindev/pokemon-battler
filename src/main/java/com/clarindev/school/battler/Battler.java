package com.clarindev.school.battler;

import com.clarindev.school.battler.model.Trainer;
import com.clarindev.school.battler.model.TrainerStats;
import com.clarindev.school.battler.service.PokemonCollection;
import com.clarindev.school.battler.ui.MenuManager;
import com.clarindev.school.battler.ui.TerminalReader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.text.Collator;
import java.util.HexFormat;
import java.util.Locale;

import static com.clarindev.school.battler.model.Trainer.LAST_SESSION;
import static com.clarindev.school.battler.repository.PokemonCollectionIO.PokemonCollectionIOException;
import static com.clarindev.school.battler.repository.PokemonCollectionIO.savePokemonCollection;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.Color.RED;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalPrinter.printlnStyled;
import static com.clarindev.school.battler.ui.TerminalReader.askYesNoQuestion;
import static com.clarindev.school.battler.ui.TerminalReader.readNormalizedString;

/**
 * Holds the {@link #main(String[])} method and the application loop.
 */
public class Battler {
    public static final String APPLICATION_NAME = "Pokémon Battler 3000";
    public static final String APPLICATION_VERSION = "1.0";
    public static final String PRINT_PREFIX = TerminalReader.getErrorPrefix();
    public static final Collator SWE_COLLATOR = Collator.getInstance(Locale.of("sv"));
    public static final int NAME_MIN_LENGTH = 1;
    public static final int NAME_MAX_LENGTH = 25;
    public static final int FILE_NAME_MIN_LENGTH = 1;
    public static final int FILE_NAME_MAX_LENGTH = 15;

    private final Trainer trainer;
    private boolean quit = false;

    private Battler() {
        String name = getUserName();
        PokemonCollection pokemonCollection = new PokemonCollection();
        TrainerStats stats = new TrainerStats();
        String nameEncoded = HexFormat.of().formatHex(name.getBytes(StandardCharsets.UTF_8));  // temporary solution
        Path basePath = Path.of("data/trainers", nameEncoded);
        trainer = new Trainer(name, pokemonCollection, stats, basePath);
        println();
        pause();
        printWelcomeMessage();
    }

    /**
     * Holds the application loop.
     */
    private void run() {
        MenuManager manager = new MenuManager(trainer);
        try {
            while (manager.displayMainMenu())
                ;
            quit();
        } catch (Exception e) {
            if (!quit) {
                println();
                pause();
                printlnStyled("\n" + PRINT_PREFIX + APPLICATION_NAME + " avslutas\n" +
                    " ".repeat(PRINT_PREFIX.length()) + "orsak: okänd", RED, false, false);
                quit();
            }
        }
    }

    /**
     * Should be called before quitting the application.
     */
    private void quit() {
        println();
        pause();
        try {
            savePokemonCollection(trainer.pokemonCollection().getPokemonCollection(),
                trainer.basePath().resolve(LAST_SESSION));
        } catch (PokemonCollectionIOException e) {
            println(PRINT_PREFIX + "det gick inte att spara '" +
                trainer.basePath().resolve(LAST_SESSION).getFileName() + "'");
            println();
            pause();
        }
        println(PRINT_PREFIX + "Hörs senare!");
        println();
        pause();
        quit = true;
    }

    /**
     * Asks the user to enter a name.
     * @return the entered name
     */
    private String getUserName() {
        println();
        pause();
        String name = null;
        while (name == null) {
            name = readNormalizedString("Ditt namn (" + NAME_MIN_LENGTH + "-" + NAME_MAX_LENGTH + " tecken)",
                NAME_MIN_LENGTH, NAME_MAX_LENGTH);
            pause();
            if (!askYesNoQuestion("Är '" + name + "' korrekt? (j/n)")) {
                name = null;
                pause();
            }
        }
        return name;
    }

    /**
     * Prints a welcome message.
     */
    private void printWelcomeMessage() {
        println("""
            Hej, %s!
            Välkommen till %s
            Version: %s
            
            Kom ihåg: Du kan återvända till föregående meny eller
                      avbryta en inmatning genom att trycka 'Enter'\
            """.formatted(trainer.name(), APPLICATION_NAME, APPLICATION_VERSION)
        );
    }

    /**
     * The application's entry point.
     * @param args required, not used
     */
    public static void main(String[] args) {
        Battler battler;
        try {
            battler = new Battler();
        }
        catch (Exception e) {
            return;
        }
        battler.run();
    }
}
