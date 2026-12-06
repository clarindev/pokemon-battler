package com.clarindev.school.battler.model.action;

import com.clarindev.school.battler.model.player.Player;

/**
 * Superinterface for all actions available to a Pokémon during a battle.
 */
public sealed interface BattleAction permits Attack, Potion {
    /**
     * @return a description of the BattleAction
     */
    String description();

    /**
     * Informs the caller if the BattleAction consumes a turn or not.
     * @return true if the BattleAction consumes a turn, false otherwise
     */
    boolean consumesTurn();

    /**
     * @param player the player that instructs the Pokémon to perform the BattleAction
     * @param opponent the opponent player
     */
    void performAction(Player player, Player opponent);
}
