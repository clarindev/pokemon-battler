package com.clarindev.school.battler.model;

/**
 * Represents a Pokémon that is involved in a battle.
 */
public class HumanPlayer extends Player {
    public final Trainer trainer;

    /**
     * @param pokemon
     * @param trainer
     */
    public HumanPlayer(Pokemon pokemon, Trainer trainer) {
        super(pokemon);
        this.trainer = trainer;
    }
}
