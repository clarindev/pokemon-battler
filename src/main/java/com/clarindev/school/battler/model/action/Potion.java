package com.clarindev.school.battler.model.action;

import com.clarindev.school.battler.model.player.Player;
import com.clarindev.school.battler.model.Pokemon;

import static com.clarindev.school.battler.ui.TerminalPrinter.println;

/**
 * Represents a potion that heals a Pokémon.
 */
public final class Potion implements BattleAction {
    private final Size size;

    /**
     * @param size the size of the potion
     */
    public Potion(Size size) {
        this.size = size;
    }

    /**
     * @return a description of the potion
     */
    @Override
    public String description() {
        return toString();
    }

    /**
     * @return false, a Pokémon can perform another action directly after drinking the potion
     */
    @Override
    public boolean consumesTurn() {
        return false;
    }

    /**
     * @param player the player that instructed the Pokémon to drink the potion
     * @param opponent the opponent player
     */
    @Override
    public void performAction(Player player, Player opponent) {
        Pokemon pokemon = player.getPokemon();
        pokemon.heal(size.hpBoost);
        pokemon.removeBattleAction(this);
        println(pokemon.getName() + " drack en läkande dryck (" + size.hpBoost + " HP)");
    }

    /**
     * @return a string representation of the potion
     */
    @Override
    public String toString() {
        return "Läkande dryck, " + size.asText + " (" + size.hpBoost + " HP)";
    }

    /**
     * The different sizes a potion can have.
     */
    public enum Size {
        SMALL("liten", 50), MEDIUM("mellan", 100), LARGE("stor", 150);

        private final String asText;
        private final int hpBoost;

        Size(String asText, int hpBoost) {
            this.asText = asText;
            this.hpBoost = hpBoost;
        }
    }
}
