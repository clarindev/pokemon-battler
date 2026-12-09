package com.clarindev.school.battler.model;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Represents the different types available in the Pokémon domain.
 */
public enum Type {
    ELECTRIC, FIRE, GRASS, NORMAL, WATER;

    /** Preferred way to get a collection of the types, alphabetically sorted. */
    public static final List<Type> TYPES = Arrays.stream(values())
        .sorted(Comparator.comparing(Type::toString)).toList();

    private static final double[][] EFFECTIVENESS = {
        /*               Defender                  */
        /*               ELE  FIR  GRA  NOR  WAT   */
        /* Attacker */
        /* ELECTRIC */ { 1.0, 1.0, 1.0, 1.0, 2.0 },
        /* FIRE     */ { 1.0, 1.0, 2.0, 1.0, 0.5 },
        /* GRASS    */ { 1.0, 0.5, 1.0, 1.0, 2.0 },
        /* NORMAL   */ { 1.0, 1.0, 1.0, 1.0, 1.0 },
        /* WATER    */ { 1.0, 2.0, 0.5, 1.0, 1.0 }
    };

    /**
     * Returns the type effectiveness of this type against the given defender type.
     * @param defenderType the type of the Pokémon that is defending itself against an attack
     * @return the type effectiveness
     */
    public double effectivenessAgainst(Type defenderType) {
        return EFFECTIVENESS[TYPES.indexOf(this)][TYPES.indexOf(defenderType)];
    }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }
}
