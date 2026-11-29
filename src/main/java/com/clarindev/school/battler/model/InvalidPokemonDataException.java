package com.clarindev.school.battler.model;

/**
 * Thrown when a Pokémon domain object has received invalid data.
 */
public class InvalidPokemonDataException extends RuntimeException {
    /**
     * @param message an informative message
     */
    public InvalidPokemonDataException(String message) {
        super(message);
    }
}
