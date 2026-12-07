package com.clarindev.school.battler.model.action;

import com.clarindev.school.battler.model.player.Player;
import com.clarindev.school.battler.model.Pokemon;

import static com.clarindev.school.battler.Battler.PRINT_PREFIX;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;

/**
 * Represents a potion that heals a Pokémon.
 */
public final class Potion implements BattleAction {
    private final Strength strength;

    /**
     * @param strength the strength of the potion
     */
    public Potion(Strength strength) {
        this.strength = strength;
    }

    /**
     * @return a description of the potion
     */
    @Override
    public String description() {
        return "Läkande dryck, " + strength.hp + " HP";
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
        pokemon.heal(strength.hp);
        pokemon.removeBattleAction(this);
        println(PRINT_PREFIX + pokemon.getName() + " drack en läkande dryck (" + strength + " HP)");
    }

    /**
     * @return a string representation of the potion
     */
    @Override
    public String toString() {
        return "Läkande dryck, " + strength.hp + " HP";
    }

    /**
     * The different strengths a potion can have.
     */
    public enum Strength {
        WEAK(50), MEDIUM(100), STRONG(150);

        private final int hp;

        Strength(int hp) {
            this.hp = hp;
        }
    }
}
