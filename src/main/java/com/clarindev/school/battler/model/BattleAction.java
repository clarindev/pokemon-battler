package com.clarindev.school.battler.model;

/**
 * All actions a Pokémon can perform during a battle implements this interface.
 */
public interface BattleAction {
    /**
     * @return a description of the BattleAction
     */
    String description();

    /**
     * Informs the caller if the BattleAction consumes a turn or not. Default implementation returns true.
     * @return true if the BattleAction consumes a turn, false otherwise
     */
    default boolean consumesTurn() {
        return true;
    }

    /**
     * @param user the Pokémon that performs the action
     * @param opponent the opponent Pokémon
     */
    void performAction(Pokemon user, Pokemon opponent);
}
