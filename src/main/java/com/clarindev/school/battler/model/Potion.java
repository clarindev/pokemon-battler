package com.clarindev.school.battler.model;

/**
 * Represents a potion that heals a Pokémon.
 * @param strength
 */
public record Potion(Strength strength) implements BattleAction {
    /**
     * @return a description of the potion
     */
    @Override
    public String description() {
        return "Potion - " + strength.hp + " HP";
    }

    /**
     * @return false, a Pokémon can perform another action directly after drinking the potion
     */
    @Override
    public boolean consumesTurn() {
        return false;
    }

    /**
     * Heals a Pokémon by drinking the potion.
     * @param user the Pokémon that drinks the potion
     * @param opponent the opponent Pokémon
     */
    @Override
    public void performAction(Pokemon user, Pokemon opponent) {
        user.heal(strength.hp);
        user.removeBattleAction(this);
    }

    /**
     * The different strengths a potion can have.
     */
    public enum Strength {
        WEAK(20), MEDIUM(70), STRONG(120);

        private final int hp;

        Strength(int hp) {
            this.hp = hp;
        }
    }
}
