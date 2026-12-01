package com.clarindev.school.battler.model;

/**
 * Represents a Pokémon that is involved in a battle.
 */
public class BattlePokemon {
    public Pokemon pokemon;
    public Trainer trainer;

    /**
     * @param pokemon
     * @param trainer
     */
    public BattlePokemon(Pokemon pokemon, Trainer trainer) {
        this.pokemon = pokemon;
        this.trainer = trainer;
    }
}
