package com.clarindev.school.battler.repository;

import com.clarindev.school.battler.model.InvalidPokemonDataException;
import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.TrainerStats;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Holds methods for loading and saving JSON files.
 */
public class JsonFileHandler {
    private static final ObjectMapper MAPPER = JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

    // prevent external instantiation
    private JsonFileHandler() {}

    /**
     * Loads a Pokémon collection from a file.
     * @param filePath the path to the file that holds the collection
     * @return the loaded collection
     * @throws InvalidPokemonDataException Pokémon domain object received invalid data, unchecked exception
     * @throws JsonIOException if the collection could not be loaded, I/O exception
     */
    public static List<Pokemon> loadPokemonCollection(Path filePath) throws JsonIOException {
        return loadJson(filePath, new TypeReference<>() {});
    }

    /**
     * Loads trainer stats from a file.
     * @param filePath the path to the file that holds the stats
     * @return the loaded stats
     * @throws InvalidPokemonDataException Pokémon domain object received invalid data, unchecked exception
     * @throws JsonIOException if the stats could not be loaded, I/O exception
     */
    public static TrainerStats loadTrainerStats(Path filePath) throws JsonIOException {
        return loadJson(filePath, new TypeReference<>() {});
    }

    private static <T> T loadJson(Path filePath, TypeReference<T> typeRef) throws JsonIOException {
        try {
            return MAPPER.readValue(filePath.toFile(), typeRef);
        } catch (IOException ioException) {
            if (ioException.getCause() instanceof InvalidPokemonDataException invalidPokemonDataException) {
                throw invalidPokemonDataException;
            }
            throw new JsonIOException("could not load '" + filePath.getFileName() + "'");
        }
    }

    /**
     * Saves a Pokémon collection to a file.
     * @param collection the collection to save
     * @param filePath the path to the file that will hold the collection
     * @throws JsonIOException if the collection could not be saved, I/O exception
     */
    public static void savePokemonCollection(List<Pokemon> collection, Path filePath) throws JsonIOException {
        saveJson(collection, filePath);
    }

    /**
     * Saves trainer stats to a file.
     * @param stats the stats to save
     * @param filePath the path to the file that will hold the stats
     * @throws JsonIOException if the collection could not be saved, I/O exception
     */
    public static void saveTrainerStats(TrainerStats stats, Path filePath) throws JsonIOException {
        saveJson(stats, filePath);
    }

    private static void saveJson(Object data, Path filePath) throws JsonIOException {
        try {
            MAPPER.writeValue(filePath.toFile(), data);
        } catch (IOException e) {
            throw new JsonIOException("could not save '" + filePath.getFileName() + "'");
        }
    }

    /**
     * Thrown when a JSON file could not be loaded or saved because of an I/O exception.
     */
    public static class JsonIOException extends Exception {
        /**
         * @param message An informative message.
         */
        private JsonIOException(String message) {
            super(message);
        }
    }
}
