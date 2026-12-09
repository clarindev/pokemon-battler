package com.clarindev.school.battler.model;

import com.clarindev.school.battler.model.action.Attack;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import static com.clarindev.school.battler.Battler.SWE_COLLATOR;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;

/**
 * Used to keep stats collected from battles that a trainer has participated in.
 */
public class TrainerStats {
    private final Map<String, PokemonRecord> pokemonRecords = new HashMap<>();
    private final Map<Attack, AttackRecord> attackRecords = new HashMap<>();
    private int battlesWon;
    private int battlesLost;

    /**
     * Creates an "empty" TrainerStats object.
     */
    public TrainerStats() {}

    /**
     * @param pokemonRecords a set of {@link PokemonRecord}
     * @param attackRecords a set of {@link AttackRecord}
     */
    public TrainerStats(
            @JsonProperty("pokemonRecords") Set<PokemonRecord> pokemonRecords,
            @JsonProperty("attackRecords")  Set<AttackRecord> attackRecords) {
        if (pokemonRecords == null || attackRecords == null) {
            throw new InvalidPokemonDataException("'pokemonRecords' and/or 'attackRecords' cannot be null");
        }
        for (PokemonRecord pokemonRecord : pokemonRecords) {
            if (pokemonRecord == null) {
                throw new InvalidPokemonDataException("'pokemonRecord' cannot contain a null value");
            }
            this.pokemonRecords.put(
                pokemonRecord.name, new PokemonRecord(pokemonRecord.name, pokemonRecord.wins, pokemonRecord.loses));
            battlesWon += pokemonRecord.wins;
            battlesLost += pokemonRecord.loses;
        }
        for (AttackRecord attackRecord : attackRecords) {
            if (attackRecord == null) {
                throw new InvalidPokemonDataException("'attackRecords' cannot contain a null value");
            }
            this.attackRecords.put(
                /* Attack object "only" used as a key */
                new Attack(attackRecord.name, attackRecord.type, Attack.BASE_DAMAGE_MIN, Attack.ACCURACY_MIN),
                new AttackRecord(attackRecord.name, attackRecord.type, attackRecord.timesUsed));
        }
    }

    /**
     * Should be called when an attack has been used during a battle.
     * @param attack the attack used
     */
    public void attackUsed(Attack attack) {
        if (attackRecords.containsKey(attack)) {
            attackRecords.put(attack, attackRecords.get(attack).withIncrementedTimesUsed());
        } else {
            attackRecords.put(attack, new AttackRecord(attack.name(), attack.type(), 1));
        }
    }

    /**
     * Should be called when a battle has finished.
     * @param pokemon the Pokémon that took part in the battle
     * @param battleWon true if the Pokémon won the battle, false otherwise
     */
    public void battleFinished(Pokemon pokemon, boolean battleWon) {
        String key = pokemon.getName().toLowerCase(Locale.ROOT);
        if (pokemonRecords.containsKey(key)) {
            pokemonRecords.put(key, pokemonRecords.get(key).withBattleResult(battleWon));
        } else {
            pokemonRecords.put(key, new PokemonRecord(pokemon.getName(), (battleWon ? 1 : 0), (!battleWon ? 1 : 0)));
        }
        battlesWon += (battleWon ? 1 : 0);
        battlesLost += (!battleWon ? 1 : 0);
    }

    /**
     * @return the number of battles won
     */
    @JsonIgnore
    public int getBattlesWon() {
        return battlesWon;
    }

    /**
     * @return the number of battles lost
     */
    @JsonIgnore
    public int getBattlesLost() {
        return battlesLost;
    }

    /**
     * @return the total number of battles fought
     */
    @JsonIgnore
    public int getTotalBattles() {
        return battlesWon + battlesLost;
    }

    /**
     * @return an unmodifiable list of zero or more Pokémon, all used the exact same highest number of times
     */
    @JsonIgnore
    public List<PokemonRecord> getMostUsedPokemon() {
        return filterByMaxIntValue(pokemonRecords.values(), PokemonRecord::total, PokemonRecord::name);
    }

    /**
     * @return an unmodifiable list of zero or more attacks, all used the exact same highest number of times
     */
    @JsonIgnore
    public List<AttackRecord> getMostUsedAttacks() {
        return filterByMaxIntValue(attackRecords.values(), AttackRecord::timesUsed, AttackRecord::name);
    }

    /**
     * Filters items from a collection by the max value found during filtering.
     * @param collection the collection from which to filter items
     * @param intValueExtractor reference to the method that returns the value used when filtering items
     * @param sortStringExtractor reference to the method that returns the string used when sorting the filtered items
     * @return an unmodifiable list of the filtered items
     */
    private <T> List<T> filterByMaxIntValue(Collection<T> collection,
            ToIntFunction<T> intValueExtractor, Function<T, String> sortStringExtractor) {
        int max = collection.stream()
            .mapToInt(intValueExtractor)
            .max()
            .orElse(0);
        return collection.stream()
            .filter(item -> intValueExtractor.applyAsInt(item) == max)
            .sorted(Comparator.comparing(sortStringExtractor, SWE_COLLATOR))
            .toList();
    }

    /**
     * @return a set of {@link PokemonRecord}
     */
    public Set<PokemonRecord> getPokemonRecords() {
        return Set.copyOf(pokemonRecords.values());
    }

    /**
     * @return a set of {@link AttackRecord}
     */
    public Set<AttackRecord> getAttackRecords() {
        return Set.copyOf(attackRecords.values());
    }

    /**
     * Prints the stats.
     */
    public void printStats() {
        println();
        pause();
        String stats = "  --- Statistik ---\n\n";
        int won = getBattlesWon();
        int lost = getBattlesLost();
        int total = getTotalBattles();
        stats += "Vinster:   " + " ".repeat(String.valueOf(total).length() - String.valueOf(won).length()) + won + "\n";
        stats += "Förluster: " + " ".repeat(String.valueOf(total).length() - String.valueOf(lost).length()) + lost + "\n";
        stats += "Totalt:    " + total + "\n\n";
        stats += "Uppdelat per Pokémon:\n";
        List<PokemonRecord> pokemonList = getPokemonRecords().stream()
            .sorted(Comparator.comparing(PokemonRecord::name, SWE_COLLATOR))
            .toList();
        for (PokemonRecord pokemon : pokemonList) {
            won = pokemon.wins;
            lost = pokemon.loses;
            total = pokemon.total();
            stats += pokemon.name + ":\n";
            stats += " Vinster:   " + " ".repeat(String.valueOf(total).length() - String.valueOf(won).length()) + won + "\n";
            stats += " Förluster: " + " ".repeat(String.valueOf(total).length() - String.valueOf(lost).length()) + lost + "\n";
            stats += " Totalt:    " + total + "\n";
        }
        pokemonList = getMostUsedPokemon();
        stats += "\nMest använda Pokémon";
        if (!pokemonList.isEmpty()) {
            int totalBattles = pokemonList.getFirst().total();
            stats += (pokemonList.size() == 1 ? ", använd " : ", använda ") +
                totalBattles + (totalBattles > 1 ? " gånger" : " gång") +
                (pokemonList.size() == 1 ? "" : " vardera") + ":\n";
        } else {
            stats += ":\n";
        }
        for (PokemonRecord pokemon : pokemonList) {
            stats += pokemon.name + "\n";
        }
        List<AttackRecord> attackList = getMostUsedAttacks();
        stats += "\nMest använda " + (attackList.size() < 2 ? "attack" : "attacker");
        if (!attackList.isEmpty()) {
            int timesUsed = attackList.getFirst().timesUsed;
            stats += (attackList.size() == 1 ? ", använd " : ", använda ") +
                    timesUsed + (timesUsed > 1 ? " gånger" : " gång") +
                    (attackList.size() == 1 ? "" : " vardera") + ":\n";
        } else {
            stats += ":\n";
        }
        for (AttackRecord attack : attackList) {
            stats += attack.name + ", typ: " + attack.type + "\n";
        }
        stats += "\n  -----------------\n";
        println(stats);
    }

    /**
     * Holds the won and lost number of battles for a Pokémon.
     * @param name the Pokémon's name
     * @param wins the number of battles won
     * @param loses the number of battles lost
     */
    public record PokemonRecord(String name, int wins, int loses) {
        public PokemonRecord {
            if (name == null) {
                throw new InvalidPokemonDataException("Pokémon name cannot be null");
            }
            name = name.strip();
            //noinspection SizeReplaceableByIsEmpty
            if (name.length() < Pokemon.NAME_MIN_LENGTH || name.length() > Pokemon.NAME_MAX_LENGTH) {
                throw new InvalidPokemonDataException(
                    "Pokémon name length must be between " + Pokemon.NAME_MIN_LENGTH + " and " + Pokemon.NAME_MAX_LENGTH +
                    ", is " + name.length() + (!name.isEmpty() ? " (" + name + ")" : ""));
            }
            if (wins < 0 || loses < 0) {
                throw new InvalidPokemonDataException("'wins' and/or 'loses' cannot be < 0");
            }
        }

        /**
         * @param battleWon true if a battle was won, false otherwise
         * @return a copy of the record with the result of a battle registered
         */
        public PokemonRecord withBattleResult(boolean battleWon) {
            return new PokemonRecord(name, (battleWon ? wins + 1 : wins), (!battleWon ? loses + 1 : loses));
        }

        /**
         * @return the number of won and lost battles
         */
        @JsonIgnore
        public int total() {
            return wins + loses;
        }
    }

    /**
     * Holds the number of times an attack has been used.
     * @param name the attack's name
     * @param type the type of attack
     * @param timesUsed the number of times the attack has been used
     */
    public record AttackRecord(String name, Type type, int timesUsed) {
        public AttackRecord {
            if (name == null) {
                throw new InvalidPokemonDataException("attack name cannot be null");
            }
            name = name.strip();
            //noinspection SizeReplaceableByIsEmpty
            if (name.length() < Attack.NAME_MIN_LENGTH || name.length() > Attack.NAME_MAX_LENGTH) {
                throw new InvalidPokemonDataException(
                    "attack name length must be between " + Attack.NAME_MIN_LENGTH + " and " + Attack.NAME_MAX_LENGTH +
                    ", is " + name.length() + (!name.isEmpty() ? " (" + name + ")" : ""));
            }
            if (type == null) {
                throw new InvalidPokemonDataException("'type' cannot be null");
            }
            if (timesUsed < 0) {
                throw new InvalidPokemonDataException("'timesUsed' (" + timesUsed + ") cannot be < 0");
            }
        }

        /**
         * @return a copy of the record with one more usage registered
         */
        public AttackRecord withIncrementedTimesUsed() {
            return new AttackRecord(name, type, timesUsed + 1);
        }
    }
}
