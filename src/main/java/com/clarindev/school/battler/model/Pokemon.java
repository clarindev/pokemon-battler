package com.clarindev.school.battler.model;

import com.clarindev.school.battler.Battler;
import com.clarindev.school.battler.model.action.Attack;
import com.clarindev.school.battler.model.action.BattleAction;
import com.clarindev.school.battler.model.action.Potion;
import com.clarindev.school.battler.ui.TerminalPrinter.Color;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;

import static com.clarindev.school.battler.Battler.SWE_COLLATOR;
import static com.clarindev.school.battler.service.Pause.Duration.LONG;
import static com.clarindev.school.battler.service.Pause.Duration.MEDIUM;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.printStyled;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;

/**
 * Represents a Pokémon. Use the constants of this class as an aid to ensure valid data is passed to it.
 */
@SuppressWarnings({"StringConcatenationInLoop", "SizeReplaceableByIsEmpty"})
public class Pokemon {
    /** The minimum length the name of a Pokémon can have */
    public static final int NAME_MIN_LENGTH = Battler.NAME_MIN_LENGTH;
    /** The maximum length the name of a Pokémon can have */
    public static final int NAME_MAX_LENGTH = Battler.NAME_MAX_LENGTH;
    /** The minimum HP a Pokémon should be allowed to have. */
    public static final int HP_MIN = 0;
    /** The maximum HP a Pokémon should be allowed to have. */
    public static final int HP_MAX = 500;
    /** The minimum amount of attacks a Pokémon can hold. */
    public static final int ATTACKS_MIN_AMOUNT = 1;
    /** The maximum amount of attacks a Pokémon can hold. */
    public static final int ATTACKS_MAX_AMOUNT = 4;

    private final String name;
    private Type type;
    private int currentHp;
    private int maxHp;
    private final Set<BattleAction> actions = new HashSet<>();

    /**
     * @param name the Pokémon's name
     * @param type the type of Pokémon
     * @param currentHp the current HP of the Pokémon
     * @param maxHp the maximum HP of the Pokémon
     * @param attacks the attacks to be held by the Pokémon
     * @throws InvalidPokemonDataException Pokémon domain object received invalid data, unchecked exception
     */
    public Pokemon(
            @JsonProperty("name")      String name,
            @JsonProperty("type")      Type type,
            @JsonProperty("currentHp") int currentHp,
            @JsonProperty("maxHp")     int maxHp,
            @JsonProperty("attacks")   List<Attack> attacks) {
        StringJoiner errors = new StringJoiner("  |  ");
        if (name == null) {
            errors.add("'name' cannot be null");
        } else {
            name = name.strip();
        }
        if (name != null && (name.length() < NAME_MIN_LENGTH || name.length() > NAME_MAX_LENGTH)) {
            errors.add("name length must be between " + NAME_MIN_LENGTH + " and " + NAME_MAX_LENGTH +
                ", is " + name.length() + (!name.isEmpty() ? " (name: " + name + ")" : ""));
        }
        if (type == null) {
            errors.add("'type' cannot be null");
        }
        boolean canSetMaxHp = true;
        if (maxHp < HP_MIN || maxHp > HP_MAX) {
            errors.add("'maxHp' ("  + maxHp + ") is not in range (" + HP_MIN + "-" + HP_MAX + ")");
            canSetMaxHp = false;
        }
        if (!canSetMaxHp) {
            errors.add("cannot validate 'currentHp' (maximum HP not set)");
        }
        else if (currentHp < HP_MIN || currentHp > maxHp) {
            errors.add("'currentHp' (" + currentHp + ") is not in range (" + HP_MIN + "-" + maxHp + ")");
        }
        Set<Attack> uniqueAttacks = null;
        if (attacks == null) {
            errors.add("'attacks' cannot be null");
        } else {
            List<Attack> nonNullAttacks = attacks.stream().filter(Objects::nonNull).toList();
            uniqueAttacks = new HashSet<>(nonNullAttacks);
            if (uniqueAttacks.size() < nonNullAttacks.size()) {
                errors.add("'attacks': an attack should not be equal to another attack");
            }
            else if (uniqueAttacks.size() < ATTACKS_MIN_AMOUNT || uniqueAttacks.size() > ATTACKS_MAX_AMOUNT) {
                errors.add("number of attacks must be between " + ATTACKS_MIN_AMOUNT + " and " + ATTACKS_MAX_AMOUNT +
                    ", is " + uniqueAttacks.size());
            }
        }
        if (errors.length() > 0) {
            throw new InvalidPokemonDataException(errors.toString());
        }
        this.name = name;
        this.type = type;
        this.currentHp = currentHp;
        this.maxHp = maxHp;
        this.actions.addAll(Objects.requireNonNull(uniqueAttacks));
    }

    /**
     * @param name the Pokémon's name
     * @param type the type of Pokémon
     * @param hp the initial and maximum HP of the Pokémon
     * @param attacks the attacks to be held by the Pokémon
     * @throws InvalidPokemonDataException Pokémon domain object received invalid data, unchecked exception
     */
    public Pokemon(String name, Type type, int hp, List<Attack> attacks) {
        this(name, type, hp, hp, attacks);
    }

    /**
     * @return a copy of this Pokémon
     */
    @JsonIgnore
    public Pokemon getCopy() {
        return new Pokemon(name,type, maxHp, getAttacks());
    }

    /**
     * @return the Pokémon's name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the type of Pokémon
     */
    public Type getType() {
        return type;
    }

    /**
     * @param type the type the Pokémon should transform into
     */
    public void setType(Type type) {
        if (type != null) {
            this.type = type;
        }
    }

    /**
     * @return the current HP of the Pokémon
     */
    public int getCurrentHp() {
        return currentHp;
    }

    /**
     * @param hp the HP with which to decrease the Pokémon's current HP, should not be negative
     */
    public void takeDamage(int hp) {
        currentHp = Math.max(currentHp - (Math.max(hp, 0)), HP_MIN);
    }

    /**
     * @param hp the HP with which to increase the Pokémon's current HP, should not be negative
     */
    public void heal(int hp) {
        currentHp = Math.min(currentHp + (Math.max(hp, 0)), HP_MAX);
    }

    /**
     * @return true if the Pokémon has fainted, false otherwise
     */
    public boolean hasFainted() {
        return currentHp <= 0;  // just in case, "==" should be enough
    }

    /**
     * @return the maximum HP of the Pokémon
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Sets, if maxHp is valid, the new maximum HP of the Pokémon.
     * Note: This will also, proportionally, adjust the current HP.
     * @param maxHp the new maximum HP of the Pokémon
     */
    public void setMaxHp(int maxHp) {
        if (maxHp >= HP_MIN && maxHp <= HP_MAX) {
            if (this.maxHp != 0) {
                currentHp = Math.min(new BigDecimal(currentHp)
                    .multiply(new BigDecimal(maxHp))
                    .divide(new BigDecimal(this.maxHp), RoundingMode.HALF_UP)
                    .intValue(), maxHp);
            } else {
                currentHp = maxHp;
            }
            this.maxHp = maxHp;
        }
    }

    /**
     * Adds, or replaces a BattleAction object held, if possible.
     * @param action the BattleAction object to add, or replace with one held
     */
    public void addOrReplaceBattleAction(BattleAction action) {
        if (action != null) {
            actions.remove(action);  // if replacing, then we must remove the object that is equal to 'action' first
            actions.add(action);
            if (action instanceof Attack && getAttacks().size() > ATTACKS_MAX_AMOUNT) {
                actions.remove(action);
            }
        }
    }

    /**
     * Removes a BattleAction object held, if possible.
     * @param action the BattleAction object to remove
     */
    public void removeBattleAction(BattleAction action) {
        if (action != null &&
                !(action instanceof Attack && getAttacks().size() == ATTACKS_MIN_AMOUNT)) {
            actions.remove(action);
        }
    }

    /**
     * @return an unmodifiable list of all BattleAction objects
     */
    @JsonIgnore
    public List<BattleAction> getBattleActions() {
        return getBattleActions(BattleAction.class);
    }

    /**
     * @param type the type of BattleAction to put in the list to return
     * @return an unmodifiable list of BattleAction objects of the specified type
     */
    @JsonIgnore
    public <T extends BattleAction> List<T> getBattleActions(Class<T> type) {
        if (type == null) {
            throw new IllegalArgumentException();
        }
        return actions.stream()
            .filter(type::isInstance)
            .map(type::cast)
            .sorted(Comparator.comparingInt(Pokemon::actionOrder).thenComparing(BattleAction::description, SWE_COLLATOR))
            .toList();
    }

    /**
     * @param action the BattleAction object whose sort order is to be determined
     * @return the sort order value of the supplied BattleAction object
     */
    private static int actionOrder(BattleAction action) {
        return switch (action) {
            case Attack _ -> 1;
            case Potion _ -> 2;
        };
    }

    /**
     * @return an unmodifiable list containing the attacks held by the Pokémon
     */
    public List<Attack> getAttacks() {
        return getBattleActions(Attack.class);
    }

    /**
     * Prints a message from a Pokémon. (PokémonName: The Pokémon's message.)
     * @param pokemon the Pokémon that has something to say
     * @param message what the Pokémon has to say
     * @param nameColor the color to use for the Pokémon's name
     */
    public static void printMessageFromPokemon(Pokemon pokemon, String message, Color nameColor) {
        pause(MEDIUM, LONG);
        printStyled(pokemon.getName() + ": ", nameColor, true, true);
        println(message);
    }

    /**
     * Prints information about the Pokémon.
     */
    public void printPokemon() {
        int minSpaceNeeded = Math.max(NAME_MAX_LENGTH, 26);
        String end = " |\n";
        String hp = currentHp + " / " + maxHp;
        String toPrint =
            "--------"        + "-".repeat(minSpaceNeeded)                    + "--"  + "\n";
        int width = toPrint.length() - 1;  // length of "\n" is 1
        toPrint +=
            "| Namn: " + name + " ".repeat(minSpaceNeeded - name.length())            + end +
            "| Typ:  " + type + " ".repeat(minSpaceNeeded - type.toString().length()) + end +
            "| HP:   " + hp   + " ".repeat(minSpaceNeeded - hp.length())              + end +
            "|    "           + "•".repeat(width - 10)                        + "   " + end +
            "| Attacker: "    + " ".repeat(minSpaceNeeded - 4)                        + end ;
        for (Attack attack : getAttacks()) {
            String damageAndAccuracy =  /* on one line */
                "Skada: " + " ".repeat(3 - String.valueOf(attack.baseDamage()).length()) + attack.baseDamage() + " HP  •  " +
                "Träff: " + " ".repeat(3 - String.valueOf(attack.accuracy()).length())   + attack.accuracy()   + " %";
            toPrint +=
                "| • "      + attack.name()     + " ".repeat(minSpaceNeeded - attack.name().length() + 4)            + end +
                "|   Typ: " + attack.type()     + " ".repeat(minSpaceNeeded - attack.type().toString().length() - 1) + end +
                "|   "      + damageAndAccuracy + " ".repeat(minSpaceNeeded - damageAndAccuracy.length() + 4)        + end ;
        }
        toPrint +=
            "--------"        + "-".repeat(minSpaceNeeded)                    + "--"        ;
        println(toPrint);
    }

    /**
     * @return a string representation of the Pokémon
     */
    @Override
    public String toString() {
        StringJoiner attacks = new StringJoiner(", ");
        for (Attack attack : getAttacks()) {
            attacks.add("[" + attack.name() + ", Typ: " + attack.type() + "]");
        }
        return "Namn: " + name + ", Typ: " + type + ", HP: " + currentHp + " / " + maxHp + ", Attacker: " + attacks;
    }

    /**
     * A Pokemon object is equal to other Pokemon objects that have the same case-insensitive name.
     * @param otherObject the object to check for equality with this object
     * @return true if this object is equal to otherObject, false otherwise
     */
    @Override
    public final boolean equals(Object otherObject) {
        if (!(otherObject instanceof Pokemon otherPokemon)) {
            return false;
        }
        return name.equalsIgnoreCase(otherPokemon.name);
    }

    @Override
    public final int hashCode() {
        return name.toLowerCase(Locale.ROOT).hashCode();
    }
}
