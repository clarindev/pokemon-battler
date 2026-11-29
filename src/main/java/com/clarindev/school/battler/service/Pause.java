package com.clarindev.school.battler.service;

import java.util.Random;

/**
 * Inserts a pause in the execution of the application.
 */
public class Pause {
    private static final Random RANDOM = new Random();

    // prevent external instantiation
    private Pause() {}

    /**
     * Inserts a "default" (Duration.SHORT) pause.
     */
    public static void pause() {
        pause(Duration.SHORT, null);
    }

    /**
     * @param duration the duration of the pause
     */
    public static void pause(Duration duration) {
        pause(duration, null);
    }

    /**
     * @param minDuration the minimum duration of the pause
     * @param maxJitter the maximum jitter added, can be null
     */
    public static void pause(Duration minDuration, Duration maxJitter) {
        if (minDuration == null) {
            throw new IllegalArgumentException("'minDuration' cannot be null");
        }
        long jitter = (maxJitter != null ? RANDOM.nextLong(maxJitter.milliseconds + 1) : 0);
        try {
            Thread.sleep(minDuration.milliseconds + jitter);
        } catch (InterruptedException e) {
            // do nothing
            // in a "real" application we would obviously have to handle this
        }
    }

    /**
     * Used to set the duration when inserting a pause.
     */
    public enum Duration {
        BRIEF(250), SHORT(500), MEDIUM(750), LONG(1000), EXTENDED(1500);

        private final long milliseconds;

        Duration(long milliseconds) {
            this.milliseconds = milliseconds;
        }
    }
}
