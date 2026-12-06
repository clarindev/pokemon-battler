package com.clarindev.school.battler.model.player;

import com.clarindev.school.battler.model.Pokemon;

/**
 * Superclass for TrainerPlayer and CpuPlayer.
 */
public sealed abstract class Player permits TrainerPlayer, CpuPlayer {
    private final Pokemon pokemon;

    /**
     * @param pokemon the Pokémon handled by the player
     */
    public Player(Pokemon pokemon) {
        this.pokemon = pokemon;
    }

    /**
     * @return the Pokémon handled by the player
     */
    public Pokemon getPokemon() {
        return pokemon;
    }
}
