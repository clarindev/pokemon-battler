package com.clarindev.school.battler.model.player;

import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.action.BattleAction;
import com.clarindev.school.battler.ui.TerminalReader;

import java.util.List;

/**
 * Superclass for TrainerPlayer and CpuPlayer.
 */
public sealed abstract class Player permits TrainerPlayer, CpuPlayer {
    static final String PROMPT = TerminalReader.getPrompt();
    static final String MAKE_YOUR_CHOICE = " gör ditt val";
    private final Pokemon pokemon;

    /**
     * @param pokemon the Pokémon handled by the player
     */
    public Player(Pokemon pokemon) {
        this.pokemon = pokemon;
    }

    public abstract String getName();

    /**
     * @return the Pokémon handled by the player
     */
    public Pokemon getPokemon() {
        return pokemon;
    }

    public abstract boolean selectAndPerformAction(List<BattleAction> actions, Player opponent);

    public abstract String enterDigits(String digits);
}
