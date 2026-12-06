package com.clarindev.school.battler.service;

import com.clarindev.school.battler.model.action.Attack;
import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides the default Pokémon collection.
 */
public class DefaultPokemonCollectionProvider {
    // prevent external instantiation
    private DefaultPokemonCollectionProvider() {}

    /**
     * @return the default Pokémon collection
     */
    public static List<Pokemon> getDefaultPokemon() {
        return new ArrayList<>(List.of(
            // AI generated
            new Pokemon("Blastoise", Type.WATER, 365, new ArrayList<>(List.of(
                new Attack("Bite", Type.NORMAL, 60, 100),
                new Attack("Hydro Pump", Type.WATER, 110, 80),
                new Attack("Water Gun", Type.WATER, 40, 100)
            ))),
            new Pokemon("Charizard", Type.FIRE, 360, new ArrayList<>(List.of(
                new Attack("Fire Blast", Type.FIRE, 110, 85),
                new Attack("Flamethrower", Type.FIRE, 90, 100),
                new Attack("Scratch", Type.NORMAL, 40, 100),
                new Attack("Slash", Type.NORMAL, 70, 100)
            ))),
            new Pokemon("Jolteon", Type.ELECTRIC, 335, new ArrayList<>(List.of(
                new Attack("Quick Attack", Type.NORMAL, 40, 100),
                new Attack("Thunderbolt", Type.ELECTRIC, 90, 100)
            ))),
            new Pokemon("Lapras", Type.WATER, 465, new ArrayList<>(List.of(
                new Attack("Body Slam", Type.NORMAL, 85, 100),
                new Attack("Water Gun", Type.WATER, 40, 100),
                new Attack("Water Pulse", Type.WATER, 60, 100)
            ))),
            new Pokemon("Pikachu", Type.ELECTRIC, 275, new ArrayList<>(List.of(
                new Attack("Electro Ball", Type.ELECTRIC, 60, 100),
                new Attack("Feint", Type.NORMAL, 30, 100),
                new Attack("Spark", Type.ELECTRIC, 65, 100),
                new Attack("Thunderbolt", Type.ELECTRIC, 90, 100)
            ))),
            new Pokemon("Tyranitar", Type.FIRE, 405, new ArrayList<>(List.of(
                new Attack("Hyper Beam", Type.NORMAL, 150, 90)
            ))),
                new Pokemon("Venusaur", Type.GRASS, 350, new ArrayList<>(List.of(
                new Attack("Petal Blizzard", Type.GRASS, 90, 100),
                new Attack("Razor Leaf", Type.GRASS, 55, 95),
                new Attack("Solar Beam", Type.GRASS, 120, 100)
            )))
        ));
    }
}
