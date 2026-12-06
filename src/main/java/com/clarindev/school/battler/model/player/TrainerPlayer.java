package com.clarindev.school.battler.model.player;

import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.Trainer;

/**
 * Represents a Trainer that is involved in a battle.
 */
public non-sealed class TrainerPlayer extends Player {
    private final Trainer trainer;

    /**
     * @param pokemon the Pokémon handled by the treiner
     * @param trainer the trainer that handles the Pokémon
     */
    public TrainerPlayer(Pokemon pokemon, Trainer trainer) {
        super(pokemon);
        this.trainer = trainer;
    }
}
