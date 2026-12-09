package com.clarindev.school.battler.ui;

import com.clarindev.school.battler.model.Type;
import com.clarindev.school.battler.model.action.Attack;
import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.Trainer;
import com.clarindev.school.battler.model.action.Potion;
import com.clarindev.school.battler.model.player.CpuPlayer;
import com.clarindev.school.battler.model.player.TrainerPlayer;
import com.clarindev.school.battler.repository.JsonFileHandler;
import com.clarindev.school.battler.repository.JsonFileHandler.JsonIOException;
import com.clarindev.school.battler.service.Battle;
import com.clarindev.school.battler.service.PokemonCollection;
import com.clarindev.school.battler.service.RandomAttacksProvider;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.clarindev.school.battler.Battler.FILE_NAME_MAX_LENGTH;
import static com.clarindev.school.battler.Battler.FILE_NAME_MIN_LENGTH;
import static com.clarindev.school.battler.Battler.PRINT_PREFIX;
import static com.clarindev.school.battler.Battler.SWE_COLLATOR;
import static com.clarindev.school.battler.model.Pokemon.HP_MAX;
import static com.clarindev.school.battler.model.Pokemon.HP_MIN;
import static com.clarindev.school.battler.model.Trainer.COLLECTIONS;
import static com.clarindev.school.battler.model.Type.TYPES;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.Color.RED;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalPrinter.printlnStyled;
import static com.clarindev.school.battler.ui.TerminalReader.EnterAllowedException;
import static com.clarindev.school.battler.ui.TerminalReader.askYesNoQuestion;
import static com.clarindev.school.battler.ui.TerminalReader.printErrorMessage;
import static com.clarindev.school.battler.ui.TerminalReader.readInt;
import static com.clarindev.school.battler.ui.TerminalReader.readNormalizedString;
import static com.clarindev.school.battler.ui.TerminalReader.setEnterAllowed;
import static com.clarindev.school.battler.ui.TerminalUiHelper.printListNumbered;

/**
 * Manages the application's menus.
 */
public class MenuManager {
    private final List<MainMenuItem> mainMenuItems = List.of(
        /*  1. */ MainMenuItem.BATTLE,
        /*  2. */ MainMenuItem.STATS,
        /*  3. */ MainMenuItem.SHOW,
        /*  4. */ MainMenuItem.SHOW_ALL,
        /*  5. */ MainMenuItem.CREATE,
        /*  6. */ MainMenuItem.EDIT,
        /*  7. */ MainMenuItem.REMOVE,
        /*  8. */ MainMenuItem.REMOVE_ALL,
        /*  9. */ MainMenuItem.FILES,
        /* 10. */ MainMenuItem.DEFAULT,
        /* 11. */ MainMenuItem.QUIT
    );
    private final Trainer trainer;
    private final PokemonCollection collection;
    private final Path collectionsDir;
    private boolean continueRunning = true;

    /**
     * @param trainer the Pokémon trainer that is using the application
     */
    public MenuManager(Trainer trainer) {
        this.trainer = trainer;
        collection = trainer.pokemonCollection();
        collectionsDir = trainer.basePath().resolve(COLLECTIONS);
    }

    /**
     * Displays the application's main menu and lets the user make a selection.
     * @return true if the application should continue running, false otherwise
     */
    public boolean displayMainMenu() {
        println();
        pause();
        printListNumbered(mainMenuItems, MainMenuItem::getMenuText, 0);
        setEnterAllowed(false);
        int selected = readInt("", 1, mainMenuItems.size()) - 1;
        setEnterAllowed(true);
        try {
            mainMenuItems.get(selected).execute(this);
        } catch (EnterAllowedException e) {
            // the user chose to go back to this menu by pressing 'Enter'
        }
        return continueRunning;
    }

    /**
     * Lets the user select a Pokémon for a battle and then starts the battle.
     */
    private void doBattle() {
        Pokemon pokemon;
        List<Pokemon> pokemonList = collection.getPokemonCollection();
        if (pokemonList.isEmpty()) {
            println();
            pause();
            println(PRINT_PREFIX + "det finns ingen Pokémon att välja");
            return;
        }
        while (true) {
            println();
            pause();
            println(PRINT_PREFIX + "Välj Pokémon");
            printListNumbered(pokemonList, Pokemon::getName, 0);
            int selected = readInt("", 1, pokemonList.size()) - 1;
            pokemon = pokemonList.get(selected);
            if (pokemon.hasFainted()) {
                println();
                pause();
                println(PRINT_PREFIX + "vald Pokémon är avsimmad, gör ett nytt försök");
                continue;
            }
            break;
        }
        TrainerPlayer player1 = new TrainerPlayer(Pokemon.copy(pokemon), trainer);
        Random random = new Random();
        Type type = TYPES.get(random.nextInt(TYPES.size()));
        int hp = random.nextInt((int) (HP_MAX * 0.85), HP_MAX + 1);
        hp = Math.max(hp, HP_MIN);
        CpuPlayer player2 = new CpuPlayer(new Pokemon("CPU", type, hp, RandomAttacksProvider.getRandomAttacks()));
        for (Pokemon currentPokemon : new Pokemon[]{player1.getPokemon(), player2.getPokemon()}) {
            currentPokemon.addOrReplaceBattleAction(new Potion(Potion.Strength.STRONG));
            currentPokemon.addOrReplaceBattleAction(new Potion(Potion.Strength.MEDIUM));
            currentPokemon.addOrReplaceBattleAction(new Potion(Potion.Strength.WEAK));
        }
        setEnterAllowed(false);
        new Battle(player1, player2).battle();
    }

    /**
     * Handles that the user selected to have its stats shown.
     */
    private void showStats() {
        trainer.stats().printStats();
    }

    /**
     * Handles that the user selected to have information about one of the Pokémon in the current collection shown.
     */
    private void showPokemon() {
        collection.showPokemon();
    }

    /**
     * Handles that the user selected to have information about all the Pokémon in the current collection shown.
     */
    private void showAllPokemon() {
        collection.showAllPokemon();
    }

    /**
     * Handles that the user selected to create a new Pokémon to add to the current collection.
     */
    private void createPokemon() {
        collection.createAndAddPokemon();
    }

    /**
     * Lets the user select a Pokémon from the current collection and then displays a menu from which the user can select
     * what to edit about the selected Pokémon.
     */
    private void displayEditPokemonMenu() {
        println();
        pause();
        List<Pokemon> pokemonList = collection.getPokemonCollection();
        if (pokemonList.isEmpty()) {
            println(PRINT_PREFIX + "det finns ingen Pokémon att redigera");
            return;
        }
        println(PRINT_PREFIX + "Redigera");
        printListNumbered(pokemonList, Pokemon::getName, 0);
        int selected = readInt("", 1, pokemonList.size()) - 1;
        Pokemon pokemon = pokemonList.get(selected);
        while (true) {
            println();
            pause();
            println("""
                 - %s -
                1. Ändra typ
                2. Ändra max HP
                3. Hantera attacker
                4. <- Tillbaka\
                """.formatted(pokemon.getName()));
            selected = readInt("", 1, 4);
            try {
                switch (selected) {
                    case 1 -> collection.changePokemonType(pokemon);
                    case 2 -> collection.changePokemonHP(pokemon);
                    case 3 -> displayManageAttacksMenu(pokemon);
                    case 4 -> { return; }
                }
            } catch (EnterAllowedException e) {
                // the user chose to go back to this menu by pressing 'Enter'
            }
        }
    }

    /**
     * Displays a menu that gives the user the possibility to manage the attacks held by a Pokémon from the current
     * collection.
     * @param pokemon the Pokémon to manage attacks for
     */
    private void displayManageAttacksMenu(Pokemon pokemon) {
        while (true) {
            println();
            pause();
            println("""
                 - %s -
                   • Attacker\
                """.formatted(pokemon.getName()));
            printListNumbered(pokemon.getBattleActions(Attack.class), Attack::description, 3);
            println("""
                1. Lägg till
                2. Ta bort
                3. Redigera
                4. <- Tillbaka\
                """);
            int selected = readInt("", 1, 4);
            try {
                switch (selected) {
                    case 1 -> collection.addAttack(pokemon);
                    case 2 -> collection.removeAttack(pokemon);
                    case 3 -> collection.editAttack(pokemon);
                    case 4 -> { return; }
                }
            } catch (EnterAllowedException e) {
                // the user chose to go back to this menu by pressing 'Enter'
            }
        }
    }

    /**
     * Handles that the user selected to have one of the Pokémon in the current collection removed.
     */
    private void removePokemon() {
        collection.removePokemon();
    }

    /**
     * Handles that the user selected to have all the Pokémon in the current collection removed.
     */
    private void removeAllPokemon() {
        collection.removeAllPokemon();
    }

    /**
     * Lists Pokémon collection files and displays a menu that gives the user the possibility to manage them.
     */
    private void displayFileManagingMenu() {
        while (true) {
            println();
            pause();
            List<String> fileNames;
            try (Stream<Path> stream = Files.list(collectionsDir)) {
                fileNames = stream
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .sorted(SWE_COLLATOR)
                    .toList();
            } catch (IOException e) {
                printlnStyled(PRINT_PREFIX + "kan inte lista sparade filer", RED, false, false);
                return;
            }
            println(PRINT_PREFIX + "Filhantering");
            if (!fileNames.isEmpty()) {
                println("   • Filer");
                printListNumbered(fileNames, 3);
            }
            println("""
                1. Ladda
                2. Spara
                3. Radera
                4. <- Tillbaka\
                """);
            int selected = readInt("", 1, 4);
            try {
                switch (selected) {
                    case 1 -> loadPokemonCollection(fileNames);
                    case 2 -> savePokemonCollection(fileNames);
                    case 3 -> deletePokemonCollection(fileNames);
                    case 4 -> { return; }
                }
            } catch (EnterAllowedException e) {
                // the user chose to go back to this menu by pressing 'Enter'
            }
        }
    }

    /**
     * Lets the user load a Pokémon collection from file.
     * @param fileNames file names of files that each contain a Pokémon collection
     */
    private void loadPokemonCollection(List<String> fileNames) {
        pause();
        if (!fileNames.isEmpty()) {
            int selected = readInt("Välj fil", 1, fileNames.size()) - 1;
            pause();
            if (askYesNoQuestion("Ladda '" + fileNames.get(selected) + "'? (j/n)")) {
                collection.loadPokemonCollection(collectionsDir.resolve(fileNames.get(selected)));
            }
        } else  {
            println();
            println(PRINT_PREFIX + "det finns ingen fil att ladda");
        }
    }

    /**
     * Lets the user save a Pokémon collection to file.
     * @param fileNames file names of files that each contain a Pokémon collection
     */
    private void savePokemonCollection(List<String> fileNames) {
        pause();
        String fileName = null;
        while (fileName == null) {
            fileName = readNormalizedString(
                "Filnamn (" + FILE_NAME_MIN_LENGTH + "-" + FILE_NAME_MAX_LENGTH + " tecken)",
                FILE_NAME_MIN_LENGTH, FILE_NAME_MAX_LENGTH);
            pause();
            if (fileName.matches(".*[\\\\/\"<>*?:|\\x00-\\x1F].*")) {
                printErrorMessage("ogiltigt filnamn\n'" + fileName + "'");
                fileName = null;
                pause();
            }
            if (fileName != null) {
                boolean fileExists = Files.exists(collectionsDir.resolve(fileName));
                if (askYesNoQuestion((!fileExists ? "Spara '" : "Skriv över '") + fileName + "'? (j/n)")) {
                    try {
                        JsonFileHandler.savePokemonCollection(
                            collection.getPokemonCollection(), collectionsDir.resolve(fileName));
                    } catch (JsonIOException e) {
                        println();
                        pause();
                        println(PRINT_PREFIX + "det gick inte att spara '" + fileName + "'");
                    }
                }
            }
        }
    }

    /**
     * Lets the user delete a file containing a Pokémon collection.
     * @param fileNames file names of files that each contain a Pokémon collection
     */
    private void deletePokemonCollection(List<String> fileNames) {
        pause();
        if (!fileNames.isEmpty()) {
            int selected = readInt("Välj fil", 1, fileNames.size()) - 1;
            pause();
            if (askYesNoQuestion("Radera '" + fileNames.get(selected) + "'? (j/n)")) {
                try {
                    Files.delete(collectionsDir.resolve(fileNames.get(selected)));
                } catch (IOException e) {
                    println();
                    pause();
                    println(PRINT_PREFIX + "det gick inte att radera '" + fileNames.get(selected) + "'");
                }
            }
        } else  {
            println();
            println(PRINT_PREFIX + "det finns ingen fil att radera");
        }
    }

    /**
     * Handles that the user selected to load the default Pokémon collection.
     */
    private void loadDefaultPokemonCollection() {
        collection.loadDefaultPokemonCollection(true);
    }

    /**
     * Handles that the user selected to quit the application.
     */
    private void quit() {
        pause();
        if (askYesNoQuestion("Avsluta? (j/n)")) {
            continueRunning = false;
        }
    }

    /**
     * The application's main menu items.
     */
    private enum MainMenuItem {
        /*  1. Start a battle. */        BATTLE     ("Strid",             MenuManager::doBattle),
        /*  2. Show statistics. */       STATS      ("Statistik",         MenuManager::showStats),
        /*  3. Show a Pokémon. */        SHOW       ("Visa",              MenuManager::showPokemon),
        /*  4. Show all Pokémon. */      SHOW_ALL   ("Visa alla",         MenuManager::showAllPokemon),
        /*  5. Create a Pokémon. */      CREATE     ("Skapa",             MenuManager::createPokemon),
        /*  6. Edit a Pokémon. */        EDIT       ("Redigera",          MenuManager::displayEditPokemonMenu),
        /*  7. Remove a Pokémon. */      REMOVE     ("Radera",            MenuManager::removePokemon),
        /*  8. Remove all Pokémon. */    REMOVE_ALL ("Radera alla",       MenuManager::removeAllPokemon),
        /*  9. Manage files. */          FILES      ("Hantera filer",     MenuManager::displayFileManagingMenu),
        /* 10. Default collection. */    DEFAULT    ("Standardsamlingen", MenuManager::loadDefaultPokemonCollection),
        /* 11. Quit the application. */  QUIT       ("Avsluta",           MenuManager::quit);

        private final String menuText;
        private final Consumer<MenuManager> action;

        MainMenuItem(String menuText, Consumer<MenuManager> action) {
            this.menuText = menuText;
            this.action = action;
        }

        /**
         * @return the text associated with the main menu item
         */
        private String getMenuText() {
            return menuText;
        }

        /**
         * Executes the action associated with the main menu item.
         * @param manager the MenuManager object used by the action
         */
        private void execute(MenuManager manager) {
            action.accept(manager);
        }
    }
}
