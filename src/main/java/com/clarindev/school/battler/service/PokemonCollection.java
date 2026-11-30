package com.clarindev.school.battler.service;

import com.clarindev.school.battler.Battler;
import com.clarindev.school.battler.model.Attack;
import com.clarindev.school.battler.model.InvalidPokemonDataException;
import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.Type;
import com.clarindev.school.battler.repository.PokemonCollectionIO;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static com.clarindev.school.battler.Battler.SWE_COLLATOR;
import static com.clarindev.school.battler.model.Attack.ACCURACY_MAX;
import static com.clarindev.school.battler.model.Attack.ACCURACY_MIN;
import static com.clarindev.school.battler.model.Attack.BASE_DAMAGE_MAX;
import static com.clarindev.school.battler.model.Attack.BASE_DAMAGE_MIN;
import static com.clarindev.school.battler.model.Pokemon.ATTACKS_MAX_AMOUNT;
import static com.clarindev.school.battler.model.Pokemon.ATTACKS_MIN_AMOUNT;
import static com.clarindev.school.battler.model.Pokemon.HP_MAX;
import static com.clarindev.school.battler.model.Pokemon.HP_MIN;
import static com.clarindev.school.battler.model.Type.TYPES;
import static com.clarindev.school.battler.repository.PokemonCollectionIO.PokemonCollectionIOException;
import static com.clarindev.school.battler.service.DefaultPokemonCollectionProvider.getDefaultPokemon;
import static com.clarindev.school.battler.service.Pause.Duration.EXTENDED;
import static com.clarindev.school.battler.service.Pause.Duration.LONG;
import static com.clarindev.school.battler.service.Pause.Duration.MEDIUM;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.Color.*;
import static com.clarindev.school.battler.ui.TerminalPrinter.print;
import static com.clarindev.school.battler.ui.TerminalPrinter.printStyled;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalPrinter.printlnStyled;
import static com.clarindev.school.battler.ui.TerminalReader.EnterAllowedException;
import static com.clarindev.school.battler.ui.TerminalReader.Whitespace.NORMALIZE;
import static com.clarindev.school.battler.ui.TerminalReader.askYesNoQuestion;
import static com.clarindev.school.battler.ui.TerminalReader.readInt;
import static com.clarindev.school.battler.ui.TerminalReader.readNormalizedString;
import static com.clarindev.school.battler.ui.TerminalUiHelper.getUniqueString;
import static com.clarindev.school.battler.ui.TerminalUiHelper.printListNumbered;

/**
 * Represents the user's current collection of Pokémon and has methods to manipulate it.
 */
public class PokemonCollection {
    private static final List<Pokemon> POKEMON_COLLECTION = new ArrayList<>();
    private static final String PRINT_PREFIX = Battler.PRINT_PREFIX;

    /**
     * Creates and adds a new Pokémon.
     */
    public void createAndAddPokemon() {
        println();
        pause();
        println(PRINT_PREFIX + "Skapa");
        String name = getUniqueString(
            "Namn (" + Pokemon.NAME_MIN_LENGTH + "-" + Pokemon.NAME_MAX_LENGTH + " tecken)",
            Pokemon.NAME_MIN_LENGTH, Pokemon.NAME_MAX_LENGTH, NORMALIZE,
            input -> POKEMON_COLLECTION.stream().anyMatch(pokemon -> pokemon.getName().equalsIgnoreCase(input)),
            "det finns redan en Pokémon med det namnet");
        pause();
        Type type = selectType();
        pause();
        int hp = readInt("Max HP (" + HP_MIN + "-" + HP_MAX + ")", HP_MIN, HP_MAX);
        pause();
        int numberOfAttacks = readInt("Antal attacker (" + ATTACKS_MIN_AMOUNT + "-" + ATTACKS_MAX_AMOUNT + ")",
            ATTACKS_MIN_AMOUNT, ATTACKS_MAX_AMOUNT);
        List<Attack> attacks = new ArrayList<>();
        for (int i = 1; i <= numberOfAttacks; i++) {
            pause();
            println("• Attack" + (numberOfAttacks > 1 ? " " + i : ""));
            Attack attack = createAttack(attacks);
            if (!attacks.contains(attack)) {
                attacks.add(attack);
            } else {
                pause();
                println(PRINT_PREFIX + "'" + name + "' har redan denna attack");
                i--;
            }
        }
        pause();
        Pokemon pokemon = new Pokemon(name, type, hp, attacks);
        pokemon.printPokemon();
        if (askYesNoQuestion("Spara '" + pokemon.getName() + "'? (j/n)")) {
            POKEMON_COLLECTION.add(pokemon);
            POKEMON_COLLECTION.sort(Comparator.comparing(Pokemon::getName, SWE_COLLATOR));
            println();
            printPokemonMessage(pokemon, PokemonResponseCreator.getCreatedResponse());
            pause(EXTENDED);
        }
    }

    /**
     * Changes a Pokémon's type.
     * @param pokemon the Pokémon whose type to change
     */
    public void changePokemonType(Pokemon pokemon) {
        println();
        pause();
        Type previousType = pokemon.getType();
        println("• Nuvarande typ: " + previousType);
        Type newType = selectType();
        if (previousType != newType) {
            println();
            pokemon.setType(newType);
            printPokemonMessage(pokemon, PokemonResponseCreator.getEditedResponse());
        }
    }

    /**
     * Changes a Pokémon's HP.
     * @param pokemon the Pokémon whose HP to change
     */
    public void changePokemonHP(Pokemon pokemon) {
        println();
        pause();
        println("• Nuvarande max HP: " + pokemon.getMaxHp());
        pokemon.setMaxHp(readInt("Max HP (" + HP_MIN + "-" + HP_MAX + ")", HP_MIN, HP_MAX));
    }

    /**
     * Lets the user select one of the types in the Pokémon domin.
     * @return the selected type
     */
    private Type selectType() {
        printListNumbered(TYPES, Type::toString, 0);
        int selected = readInt("Typ", 1, TYPES.size()) - 1;
        return TYPES.get(selected);
    }

    /**
     * Lets the user create an attack. If the attack being created already is in the list passed here, then the user
     * won't be able to set the stats.
     * @param attacks a list of attacks, can be null
     * @return the created attack
     */
    private Attack createAttack(List<Attack> attacks) {
        String name = readNormalizedString(
            "Namn (" + Attack.NAME_MIN_LENGTH + "-" + Attack.NAME_MAX_LENGTH + " tecken)",
            Attack.NAME_MIN_LENGTH, Attack.NAME_MAX_LENGTH);
        pause();
        Type type = selectType();
        Attack attack = new Attack(name, type, BASE_DAMAGE_MIN, ACCURACY_MIN);
        if (attacks != null && attacks.contains(attack)) {
            return attack;
        }
        pause();
        int baseDamage = readInt("Basskada (" + BASE_DAMAGE_MIN + "-" + BASE_DAMAGE_MAX + ")",
            BASE_DAMAGE_MIN, BASE_DAMAGE_MAX);
        pause();
        int accuracy = readInt("Träffsäkerhet (" + ACCURACY_MIN + "-" + ACCURACY_MAX + ")",
            ACCURACY_MIN, ACCURACY_MAX);
        return attack.withStats(baseDamage, accuracy);
    }

    /**
     * Lets the user add an attack to one of its Pokémon, if possible.
     * @param pokemon the Pokémon to add an attack to
     */
    public void addAttack(Pokemon pokemon) {
        pause();
        List<Attack> attacks = pokemon.getBattleActions(Attack.class);
        if (attacks.size() == ATTACKS_MAX_AMOUNT) {
            println();
            println(PRINT_PREFIX + "'" + pokemon.getName() + "' har max antal tillåtna attacker");
            return;
        }
        Attack attack = createAttack(attacks);
        if (!attacks.contains(attack)) {
            pause();
            println("• " + attack.description().replace("\n", "\n  "));
            pause();
            if (askYesNoQuestion("Lägg till attack? (j/n)")) {
                pokemon.addOrReplaceBattleAction(attack);
            }
        } else {
            pause();
            println();
            println(PRINT_PREFIX + "'" + pokemon.getName() + "' har redan denna attack");
        }
    }

    /**
     * Lets the user remove an attack from one of its Pokémon, if possible.
     * @param pokemon the Pokémon to remove an attack from
     */
    public void removeAttack(Pokemon pokemon) {
        pause();
        List<Attack> attacks = pokemon.getBattleActions(Attack.class);
        if (attacks.size() == ATTACKS_MIN_AMOUNT) {
            println();
            println(PRINT_PREFIX + "'" + pokemon.getName() + "' har lägst antal tillåtna attacker");
            return;
        }
        int selected = readInt("Attack att ta bort", 1, attacks.size()) - 1;
        pause();
        if (askYesNoQuestion("Ta bort '" + attacks.get(selected).name() + "'? (j/n)")) {
            pokemon.removeBattleAction(attacks.get(selected));
        }
    }

    /**
     * Lets the user edit the stats of an attack held by one of its Pokémon.
     * @param pokemon the Pokémon that holds the attack whose stats is to be edited
     */
    public void editAttack(Pokemon pokemon) {
        pause();
        List<Attack> attacks = pokemon.getBattleActions(Attack.class);
        if (attacks.isEmpty()) {
            println();
            println(PRINT_PREFIX + "det finns ingen attack att redigera");
            return;
        }
        int selected = 0;
        if (attacks.size() > 1) {
            selected = readInt("Attack att redigera", 1, attacks.size()) - 1;
            pause();
        }
        Attack attack = attacks.get(selected);
        pause();
        int baseDamage = attack.baseDamage();
        try {
            baseDamage = readInt("Basskada (" + BASE_DAMAGE_MIN + "-" + BASE_DAMAGE_MAX +
                ", 'Enter' = " + attack.baseDamage() + ")", BASE_DAMAGE_MIN, BASE_DAMAGE_MAX);
        } catch (EnterAllowedException e) {
            // current value will be used
        }
        pause();
        int accuracy = attack.accuracy();
        try {
            accuracy = readInt("Träffsäkerhet (" + ACCURACY_MIN + "-" + ACCURACY_MAX +
                ", 'Enter' = " + attack.accuracy() + ")", ACCURACY_MIN, ACCURACY_MAX);
        } catch (EnterAllowedException e) {
            // current value will be used
        }
        pokemon.addOrReplaceBattleAction(attack.withStats(baseDamage, accuracy));
    }

    /**
     * Lets the user select one of its Pokémon to have it removed.
     */
    public void removePokemon() {
        println();
        pause();
        if (POKEMON_COLLECTION.isEmpty()) {
            println(PRINT_PREFIX + "det finns ingen Pokémon att radera");
            return;
        }
        println(PRINT_PREFIX + "Radera");
        printListNumbered(POKEMON_COLLECTION, Pokemon::getName, 0);
        int selected = readInt("", 1, POKEMON_COLLECTION.size()) - 1;
        pause();
        if (askYesNoQuestion("Radera '" + POKEMON_COLLECTION.get(selected).getName() + "'? (j/n)")) {
            println();
            printPokemonMessage(POKEMON_COLLECTION.get(selected), PokemonResponseCreator.getRemovedResponse());
            POKEMON_COLLECTION.remove(selected);
            pause(EXTENDED);
        }
    }

    /**
     * Removes all the user's Pokémon.
     */
    public void removeAllPokemon() {
        if (POKEMON_COLLECTION.isEmpty()) {
            println();
            pause();
            println(PRINT_PREFIX + "det finns inga Pokémon att radera");
            return;
        }
        pause();
        if (!askYesNoQuestion("Radera alla? (j/n)")) {
            return;
        }
        println();
        Collections.shuffle(POKEMON_COLLECTION);
        for (Pokemon pokemon : POKEMON_COLLECTION) {
            printPokemonMessage(pokemon, PokemonResponseCreator.getRemovedResponse());
        }
        POKEMON_COLLECTION.clear();
        pause(EXTENDED);
    }

    /**
     * Loads a Pokémon collection from file.
     * @param filePath the path to the file that holds the collection
     * @return true if the collection could be loaded, false otherwise
     */
    public boolean loadPokemonCollection(Path filePath) {
        boolean couldLoad = false;
        try {
            List<Pokemon> loaded = PokemonCollectionIO.loadPokemonCollection(filePath);
            POKEMON_COLLECTION.clear();
            POKEMON_COLLECTION.addAll(loaded);
            couldLoad = true;
        } catch (InvalidPokemonDataException e1) {
            println();
            pause();
            print(PRINT_PREFIX + "det gick inte att ladda '" + filePath.getFileName() + "'\n" +
                " ".repeat(PRINT_PREFIX.length()) + "ogiltig data: ");
            printlnStyled(e1.getMessage(), RED, false, false);
        } catch (PokemonCollectionIOException e2) {
            println();
            pause();
            println(PRINT_PREFIX + "det gick inte att ladda '" + filePath.getFileName() + "'");
        }
        return couldLoad;
    }

    /**
     * Loads the default Pokémon collection.
     * @param confirm true if the user should be asked to confirm before loading, false otherwise
     */
    public void loadDefaultPokemonCollection(boolean confirm) {
        if (confirm) {
            pause();
            if (!askYesNoQuestion("Ladda standardsamlingen? (j/n)")) {
                return;
            }
        }
        POKEMON_COLLECTION.clear();
        POKEMON_COLLECTION.addAll(getDefaultPokemon());
        println();
        pause();
        println(PRINT_PREFIX + "standardsamlingen laddad");
    }

    /**
     * Lets the user select one of its Pokémon to have information about it shown.
     */
    public void showPokemon() {
        println();
        pause();
        List<Pokemon> collection = getPokemonCollection();
        if (collection.isEmpty()) {
            println(PRINT_PREFIX + "det finns ingen Pokémon att visa");
            return;
        }
        println(PRINT_PREFIX + "Visa");
        printListNumbered(collection, Pokemon::getName, 0);
        int selected = readInt("", 1, collection.size()) - 1;
        println();
        pause();
        collection.get(selected).printPokemon();
    }

    /**
     * Shows information about all the user's Pokémon.
     */
    public void showAllPokemon() {
        println();
        List<Pokemon> collection = getPokemonCollection();
        if (collection.isEmpty()) {
            pause();
            println(PRINT_PREFIX + "det finns inga Pokémon att visa");
            return;
        }
        for (Pokemon pokemon : collection) {
            pause();
            pokemon.printPokemon();
        }
    }

    /**
     * @return the Pokémon collection as an unmodifiable list
     */
    public List<Pokemon> getPokemonCollection() {
        return POKEMON_COLLECTION.stream().toList();
    }

    /**
     * Prints a message from a Pokémon.
     * @param pokemon the Pokémon that has something to say
     * @param message what the Pokémon has to say
     */
    private void printPokemonMessage(Pokemon pokemon, String message) {
        pause(MEDIUM, LONG);
        printStyled(pokemon.getName() + ": ", GREEN, true, true);
        println(message);
    }
}
