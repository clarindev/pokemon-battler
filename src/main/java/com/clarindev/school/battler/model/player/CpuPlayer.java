package com.clarindev.school.battler.model.player;

import com.clarindev.school.battler.model.Pokemon;

/**
 * Represents a "CPU player".
 */
public non-sealed class CpuPlayer extends Player {
    /**
     * @param pokemon the Pokémon handled by the "CPU player"
     */
    public CpuPlayer(Pokemon pokemon) {
        super(pokemon);
    }
}
