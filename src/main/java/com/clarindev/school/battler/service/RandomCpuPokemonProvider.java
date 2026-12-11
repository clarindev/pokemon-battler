package com.clarindev.school.battler.service;

import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.Type;
import com.clarindev.school.battler.model.action.Attack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static com.clarindev.school.battler.model.Pokemon.ATTACKS_MAX_AMOUNT;
import static com.clarindev.school.battler.model.Pokemon.ATTACKS_MIN_AMOUNT;
import static com.clarindev.school.battler.model.Pokemon.HP_MAX;
import static com.clarindev.school.battler.model.Pokemon.HP_MIN;
import static com.clarindev.school.battler.model.Type.TYPES;

/**
 * Holds a method that returns two Pokémon to be used by "CPU players".
 */
public class RandomCpuPokemonProvider {
    // prevent external instantiation
    private RandomCpuPokemonProvider() {}

    private static final List<Attack> ATTACKS = new ArrayList<>(List.of(
            // AI generated
            new Attack("Bolt Strike", Type.ELECTRIC, 130, 85),
            new Attack("Charge Beam", Type.ELECTRIC, 50, 90),
            new Attack("Discharge", Type.ELECTRIC, 80, 100),
            new Attack("Electro Ball", Type.ELECTRIC, 60, 100),
            new Attack("Electroweb", Type.ELECTRIC, 55, 95),
            new Attack("Fusion Bolt", Type.ELECTRIC, 100, 100),
            new Attack("Nuzzle", Type.ELECTRIC, 20, 100),
            new Attack("Overdrive", Type.ELECTRIC, 80, 100),
            new Attack("Parabolic Charge", Type.ELECTRIC, 65, 100),
            new Attack("Spark", Type.ELECTRIC, 65, 100),
            new Attack("Thunder", Type.ELECTRIC, 110, 70),
            new Attack("Thunder Cage", Type.ELECTRIC, 80, 90),
            new Attack("Thunder Fang", Type.ELECTRIC, 65, 95),
            new Attack("Thunder Punch", Type.ELECTRIC, 75, 100),
            new Attack("Thunder Shock", Type.ELECTRIC, 40, 100),
            new Attack("Thunderbolt", Type.ELECTRIC, 90, 100),
            new Attack("Volt Rush", Type.ELECTRIC, 110, 90),
            new Attack("Volt Switch", Type.ELECTRIC, 70, 100),
            new Attack("Volt Tackle", Type.ELECTRIC, 120, 85),
            new Attack("Wild Charge", Type.ELECTRIC, 90, 100),
            new Attack("Blaze Kick", Type.FIRE, 85, 90),
            new Attack("Blue Flare", Type.FIRE, 130, 85),
            new Attack("Ember", Type.FIRE, 40, 100),
            new Attack("Eruption", Type.FIRE, 150, 100),
            new Attack("Fiery Dance", Type.FIRE, 80, 100),
            new Attack("Fire Blast", Type.FIRE, 110, 85),
            new Attack("Fire Fang", Type.FIRE, 65, 95),
            new Attack("Fire Lash", Type.FIRE, 80, 100),
            new Attack("Fire Pledge", Type.FIRE, 80, 100),
            new Attack("Fire Punch", Type.FIRE, 75, 100),
            new Attack("Flame Charge", Type.FIRE, 50, 100),
            new Attack("Flame Wheel", Type.FIRE, 60, 100),
            new Attack("Flamethrower", Type.FIRE, 90, 100),
            new Attack("Flare Blitz", Type.FIRE, 120, 100),
            new Attack("Heat Wave", Type.FIRE, 95, 90),
            new Attack("Incinerate", Type.FIRE, 60, 100),
            new Attack("Inferno", Type.FIRE, 100, 50),
            new Attack("Lava Plume", Type.FIRE, 80, 100),
            new Attack("Mystical Fire", Type.FIRE, 75, 100),
            new Attack("Overheat", Type.FIRE, 130, 90),
            new Attack("Apple Acid", Type.GRASS, 80, 100),
            new Attack("Branch Poke", Type.GRASS, 40, 100),
            new Attack("Bullet Seed", Type.GRASS, 25, 100),
            new Attack("Drum Beating", Type.GRASS, 80, 100),
            new Attack("Energy Ball", Type.GRASS, 90, 100),
            new Attack("Frenzy Plant", Type.GRASS, 150, 90),
            new Attack("Giga Drain", Type.GRASS, 75, 100),
            new Attack("Grass Knot", Type.GRASS, 60, 100),
            new Attack("Grass Pledge", Type.GRASS, 80, 100),
            new Attack("Horn Leech", Type.GRASS, 75, 100),
            new Attack("Leaf Blade", Type.GRASS, 90, 100),
            new Attack("Leaf Storm", Type.GRASS, 130, 90),
            new Attack("Leafage", Type.GRASS, 40, 100),
            new Attack("Magical Leaf", Type.GRASS, 60, 100),
            new Attack("Needle Arm", Type.GRASS, 60, 100),
            new Attack("Petal Blizzard", Type.GRASS, 90, 100),
            new Attack("Petal Dance", Type.GRASS, 120, 100),
            new Attack("Razor Leaf", Type.GRASS, 55, 95),
            new Attack("Seed Bomb", Type.GRASS, 80, 100),
            new Attack("Solar Beam", Type.GRASS, 120, 100),
            new Attack("Body Slam", Type.NORMAL, 85, 100),
            new Attack("Boomburst", Type.NORMAL, 140, 100),
            new Attack("Covet", Type.NORMAL, 60, 100),
            new Attack("Crush Claw", Type.NORMAL, 75, 95),
            new Attack("Double-Edge", Type.NORMAL, 120, 100),
            new Attack("Explosion", Type.NORMAL, 150, 100),
            new Attack("Facade", Type.NORMAL, 70, 100),
            new Attack("False Swipe", Type.NORMAL, 40, 100),
            new Attack("Feint", Type.NORMAL, 30, 100),
            new Attack("Flail", Type.NORMAL, 40, 100),
            new Attack("Giga Impact", Type.NORMAL, 150, 90),
            new Attack("Headbutt", Type.NORMAL, 70, 100),
            new Attack("Hyper Beam", Type.NORMAL, 150, 90),
            new Attack("Mega Kick", Type.NORMAL, 120, 75),
            new Attack("Mega Punch", Type.NORMAL, 80, 85),
            new Attack("Quick Attack", Type.NORMAL, 40, 100),
            new Attack("Scratch", Type.NORMAL, 40, 100),
            new Attack("Slam", Type.NORMAL, 80, 75),
            new Attack("Slash", Type.NORMAL, 70, 100),
            new Attack("Tackle", Type.NORMAL, 40, 100),
            new Attack("Aqua Jet", Type.WATER, 40, 100),
            new Attack("Aqua Tail", Type.WATER, 90, 90),
            new Attack("Brine", Type.WATER, 65, 100),
            new Attack("Bubble", Type.WATER, 40, 100),
            new Attack("Bubble Beam", Type.WATER, 65, 100),
            new Attack("Clamp", Type.WATER, 35, 85),
            new Attack("Dive", Type.WATER, 80, 100),
            new Attack("Fishious Rend", Type.WATER, 85, 100),
            new Attack("Flip Turn", Type.WATER, 60, 100),
            new Attack("Hydro Cannon", Type.WATER, 150, 90),
            new Attack("Hydro Pump", Type.WATER, 110, 80),
            new Attack("Liquidation", Type.WATER, 85, 100),
            new Attack("Muddy Water", Type.WATER, 90, 85),
            new Attack("Origin Pulse", Type.WATER, 110, 85),
            new Attack("Razor Shell", Type.WATER, 75, 95),
            new Attack("Scald", Type.WATER, 80, 100),
            new Attack("Snipe Shot", Type.WATER, 80, 100),
            new Attack("Surf", Type.WATER, 90, 100),
            new Attack("Water Gun", Type.WATER, 40, 100),
            new Attack("Water Pulse", Type.WATER, 60, 100)
    ));
    private static final Random RANDOM = new Random();

    /**
     * @return an array holding two random Pokémon to be used by "CPU players"
     */
    public static Pokemon[] getRandomPokemon() {
        Pokemon[] pokemon = new Pokemon[2];
        List<String> names = new ArrayList<>(List.of("Pokie", "Quakie"));
        Collections.shuffle(names);
        for (int i = 0; i < pokemon.length; i++) {
            String name = names.get(i);
            Type type = TYPES.get(RANDOM.nextInt(TYPES.size()));
            int hp = RANDOM.nextInt((int) (HP_MAX * 0.85), HP_MAX + 1);
            hp = Math.max(hp, HP_MIN);
            int maxAttacks = Math.min(ATTACKS_MAX_AMOUNT, ATTACKS.size());
            int minAttacks = Math.min(ATTACKS_MIN_AMOUNT, maxAttacks);
            int toIndex = RANDOM.nextInt(minAttacks, maxAttacks + 1);
            Collections.shuffle(ATTACKS);
            List<Attack> attacks = List.copyOf(ATTACKS.subList(0, toIndex));
            pokemon[i] = new Pokemon(name, type, hp, attacks);
        }
        return pokemon;
    }
}
